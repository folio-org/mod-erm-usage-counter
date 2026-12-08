package org.olf.erm.usage.counter41;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.niso.schemas.counter.DateRange;
import org.niso.schemas.counter.Metric;
import org.niso.schemas.counter.MetricType;
import org.niso.schemas.counter.PerformanceCounter;
import org.niso.schemas.counter.Report;
import org.niso.schemas.counter.Report.Customer;
import org.niso.schemas.counter.ReportItem;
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

  @Test
  public void toCSVWithNullCustomerThrows() {
    Report report = createReport("Journal Report 1 (R4)");
    report.setCustomer(Arrays.asList((Customer) null));
    assertThatThrownBy(() -> Counter4Utils.toCSV(report))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "report has no customer");
  }

  private static Report createJR1WithPerformance(Metric metric) {
    ReportItem item = new ReportItem();
    item.setItemName("t");
    item.getItemPerformance().add(metric);
    Customer customer = new Customer();
    customer.getReportItems().add(item);
    Report report = createReport("Journal Report 1 (R4)");
    report.setCustomer(List.of(customer));
    return report;
  }

  @Test
  public void toCSVWithItemPerformanceWithoutPeriodThrows() {
    Report report = createJR1WithPerformance(new Metric());
    assertThatThrownBy(() -> Counter4Utils.toCSV(report))
        .isInstanceOf(MapperException.class)
        .hasMessageStartingWith(CSV_ERROR)
        .hasCauseInstanceOf(NullPointerException.class);
  }

  @Test
  public void toCSVWithInstanceWithoutMetricTypeThrows() {
    DateRange period = new DateRange();
    period.setBegin(LocalDate.of(2020, 1, 1));
    period.setEnd(LocalDate.of(2020, 1, 31));
    PerformanceCounter counter = new PerformanceCounter();
    counter.setCount(BigInteger.ONE);
    Metric metric = new Metric();
    metric.setPeriod(period);
    metric.getInstance().add(counter);
    Report report = createJR1WithPerformance(metric);
    assertThatThrownBy(() -> Counter4Utils.toCSV(report))
        .isInstanceOf(MapperException.class)
        .hasMessageStartingWith(CSV_ERROR)
        .hasCauseInstanceOf(NullPointerException.class);
  }

  @Test
  public void toCSVWithFailureWithoutMessageWhileCreatingMapperNamesTheException() {
    Customer customer =
        new Customer() {
          @Override
          public List<ReportItem> getReportItems() {
            throw new IllegalStateException();
          }
        };
    Report report = createReport("Journal Report 1 (R4)");
    report.setCustomer(List.of(customer));
    assertThatThrownBy(() -> Counter4Utils.toCSV(report))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "java.lang.IllegalStateException");
  }

  @Test
  public void toCSVWithFailureWithoutMessageWhileWritingNamesTheException() {
    DateRange period = new DateRange();
    period.setBegin(LocalDate.of(2020, 1, 1));
    period.setEnd(LocalDate.of(2020, 1, 31));
    PerformanceCounter counter =
        new PerformanceCounter() {
          @Override
          public MetricType getMetricType() {
            throw new IllegalStateException();
          }
        };
    Metric metric = new Metric();
    metric.setPeriod(period);
    metric.getInstance().add(counter);
    assertThatThrownBy(() -> Counter4Utils.toCSV(createJR1WithPerformance(metric)))
        .isInstanceOf(MapperException.class)
        .hasMessage(CSV_ERROR + "java.lang.IllegalStateException");
  }
}
