package org.olf.erm.usage.counter51.callers;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.io.Resources;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import org.apache.commons.csv.CSVFormat;
import org.junit.jupiter.api.Test;
import org.olf.erm.usage.counter51.Counter51Utils;
import org.olf.erm.usage.counter51.MergerException;
import org.olf.erm.usage.counter51.ReportConverterException;
import org.olf.erm.usage.counter51.ReportProcessingException;
import org.olf.erm.usage.counter51.ReportType;
import org.olf.erm.usage.counter51.ReportValidatorException;
import org.olf.erm.usage.counter51.SplitterException;
import org.olf.erm.usage.counter51.UnknownReportException;
import org.olf.erm.usage.counter51.UnsupportedReportException;

/**
 * Catches each failure that a {@link Counter51Utils} method documents by its public type, from
 * outside the library's package, as a module using the library would.
 */
class Counter51UtilsFailureTest {

  private static final String NO_REPORT_ID = "Could not find 'reportId'";

  private static ObjectNode readReport(String json) throws JsonProcessingException {
    return (ObjectNode) Counter51Utils.getDefaultObjectMapper().readTree(json.replace('\'', '"'));
  }

  private static String readSample(String fileName) throws IOException {
    return Resources.toString(Resources.getResource("sample-reports/" + fileName), UTF_8);
  }

  private static ObjectNode reportWithoutReportId() throws JsonProcessingException {
    return readReport("{'Report_Header': {}}");
  }

  @Test
  void convertReportToMasterReportThrowsReportConverterException() throws IOException {
    ObjectNode report = readReport("{}");

    assertThatThrownBy(() -> Counter51Utils.convertReport(report, ReportType.TR))
        .isExactlyInstanceOf(ReportConverterException.class)
        .hasMessage(
            "Report conversion is only supported for Standard Views: "
                + ReportType.getStandardViews());
  }

  @Test
  void convertReportOfInvalidReportThrowsReportValidatorException() throws IOException {
    ObjectNode report = reportWithoutReportId();

    assertThatThrownBy(() -> Counter51Utils.convertReport(report, ReportType.TR_J1))
        .isExactlyInstanceOf(ReportValidatorException.class)
        .hasMessage("Supplied report is not valid: " + NO_REPORT_ID);
  }

  @Test
  void writeReportAsCsvOfInvalidJsonNodeThrowsReportValidatorException() throws IOException {
    ObjectNode report = reportWithoutReportId();

    StringWriter writer = new StringWriter();

    assertThatThrownBy(() -> Counter51Utils.writeReportAsCsv(report, writer))
        .isExactlyInstanceOf(ReportValidatorException.class)
        .hasMessage(NO_REPORT_ID);
  }

  @Test
  void writeReportAsCsvOfInvalidObjectThrowsReportValidatorException() {
    Object report = Map.of("Report_Header", Map.of());

    StringWriter writer = new StringWriter();

    assertThatThrownBy(() -> Counter51Utils.writeReportAsCsv(report, writer))
        .isExactlyInstanceOf(ReportValidatorException.class)
        .hasMessage(NO_REPORT_ID);
  }

  @Test
  void createReportFromCsvWithoutReportIdThrowsReportProcessingException() {
    StringReader reader = new StringReader("first row\nsecond row");

    assertThatThrownBy(() -> Counter51Utils.createReportFromCsv(reader, CSVFormat.RFC4180))
        .isExactlyInstanceOf(ReportProcessingException.class)
        .hasMessage("Error while extracting Report_ID")
        .cause()
        .isNotNull();
  }

  @Test
  void createReportFromCsvWithBrokenDataThrowsReportProcessingException() throws IOException {
    String tsv = readSample("TR_sample_r51.tsv");
    String brokenTsv = tsv.replace("Reporting_Period_Total\t", "");
    assertThat(brokenTsv).isNotEqualTo(tsv);
    StringReader reader = new StringReader(brokenTsv);

    assertThatThrownBy(() -> Counter51Utils.createReportFromCsv(reader, CSVFormat.TDF))
        .isExactlyInstanceOf(ReportProcessingException.class)
        .hasMessage("Error while processing report data")
        .cause()
        .isNotNull();
  }

  @Test
  void createReportFromCsvOfUnknownReportThrowsUnknownReportException() {
    StringReader reader = new StringReader("first row\nReport_ID,XY");

    assertThatThrownBy(() -> Counter51Utils.createReportFromCsv(reader, CSVFormat.RFC4180))
        .isExactlyInstanceOf(UnknownReportException.class)
        .hasMessage("Could not determine report type for reportId 'XY'.");
  }

  @Test
  void createReportFromCsvOfStandardViewThrowsUnsupportedReportException() throws IOException {
    StringReader reader = new StringReader(readSample("TRJ1_sample_r51.tsv"));

    assertThatThrownBy(() -> Counter51Utils.createReportFromCsv(reader, CSVFormat.TDF))
        .isExactlyInstanceOf(UnsupportedReportException.class)
        .hasMessage("'TR_J1' is not a supported report type.");
  }

  @Test
  void createReportFromCsvOfInvalidReportThrowsReportValidatorException() throws IOException {
    String tsv = readSample("TR_sample_r51.tsv");
    String invalidTsv =
        tsv.replace("Attributes_To_Show=YOP|Access_Type|Access_Method", "Attributes_To_Show=YOP");
    assertThat(invalidTsv).isNotEqualTo(tsv);
    StringReader reader = new StringReader(invalidTsv);

    assertThatThrownBy(() -> Counter51Utils.createReportFromCsv(reader, CSVFormat.TDF))
        .isExactlyInstanceOf(ReportValidatorException.class)
        .hasMessage(
            "Expected 'reportAttributes' to be: "
                + "{\"Attributes_To_Show\":[\"YOP\",\"Access_Type\",\"Access_Method\"]}");
  }

  @Test
  void splitReportOfMalformedReportThrowsSplitterException() throws IOException {
    ObjectNode report =
        readReport(
            """
            {'Report_Header': {'Report_ID': 'TR',
              'Report_Filters': {'Begin_Date': '2022-01-01', 'End_Date': '2022-02-28'}},
             'Report_Items': {}}\
            """);

    assertThatThrownBy(() -> Counter51Utils.splitReport(report))
        .isExactlyInstanceOf(SplitterException.class)
        .hasMessage("Error splitting report: Expected Report_Items to be an array but was OBJECT");
  }

  @Test
  void mergeReportsWithDifferentHeadersThrowsMergerException() throws IOException {
    String template =
        "{'Report_Header': {'Report_ID': '%s',"
            + " 'Report_Filters': {'Begin_Date': '%s', 'End_Date': '%s'}}}";
    List<ObjectNode> reports =
        List.of(
            readReport(template.formatted("TR", "2022-01-01", "2022-01-31")),
            readReport(template.formatted("IR", "2022-02-01", "2022-02-28")));

    assertThatThrownBy(() -> Counter51Utils.mergeReports(reports))
        .isExactlyInstanceOf(MergerException.class)
        .hasMessage("Error merging report: Report_Header properties do not match")
        .hasCauseInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void validateOfInvalidReportThrowsReportValidatorException() throws IOException {
    ObjectNode report = reportWithoutReportId();

    assertThatThrownBy(() -> Counter51Utils.validate(report, ReportType.TR))
        .isExactlyInstanceOf(ReportValidatorException.class)
        .hasMessage(NO_REPORT_ID);
  }
}
