package org.olf.erm.usage.counter51;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.olf.erm.usage.counter51.JsonProperties.EXCEPTIONS;
import static org.olf.erm.usage.counter51.JsonProperties.INSTITUTION_ID;
import static org.olf.erm.usage.counter51.JsonProperties.INSTITUTION_NAME;
import static org.olf.erm.usage.counter51.JsonProperties.REGISTRY_RECORD;
import static org.olf.erm.usage.counter51.JsonProperties.REPORT_FILTERS;
import static org.olf.erm.usage.counter51.JsonProperties.REPORT_HEADER;
import static org.olf.erm.usage.counter51.JsonProperties.REPORT_NAME;
import static org.olf.erm.usage.counter51.ReportMerger.MSG_PROPERTIES_DO_NOT_MATCH;
import static org.olf.erm.usage.counter51.TestUtil.getObjectMapper;
import static org.olf.erm.usage.counter51.TestUtil.getSampleReportPath;
import static org.olf.erm.usage.counter51.TestUtil.readFileAsObjectNode;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ReportMergerTest {

  private static final String EXCEPTION_JULY =
      "{\"Code\": 3031, \"Message\": \"Usage Not Ready for Requested Dates\", \"Data\":"
          + " \"202607\"}";
  private static final String EXCEPTION_AUGUST =
      "{\"Code\": 3031, \"Message\": \"Usage Not Ready for Requested Dates\", \"Data\":"
          + " \"202608\"}";

  private final ObjectMapper objectMapper = getObjectMapper();
  private final ReportMerger reportMerger = new ReportMerger();

  private List<ObjectNode> reports;

  @BeforeEach
  void setUp() throws IOException {
    ObjectNode report = readFileAsObjectNode(getSampleReportPath(ReportType.TR).toFile());
    reports =
        new ReportSplitter()
            .splitReport(report).stream().limit(3).map(ObjectNode::deepCopy).toList();
  }

  private ObjectNode header(int index) {
    return reports.get(index).withObject(REPORT_HEADER);
  }

  private void setHeaderProperty(int index, String property, String json)
      throws JsonProcessingException {
    header(index).set(property, objectMapper.readTree(json));
  }

  private ObjectNode mergeAndGetHeader() {
    return reportMerger.mergeReports(reports).withObject(REPORT_HEADER);
  }

  private void assertMergedHeaderProperty(String property, String expectedJson)
      throws JsonProcessingException {
    assertThat(mergeAndGetHeader().path(property)).isEqualTo(objectMapper.readTree(expectedJson));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2})
  void testExceptionsOfSingleReportAreKept(int index) throws IOException {
    setHeaderProperty(index, EXCEPTIONS, "[" + EXCEPTION_JULY + "]");

    assertMergedHeaderProperty(EXCEPTIONS, "[" + EXCEPTION_JULY + "]");
  }

  @Test
  void testMergedExceptionsAreWrittenToCsv() throws IOException {
    setHeaderProperty(1, EXCEPTIONS, "[" + EXCEPTION_JULY + "]");
    setHeaderProperty(2, EXCEPTIONS, "[" + EXCEPTION_AUGUST + "]");

    StringWriter csv = new StringWriter();
    Counter51Utils.writeReportAsCsv(reportMerger.mergeReports(reports), csv);

    assertThat(csv.toString())
        .contains(
            "3031: Usage Not Ready for Requested Dates (202607); "
                + "3031: Usage Not Ready for Requested Dates (202608)");
  }

  @Test
  void testDistinctExceptionsAreCollected() throws IOException {
    setHeaderProperty(0, EXCEPTIONS, "[" + EXCEPTION_JULY + "]");
    setHeaderProperty(1, EXCEPTIONS, "[" + EXCEPTION_AUGUST + "," + EXCEPTION_JULY + "]");
    setHeaderProperty(2, EXCEPTIONS, "[" + EXCEPTION_AUGUST + "]");

    assertMergedHeaderProperty(EXCEPTIONS, "[" + EXCEPTION_JULY + "," + EXCEPTION_AUGUST + "]");
  }

  @Test
  void testNoExceptionsAreAddedIfNoReportHasAny() {
    assertThat(mergeAndGetHeader().has(EXCEPTIONS)).isFalse();
  }

  @Test
  void testDistinctInstitutionIdsAreCollected() throws IOException {
    setHeaderProperty(0, INSTITUTION_ID, "{\"Proprietary\": [\"ns:1\"]}");
    setHeaderProperty(1, INSTITUTION_ID, "{\"Proprietary\": [\"ns:2\", \"ns:1\"]}");
    setHeaderProperty(
        2, INSTITUTION_ID, "{\"Proprietary\": [\"ns:1\"], \"ISNI\": [\"0000000419369078\"]}");

    assertMergedHeaderProperty(
        INSTITUTION_ID,
        "{\"Proprietary\": [\"ns:1\", \"ns:2\"], \"ISNI\": [\"0000000419369078\"]}");
  }

  @Test
  void testInstitutionIdsAreKeptIfMissingInOtherReports() throws IOException {
    header(0).remove(INSTITUTION_ID);
    setHeaderProperty(1, INSTITUTION_ID, "{\"Proprietary\": [\"ns:1\"]}");
    header(2).remove(INSTITUTION_ID);

    assertMergedHeaderProperty(INSTITUTION_ID, "{\"Proprietary\": [\"ns:1\"]}");
  }

  @ParameterizedTest
  @ValueSource(strings = {INSTITUTION_NAME, REPORT_NAME, REGISTRY_RECORD})
  void testFirstValueThatIsNotBlankIsUsed(String property) {
    header(0).put(property, "");
    header(1).put(property, "second");
    header(2).put(property, "third");

    assertThat(mergeAndGetHeader().path(property).asText()).isEqualTo("second");
  }

  @ParameterizedTest
  @ValueSource(strings = {INSTITUTION_NAME, REPORT_NAME, REGISTRY_RECORD})
  void testValueIsKeptIfMissingOrBlankInOtherReports(String property) {
    header(0).put(property, "first");
    header(1).remove(property);
    header(2).put(property, "");

    assertThat(mergeAndGetHeader().path(property).asText()).isEqualTo("first");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '`',
      value = {
        "Report_ID | \"IR\"",
        "Release | \"5.2\"",
        "Report_Attributes | {\"Attributes_To_Show\": [\"YOP\"]}"
      })
  void testReportsWithDifferentUsageAreRejected(String property, String json) throws IOException {
    setHeaderProperty(1, property, json);

    assertThatThrownBy(() -> reportMerger.mergeReports(reports))
        .isInstanceOf(MergerException.class)
        .hasMessageContaining(MSG_PROPERTIES_DO_NOT_MATCH);
  }

  @Test
  void testReportsWithDifferentFiltersAreRejected() {
    header(1).withObject(REPORT_FILTERS).putArray("Data_Type").add("Book");

    assertThatThrownBy(() -> reportMerger.mergeReports(reports))
        .isInstanceOf(MergerException.class)
        .hasMessageContaining(MSG_PROPERTIES_DO_NOT_MATCH);
  }
}
