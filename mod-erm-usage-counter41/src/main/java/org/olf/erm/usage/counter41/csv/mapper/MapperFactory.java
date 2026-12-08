package org.olf.erm.usage.counter41.csv.mapper;

import com.google.common.base.Strings;
import java.util.Objects;
import org.apache.commons.lang3.ObjectUtils;
import org.niso.schemas.counter.Report;
import org.olf.erm.usage.counter41.csv.mapper.csv2report.BR1ToReport;
import org.olf.erm.usage.counter41.csv.mapper.csv2report.BR2ToReport;
import org.olf.erm.usage.counter41.csv.mapper.csv2report.CsvToReportMapper;
import org.olf.erm.usage.counter41.csv.mapper.csv2report.DB1ToReport;
import org.olf.erm.usage.counter41.csv.mapper.csv2report.JR1ToReport;
import org.olf.erm.usage.counter41.csv.mapper.csv2report.PR1ToReport;
import org.olf.erm.usage.counter41.csv.mapper.report2csv.BR1;
import org.olf.erm.usage.counter41.csv.mapper.report2csv.BR2;
import org.olf.erm.usage.counter41.csv.mapper.report2csv.DB1;
import org.olf.erm.usage.counter41.csv.mapper.report2csv.JR1;
import org.olf.erm.usage.counter41.csv.mapper.report2csv.PR1;
import org.olf.erm.usage.counter41.csv.mapper.report2csv.ReportToCsvMapper;

public class MapperFactory {
  private static final String BR1 = ".*(BR1|Book Report 1).*";
  private static final String BR2 = ".*(BR2|Book Report 2).*";
  private static final String DB1 = ".*(DB1|Database Report 1).*";
  private static final String JR1 = ".*(JR1|Journal Report 1)(?!(a| GOA)).*";
  private static final String PR1 = ".*(PR1|Platform Report 1).*";
  private static final String CSV_ERROR_PREFIX = "Cannot convert COUNTER 4 report to CSV: ";

  /**
   * Creates the CSV mapper for a COUNTER 4 report.
   *
   * @param report {@link Report}
   * @return {@link ReportToCsvMapper} for the report's title
   * @throws MapperException if the report is {@code null}, has no version or title, has an
   *     unsupported title, has no customer, or its report items cannot be read
   */
  public static ReportToCsvMapper createCSVMapper(Report report) throws MapperException {
    if (report == null) {
      throw new MapperException(CSV_ERROR_PREFIX + "no report");
    }
    String title = ObjectUtils.firstNonNull(report.getTitle(), report.getName(), report.getID());
    String version = report.getVersion();
    if (Strings.isNullOrEmpty(version) || Strings.isNullOrEmpty(title)) {
      throw new MapperException("Report missing report version and/or title");
    }
    try {
      return newCSVMapper(report, title, version);
    } catch (RuntimeException e) {
      throw new MapperException(
          CSV_ERROR_PREFIX + Objects.requireNonNullElseGet(e.getMessage(), e::toString), e);
    }
  }

  @SuppressWarnings("squid:S5852")
  private static ReportToCsvMapper newCSVMapper(Report report, String title, String version)
      throws MapperException {
    if (version.equals("4")) {
      if (title.matches(JR1)) {
        return new JR1(requireCustomer(report));
      }
      if (title.matches(DB1)) {
        return new DB1(requireCustomer(report));
      }
      if (title.matches(BR2)) {
        return new BR2(requireCustomer(report));
      }
      if (title.matches(PR1)) {
        return new PR1(requireCustomer(report));
      }
      if (title.matches(BR1)) {
        return new BR1(requireCustomer(report));
      }
    }
    throw new MapperException(
        String.format("No mapping found for report title '%s' and version '%s'", title, version));
  }

  private static Report requireCustomer(Report report) throws MapperException {
    if (report.getCustomer().isEmpty() || report.getCustomer().get(0) == null) {
      throw new MapperException(CSV_ERROR_PREFIX + "report has no customer");
    }
    return report;
  }

  public static CsvToReportMapper createCsvToReportMapper(String csvString) throws MapperException {
    if (csvString.startsWith("Journal Report 1 (R4)")) {
      return new JR1ToReport(csvString);
    } else if (csvString.startsWith("Platform Report 1 (R4)")) {
      return new PR1ToReport(csvString);
    } else if (csvString.startsWith("Database Report 1 (R4)")) {
      return new DB1ToReport(csvString);
    } else if (csvString.startsWith("Book Report 1 (R4)")) {
      return new BR1ToReport(csvString);
    } else if (csvString.startsWith("Book Report 2 (R4)")) {
      return new BR2ToReport(csvString);
    }
    throw new MapperException("Report type not supported");
  }

  private MapperFactory() {}
}
