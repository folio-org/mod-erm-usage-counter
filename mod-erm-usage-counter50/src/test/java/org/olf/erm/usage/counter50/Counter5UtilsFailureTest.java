package org.olf.erm.usage.counter50;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.junit.Test;
import org.olf.erm.usage.counter50.Counter5Utils.Counter5UtilsException;
import org.olf.erm.usage.counter50.csv.mapper.MapperException;
import org.openapitools.counter50.model.COUNTERTitleReport;
import org.openapitools.counter50.model.COUNTERTitleUsage;
import org.openapitools.counter50.model.SUSHIReportHeader;
import org.openapitools.counter50.model.SUSHIReportHeaderReportFilters;

public class Counter5UtilsFailureTest {

  private static final String READ_ERROR = "Cannot read COUNTER 5 report: ";
  private static final String CSV_ERROR = "Cannot convert COUNTER 5 report to CSV: ";
  private static final String PERIOD_2020 =
      "\"Report_Filters\":[{\"Name\":\"Begin_Date\",\"Value\":\"2020-01-01\"},"
          + "{\"Name\":\"End_Date\",\"Value\":\"2020-02-29\"}]";

  private static void assertReadFailsWithParserReason(String json) {
    assertThatThrownBy(() -> Counter5Utils.fromJSON(json))
        .isInstanceOf(Counter5UtilsException.class)
        .hasMessageStartingWith(READ_ERROR)
        .hasCauseInstanceOf(JsonProcessingException.class);
  }

  private static void assertReadFailsWithMessage(String json, String message) {
    assertThatThrownBy(() -> Counter5Utils.fromJSON(json))
        .isInstanceOf(Counter5UtilsException.class)
        .hasMessage(message);
  }

  @Test
  public void fromJSONWithInvalidJsonThrowsWithParserReason() {
    assertReadFailsWithParserReason("not json");
    assertThatThrownBy(() -> Counter5Utils.fromJSON("not json"))
        .hasMessageContaining("Unrecognized token 'not'");
  }

  @Test
  public void fromJSONWithNullThrows() {
    assertReadFailsWithMessage(null, READ_ERROR + "no content");
  }

  @Test
  public void fromJSONWithEmptyStringThrowsWithParserReason() {
    assertReadFailsWithParserReason("");
  }

  @Test
  public void fromJSONWithInvalidReportBodyThrowsWithParserReason() {
    assertReadFailsWithParserReason(
        "{\"Report_Header\":{\"Report_ID\":\"TR\"},\"Report_Items\":5}");
  }

  @Test
  public void fromJSONWithoutReportHeaderThrows() {
    assertReadFailsWithMessage("{}", READ_ERROR + "Report_Header missing");
  }

  @Test
  public void fromJSONWithArrayRootThrows() {
    assertReadFailsWithMessage("[]", READ_ERROR + "Report_Header missing");
  }

  @Test
  public void fromJSONWithJsonNullThrows() {
    assertReadFailsWithMessage("null", READ_ERROR + "Report_Header missing");
  }

  @Test
  public void fromJSONWithReportHeaderNotAnObjectThrows() {
    assertReadFailsWithMessage("{\"Report_Header\":\"x\"}", READ_ERROR + "Report_Header missing");
  }

  @Test
  public void fromJSONWithoutReportIdThrows() {
    assertReadFailsWithMessage("{\"Report_Header\":{}}", READ_ERROR + "Report_ID missing");
  }

  @Test
  public void fromJSONWithReportIdJsonNullThrows() {
    assertReadFailsWithMessage(
        "{\"Report_Header\":{\"Report_ID\":null}}", READ_ERROR + "Report_ID missing");
  }

  @Test
  public void fromJSONWithEmptyReportIdThrows() {
    assertReadFailsWithMessage(
        "{\"Report_Header\":{\"Report_ID\":\"\"}}", READ_ERROR + "Report_ID missing");
  }

  @Test
  public void fromJSONWithUnknownReportIdThrows() {
    assertReadFailsWithMessage(
        "{\"Report_Header\":{\"Report_ID\":\"XYZ\"}}",
        "Error converting report. Unknown report type: XYZ");
  }

  private static COUNTERTitleReport titleReport(String json) throws JsonProcessingException {
    return Counter5Utils.getDefaultObjectMapper().readValue(json, COUNTERTitleReport.class);
  }

  @Test
  public void toCSVWithNullThrows() {
    assertThatThrownBy(() -> Counter5Utils.toCSV(null))
        .isInstanceOf(MapperException.class)
        .hasMessage("Cannot convert to CSV: not a COUNTER 5 report: null");
  }

  @Test
  public void toCSVWithObjectThatIsNoReportThrows() {
    assertThatThrownBy(() -> Counter5Utils.toCSV("x"))
        .isInstanceOf(MapperException.class)
        .hasMessage("Cannot convert to CSV: not a COUNTER 5 report: java.lang.String");
  }

  @Test
  public void toCSVWithoutReportHeaderThrows() {
    assertThatThrownBy(() -> Counter5Utils.toCSV(new COUNTERTitleReport()))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "Report_Header missing");
  }

  @Test
  public void toCSVWithoutReportIdThrows() {
    assertThatThrownBy(() -> Counter5Utils.toCSV(titleReport("{\"Report_Header\":{}}")))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "Report_ID missing");
  }

  @Test
  public void toCSVWithUnsupportedReportIdThrows() {
    String json = "{\"Report_Header\":{\"Report_ID\":\"TR_X\"," + PERIOD_2020 + "}}";
    assertThatThrownBy(() -> Counter5Utils.toCSV(titleReport(json)))
        .isInstanceOf(MapperException.class)
        .hasMessageStartingWith("Invalid report type 'TR_X'. Possible types are TR, TR_B1");
  }

  @Test
  public void toCSVWithoutReportingPeriodThrows() {
    assertThatThrownBy(
            () -> Counter5Utils.toCSV(titleReport("{\"Report_Header\":{\"Report_ID\":\"TR\"}}")))
        .isInstanceOf(MapperException.class)
        .hasMessage(
            CSV_ERROR
                + "no reporting period, Begin_Date or End_Date missing, or Begin_Date after"
                + " End_Date");
  }

  @Test
  public void toCSVWithNullReportFiltersThrows() {
    for (String filters : new String[] {"null", "[null]"}) {
      String json = "{\"Report_Header\":{\"Report_ID\":\"TR\",\"Report_Filters\":" + filters + "}}";
      assertThatThrownBy(() -> Counter5Utils.toCSV(titleReport(json)))
          .as(filters)
          .isInstanceOf(MapperException.class)
          .hasMessageStartingWith(CSV_ERROR + "no reporting period");
    }
  }

  @Test
  public void toCSVWithBeginDateAfterEndDateThrows() {
    String json =
        "{\"Report_Header\":{\"Report_ID\":\"TR\",\"Report_Filters\":["
            + "{\"Name\":\"Begin_Date\",\"Value\":\"2020-03-01\"},"
            + "{\"Name\":\"End_Date\",\"Value\":\"2020-02-29\"}]}}";
    assertThatThrownBy(() -> Counter5Utils.toCSV(titleReport(json)))
        .isInstanceOf(MapperException.class)
        .hasMessageStartingWith(CSV_ERROR + "no reporting period")
        .hasMessageContaining("Begin_Date after End_Date");
  }

  @Test
  public void toCSVWithInvalidBeginDateThrows() {
    String json =
        "{\"Report_Header\":{\"Report_ID\":\"TR\",\"Report_Filters\":["
            + "{\"Name\":\"Begin_Date\",\"Value\":\"2020-13-01\"},"
            + "{\"Name\":\"End_Date\",\"Value\":\"2020-02-29\"}]}}";
    assertThatThrownBy(() -> Counter5Utils.toCSV(titleReport(json)))
        .isInstanceOf(MapperException.class)
        .hasMessageStartingWith(CSV_ERROR + "invalid Begin_Date or End_Date: ")
        .hasMessageContaining("2020-13-01")
        .hasCauseInstanceOf(DateTimeParseException.class);
  }

  @Test
  public void toCSVWithUnreadablePerformanceThrowsWithCause() {
    String json =
        "{\"Report_Header\":{\"Report_ID\":\"TR\","
            + PERIOD_2020
            + "},\"Report_Items\":[{\"Title\":\"t\",\"Performance\":[{}]}]}";
    assertThatThrownBy(() -> Counter5Utils.toCSV(titleReport(json)))
        .isInstanceOf(MapperException.class)
        .hasMessageStartingWith(CSV_ERROR)
        .hasCauseInstanceOf(NullPointerException.class);
  }

  @Test
  public void toCSVWithInstitutionIdWithoutTypeThrows() {
    String json =
        "{\"Report_Header\":{\"Report_ID\":\"TR\",\"Institution_ID\":[{\"Value\":\"x\"}],"
            + PERIOD_2020
            + "}}";
    assertThatThrownBy(() -> Counter5Utils.toCSV(titleReport(json)))
        .isInstanceOf(MapperException.class)
        .hasMessageStartingWith(CSV_ERROR)
        .hasCauseInstanceOf(NullPointerException.class);
  }

  @Test
  public void toCSVWithFailureWithoutMessageWhileCreatingMapperNamesTheException() {
    SUSHIReportHeader header =
        new SUSHIReportHeader() {
          @Override
          public List<SUSHIReportHeaderReportFilters> getReportFilters() {
            throw new IllegalStateException();
          }
        }.reportID("TR");
    COUNTERTitleReport report = new COUNTERTitleReport().reportHeader(header);
    assertThatThrownBy(() -> Counter5Utils.toCSV(report))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "java.lang.IllegalStateException");
  }

  @Test
  public void toCSVWithFailureWithoutMessageWhileWritingNamesTheException() throws Exception {
    COUNTERTitleReport source =
        titleReport("{\"Report_Header\":{\"Report_ID\":\"TR\"," + PERIOD_2020 + "}}");
    COUNTERTitleReport report =
        new COUNTERTitleReport() {
          @Override
          public List<COUNTERTitleUsage> getReportItems() {
            throw new IllegalStateException();
          }
        }.reportHeader(source.getReportHeader());
    assertThatThrownBy(() -> Counter5Utils.toCSV(report))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "java.lang.IllegalStateException");
  }
}
