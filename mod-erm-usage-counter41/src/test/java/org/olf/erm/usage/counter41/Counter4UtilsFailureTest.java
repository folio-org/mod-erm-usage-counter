package org.olf.erm.usage.counter41;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.List;
import org.junit.Test;
import org.niso.schemas.counter.Report;
import org.niso.schemas.counter.Report.Customer;
import org.olf.erm.usage.counter41.Counter4Utils.ReportParseException;
import org.olf.erm.usage.counter41.csv.mapper.MapperException;

public class Counter4UtilsFailureTest {

  private static final String CSV_ERROR = "Cannot convert COUNTER 4 report to CSV: ";

  @Test
  public void fromJSONWithInvalidJsonThrowsWithParserReason() {
    assertThatThrownBy(() -> Counter4Utils.fromJSON("not json"))
        .isInstanceOf(ReportParseException.class)
        .hasMessageStartingWith("Cannot read COUNTER 4 report: ")
        .hasMessageContaining("Unrecognized token 'not'")
        .hasCauseInstanceOf(JsonProcessingException.class);
  }

  @Test
  public void fromJSONWithNullThrows() {
    assertThatThrownBy(() -> Counter4Utils.fromJSON(null))
        .isInstanceOf(ReportParseException.class)
        .hasMessage("Cannot read COUNTER 4 report: no content");
  }

  @Test
  public void fromJSONWithEmptyStringThrows() {
    assertThatThrownBy(() -> Counter4Utils.fromJSON(""))
        .isInstanceOf(ReportParseException.class)
        .hasMessageStartingWith("Cannot read COUNTER 4 report: ")
        .hasCauseInstanceOf(JsonProcessingException.class);
  }

  @Test
  public void fromJSONWithJsonNullThrows() {
    assertThatThrownBy(() -> Counter4Utils.fromJSON("null"))
        .isInstanceOf(ReportParseException.class)
        .hasMessage("Cannot read COUNTER 4 report: no content");
  }

  private static Report createReport(String title) {
    Report report = new Report();
    report.setVersion("4");
    report.setTitle(title);
    return report;
  }

  @Test
  public void toCSVWithNullThrows() {
    assertThatThrownBy(() -> Counter4Utils.toCSV(null))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "no report");
  }

  @Test
  public void toCSVWithoutVersionAndTitleThrows() {
    assertThatThrownBy(() -> Counter4Utils.toCSV(new Report()))
        .isInstanceOf(MapperException.class)
        .hasMessage("Report missing report version and/or title");
  }

  @Test
  public void toCSVWithUnsupportedTitleThrows() {
    assertThatThrownBy(() -> Counter4Utils.toCSV(createReport("Report XYZ")))
        .isInstanceOf(MapperException.class)
        .hasMessage("No mapping found for report title 'Report XYZ' and version '4'");
  }

  @Test
  public void toCSVWithoutCustomerThrows() {
    for (String title :
        List.of(
            "Journal Report 1 (R4)",
            "Database Report 1 (R4)",
            "Book Report 2 (R4)",
            "Platform Report 1 (R4)",
            "Book Report 1 (R4)")) {
      assertThatThrownBy(() -> Counter4Utils.toCSV(createReport(title)))
          .as(title)
          .isInstanceOf(MapperException.class)
          .hasMessage(CSV_ERROR + "report has no customer");
    }
  }

  @Test
  public void toCSVWithoutReportItemsThrows() {
    Report report = createReport("Journal Report 1 (R4)");
    report.setCustomer(List.of(new Customer()));
    assertThatThrownBy(() -> Counter4Utils.toCSV(report))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "no reporting period, the report has no report items with usage");
  }
}
