package org.olf.erm.usage.counter50.csv.mapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.olf.erm.usage.counter50.Counter5Utils;
import org.olf.erm.usage.counter50.Counter5Utils.Counter5UtilsException;
import org.olf.erm.usage.counter50.csv.mapper.csv2report.CsvToReportMapper;
import org.olf.erm.usage.counter50.csv.mapper.csv2report.DRCsvToReport;
import org.olf.erm.usage.counter50.csv.mapper.csv2report.IRCsvToReport;
import org.olf.erm.usage.counter50.csv.mapper.csv2report.PRCsvToReport;
import org.olf.erm.usage.counter50.csv.mapper.csv2report.TRCsvToReport;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.DR;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.DRD1;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.IR;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.PR;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.ReportToCsvMapper;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.TR;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.TRB1;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.TRB3;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.TRJ1;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.TRJ3;
import org.olf.erm.usage.counter50.csv.mapper.report2csv.TRJ4;
import org.openapitools.counter50.model.COUNTERDatabaseReport;
import org.openapitools.counter50.model.COUNTERItemReport;
import org.openapitools.counter50.model.COUNTERPlatformReport;
import org.openapitools.counter50.model.COUNTERTitleReport;
import org.openapitools.counter50.model.SUSHIReportHeader;

public final class MapperFactory {

  private static final String CSV_ERROR_PREFIX = "Cannot convert COUNTER 5 report to CSV: ";
  private static final String NOT_A_REPORT = "Cannot convert to CSV: not a COUNTER 5 report: ";

  private MapperFactory() {}

  /**
   * Creates the CSV mapper for a COUNTER 5 report.
   *
   * @param report {@link COUNTERDatabaseReport}, {@link COUNTERItemReport}, {@link
   *     COUNTERPlatformReport} or {@link COUNTERTitleReport}
   * @return {@link ReportToCsvMapper} for the report's type
   * @throws MapperException if the report is {@code null} or not one of the classes above, has no
   *     {@code Report_Header} or {@code Report_ID}, has an unsupported report type, or has an
   *     invalid {@code Begin_Date}/{@code End_Date}
   */
  public static ReportToCsvMapper createReportToCsvMapper(Object report) throws MapperException {
    if (report == null) {
      throw new MapperException(NOT_A_REPORT + "null");
    }
    SUSHIReportHeader header;
    try {
      header = Counter5Utils.getSushiReportHeaderFromReportObject(report);
    } catch (Counter5UtilsException e) {
      throw new MapperException(NOT_A_REPORT + report.getClass().getName(), e);
    }
    if (header == null) {
      throw new MapperException(CSV_ERROR_PREFIX + "Report_Header missing");
    }
    if (StringUtils.isBlank(header.getReportID())) {
      throw new MapperException(CSV_ERROR_PREFIX + "Report_ID missing");
    }
    try {
      return newReportToCsvMapper(report);
    } catch (DateTimeParseException e) {
      throw new MapperException(
          CSV_ERROR_PREFIX + "invalid Begin_Date or End_Date: " + e.getMessage(), e);
    } catch (IllegalArgumentException e) {
      // unsupported report type, rejected by the mapper's constructor
      throw new MapperException(e.getMessage(), e);
    } catch (RuntimeException e) {
      throw new MapperException(
          CSV_ERROR_PREFIX + Objects.requireNonNullElseGet(e.getMessage(), e::toString), e);
    }
  }

  private static ReportToCsvMapper newReportToCsvMapper(Object report) throws MapperException {
    if (report instanceof COUNTERTitleReport) {
      COUNTERTitleReport titleReport = (COUNTERTitleReport) report;
      switch (titleReport.getReportHeader().getReportID().toLowerCase()) {
        case "tr_b1":
          return new TRB1(titleReport);
        case "tr_b3":
          return new TRB3(titleReport);
        case "tr_j1":
          return new TRJ1(titleReport);
        case "tr_j3":
          return new TRJ3(titleReport);
        case "tr_j4":
          return new TRJ4(titleReport);
        default:
          return new TR(titleReport);
      }
    } else if (report instanceof COUNTERPlatformReport) {
      return new PR((COUNTERPlatformReport) report);
    } else if (report instanceof COUNTERItemReport) {
      return new IR((COUNTERItemReport) report);
    } else if (report instanceof COUNTERDatabaseReport) {
      COUNTERDatabaseReport databaseReport = (COUNTERDatabaseReport) report;
      if (databaseReport.getReportHeader().getReportID().equalsIgnoreCase("dr_d1")) {
        return new DRD1(databaseReport);
      } else {
        return new DR(databaseReport);
      }
    } else {
      throw new MapperException("Cannot create mapper");
    }
  }

  public static CsvToReportMapper createCsvToReportMapper(String csvReport) throws MapperException {
    try {
      BufferedReader br = new BufferedReader(new StringReader(csvReport));
      String firstLine = br.readLine();
      if (firstLine == null) {
        throw new MapperException("Cant read first line.");
      }

      if (firstLine.contains("Title Master Report")) {
        return new TRCsvToReport(csvReport);
      } else if (firstLine.contains("Item Master Report")) {
        return new IRCsvToReport(csvReport);
      } else if (firstLine.contains("Platform Master Report")) {
        return new PRCsvToReport(csvReport);
      } else if (firstLine.contains("Database Master Report")) {
        return new DRCsvToReport(csvReport);
      } else {
        throw new MapperException("Cannot create CsvToReportMapper. Report has unknown name.");
      }
    } catch (IOException e) {
      throw new MapperException("Cannot create CsvToReportMapper. " + e.getCause());
    }
  }
}
