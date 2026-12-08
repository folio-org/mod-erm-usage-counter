package org.olf.erm.usage.counter50;

import static org.openapitools.counter50.model.COUNTERTitleReport.JSON_PROPERTY_REPORT_HEADER;
import static org.openapitools.counter50.model.SUSHIReportHeader.JSON_PROPERTY_REPORT_I_D;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.olf.erm.usage.counter50.csv.mapper.MapperException;
import org.olf.erm.usage.counter50.csv.mapper.MapperFactory;
import org.olf.erm.usage.counter50.merger.MergerFactory;
import org.olf.erm.usage.counter50.merger.ReportsMerger;
import org.openapitools.counter50.model.COUNTERDatabaseReport;
import org.openapitools.counter50.model.COUNTERItemReport;
import org.openapitools.counter50.model.COUNTERPlatformReport;
import org.openapitools.counter50.model.COUNTERTitleReport;
import org.openapitools.counter50.model.SUSHIReportHeader;
import org.openapitools.counter50.model.SUSHIReportHeaderReportFilters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Counter5Utils {

  private static final Logger LOG = LoggerFactory.getLogger(Counter5Utils.class);

  private static final List<String> PREFIXES = List.of("PR", "DR", "TR", "IR");
  private static final String READ_ERROR_PREFIX = "Cannot read COUNTER 5 report: ";

  private static final ObjectMapper OBJECT_MAPPER =
      new ObjectMapper()
          .registerModule(new JavaTimeModule())
          .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

  private Counter5Utils() {}

  /**
   * Retrieves the default {@link ObjectMapper} instance used for handling JSON operations within
   * the COUNTER 5.0 report models.
   *
   * <p>This instance is pre-configured with necessary settings to ensure compatibility with the
   * specific JSON structures used in COUNTER 5.0 reports.
   *
   * @return the default {@link ObjectMapper} instance.
   */
  public static ObjectMapper getDefaultObjectMapper() {
    return OBJECT_MAPPER;
  }

  /**
   * Returns {@link SUSHIReportHeader} from json encoded counter 5 report.
   *
   * @param jsonContent Counter 5 reports, JSON encoded
   * @return {@link SUSHIReportHeader} of given report
   * @throws Counter5UtilsException
   */
  public static SUSHIReportHeader getSushiReportHeader(String jsonContent)
      throws Counter5UtilsException {
    try {
      JsonNode rootNode = getDefaultObjectMapper().readTree(jsonContent);
      JsonNode headerNode = rootNode.get(JSON_PROPERTY_REPORT_HEADER);
      return getDefaultObjectMapper().treeToValue(headerNode, SUSHIReportHeader.class);
    } catch (JsonProcessingException e) {
      throw new Counter5UtilsException(
          String.format("Error parsing SushiReportHeader: %s", e.getMessage()), e);
    }
  }

  /**
   * Returns {@link SUSHIReportHeader} from the given report.
   *
   * @param report Counter 5 reports. Needs to be either a {@link COUNTERDatabaseReport}, {@link
   *     COUNTERItemReport}, {@link COUNTERPlatformReport} or {@link COUNTERTitleReport}
   * @return {@link SUSHIReportHeader} of given report.
   * @throws Counter5UtilsException Throws exception if report is not an instance of classes
   *     specified above.
   */
  public static SUSHIReportHeader getSushiReportHeaderFromReportObject(Object report)
      throws Counter5UtilsException {
    if (report instanceof COUNTERDatabaseReport) {
      return ((COUNTERDatabaseReport) report).getReportHeader();
    } else if (report instanceof COUNTERItemReport) {
      return ((COUNTERItemReport) report).getReportHeader();
    } else if (report instanceof COUNTERPlatformReport) {
      return ((COUNTERPlatformReport) report).getReportHeader();
    } else if (report instanceof COUNTERTitleReport) {
      return ((COUNTERTitleReport) report).getReportHeader();
    } else {
      throw new Counter5UtilsException(
          String.format(
              "Error parsing SushiReportHeader. Report of unknown class: %s",
              report.getClass().toString()));
    }
  }

  /**
   * Checks if supplied {@link SUSHIReportHeader} contains required attributes
   *
   * @param reportHeader {@link SUSHIReportHeader}
   * @return {@code true} if valid, {@code false} otherwise
   */
  public static boolean isValidReportHeader(SUSHIReportHeader reportHeader) {
    return (reportHeader != null
        && reportHeader.getRelease() != null
        && reportHeader.getRelease().equals("5")
        && reportHeader.getReportID() != null
        && PREFIXES.stream().anyMatch(str -> reportHeader.getReportID().startsWith(str)));
  }

  /**
   * Returns {@link List} of {@link YearMonth}s as specified by "Begin_Date" and "End_Date" of given
   * {@link SUSHIReportHeader}
   *
   * @param header The {@link SUSHIReportHeader}
   * @return {@link List} of {@link YearMonth}s starting at given {@link SUSHIReportHeader}'s
   *     "Begin_Date" and ending at its "End_Date"
   */
  public static List<YearMonth> getYearMonthsFromReportHeader(SUSHIReportHeader header) {
    Objects.requireNonNull(header);

    List<LocalDate> localDateFromReportHeader = getLocalDateFromReportHeader(header);
    if (localDateFromReportHeader.isEmpty()) {
      return Collections.emptyList();
    }

    LocalDate beginDate = localDateFromReportHeader.get(0);
    LocalDate endDate = localDateFromReportHeader.get(1);
    if (beginDate.compareTo(endDate) > 0) {
      LOG.warn("Begin_Date > End_Date");
      return Collections.emptyList();
    }

    YearMonth begin = YearMonth.from(beginDate);
    YearMonth end = YearMonth.from(endDate);
    return Stream.iterate(begin, next -> next.plusMonths(1))
        .limit(begin.until(end, ChronoUnit.MONTHS) + 1)
        .collect(Collectors.toList());
  }

  /**
   * Convenience method to get {@link List} of {@link YearMonth}s from given report. For details see
   * {@link #getYearMonthsFromReportHeader(SUSHIReportHeader header)}
   *
   * @param report Counter 5 reports. Needs to be either a {@link COUNTERDatabaseReport}, {@link
   *     COUNTERItemReport}, {@link COUNTERPlatformReport} or {@link COUNTERTitleReport}
   * @return {@link List} of {@link YearMonth}s starting at given {@link SUSHIReportHeader}'s
   *     "Begin_Date" and ending at its "End_Date"
   */
  public static List<YearMonth> getYearMonthFromReport(Object report) {
    if (report instanceof COUNTERDatabaseReport) {
      return getYearMonthsFromReportHeader(((COUNTERDatabaseReport) report).getReportHeader());
    } else if (report instanceof COUNTERItemReport) {
      return getYearMonthsFromReportHeader(((COUNTERItemReport) report).getReportHeader());
    } else if (report instanceof COUNTERPlatformReport) {
      return getYearMonthsFromReportHeader(((COUNTERPlatformReport) report).getReportHeader());
    } else if (report instanceof COUNTERTitleReport) {
      return getYearMonthsFromReportHeader(((COUNTERTitleReport) report).getReportHeader());
    }
    return Collections.emptyList();
  }

  /**
   * Transforms "Begin_Date" and "End_Date" of given {@link SUSHIReportHeader} into {@link
   * LocalDate}s.
   *
   * @param header {@link SUSHIReportHeader}
   * @return {@link List} of {@link LocalDate}s containing the header's "Begin_Date" and "End_Date".
   *     Returns empty list if dates are not present, including when {@code Report_Filters} is
   *     missing or contains {@code null} entries.
   */
  public static List<LocalDate> getLocalDateFromReportHeader(SUSHIReportHeader header) {
    Objects.requireNonNull(header);
    List<SUSHIReportHeaderReportFilters> reportFilters =
        Optional.ofNullable(header.getReportFilters()).orElse(Collections.emptyList()).stream()
            .filter(Objects::nonNull)
            .toList();

    Optional<LocalDate> beginDate =
        reportFilters.stream()
            .filter(f -> f.getName() != null && f.getName().trim().equalsIgnoreCase("begin_date"))
            .findFirst()
            .map(SUSHIReportHeaderReportFilters::getValue)
            .map(s -> LocalDate.parse(s, DateTimeFormatter.ISO_DATE));
    Optional<LocalDate> endDate =
        reportFilters.stream()
            .filter(f -> f.getName() != null && f.getName().trim().equalsIgnoreCase("end_date"))
            .findFirst()
            .map(SUSHIReportHeaderReportFilters::getValue)
            .map(s -> LocalDate.parse(s, DateTimeFormatter.ISO_DATE));
    if (beginDate.isPresent() && endDate.isPresent()) {
      return Arrays.asList(beginDate.get(), endDate.get());
    } else {
      return Collections.emptyList();
    }
  }

  /**
   * Transforms and returns given Counter 5 report as a csv
   *
   * @param report Counter 5 report. Needs to be either a {@link COUNTERDatabaseReport}, {@link
   *     COUNTERItemReport}, {@link COUNTERPlatformReport} or {@link COUNTERTitleReport}
   * @return CSV representation of given report, never {@code null}.
   * @throws MapperException if the report is {@code null} or not one of the classes above, has no
   *     {@code Report_Header} or {@code Report_ID}, has an unsupported report type, has a missing,
   *     reversed or invalid {@code Begin_Date}/{@code End_Date}, or cannot be written; the message
   *     gives the reason
   */
  public static String toCSV(Object report) throws MapperException {
    return MapperFactory.createReportToCsvMapper(report).toCSV();
  }

  /**
   * Creates an object representation of given report encoded in json
   *
   * @param json JSON encoded report
   * @return {@link Object} representation of given report. It is an instance of either {@link
   *     COUNTERDatabaseReport}, {@link COUNTERItemReport}, {@link COUNTERPlatformReport} or {@link
   *     COUNTERTitleReport}, never {@code null}.
   * @throws Counter5UtilsException if {@code json} is {@code null}, cannot be parsed, has no {@code
   *     Report_Header} or {@code Report_ID}, has an unknown report type, or cannot be read as an
   *     instance of the classes specified above; the message gives the reason
   */
  public static Object fromJSON(String json) throws Counter5UtilsException {
    if (json == null) {
      throw new Counter5UtilsException(READ_ERROR_PREFIX + "no content");
    }
    try {
      // readValue, unlike readTree, rejects empty content with a parser error
      JsonNode root = getDefaultObjectMapper().readValue(json, JsonNode.class);
      JsonNode header = root == null ? null : root.get(JSON_PROPERTY_REPORT_HEADER);
      if (header == null || !header.isObject()) {
        throw new Counter5UtilsException(READ_ERROR_PREFIX + "Report_Header missing");
      }
      JsonNode reportIdNode = header.get(JSON_PROPERTY_REPORT_I_D);
      if (reportIdNode == null || !reportIdNode.isTextual() || reportIdNode.asText().isBlank()) {
        throw new Counter5UtilsException(READ_ERROR_PREFIX + "Report_ID missing");
      }
      String reportID = reportIdNode.asText().toUpperCase();
      if (reportID.startsWith("TR")) {
        return getDefaultObjectMapper().readValue(json, COUNTERTitleReport.class);
      } else if (reportID.startsWith("PR")) {
        return getDefaultObjectMapper().readValue(json, COUNTERPlatformReport.class);
      } else if (reportID.startsWith("IR")) {
        return getDefaultObjectMapper().readValue(json, COUNTERItemReport.class);
      } else if (reportID.startsWith("DR")) {
        return getDefaultObjectMapper().readValue(json, COUNTERDatabaseReport.class);
      } else {
        throw new Counter5UtilsException(
            String.format("Error converting report. Unknown report type: %s", reportID));
      }
    } catch (JsonProcessingException e) {
      throw new Counter5UtilsException(READ_ERROR_PREFIX + e.getMessage(), e);
    }
  }

  /**
   * Creates an object representation of given report encoded in csv
   *
   * @param csv CSV encoded report
   * @return {@link Object} representation of given report. It is an instance of either {@link
   *     COUNTERDatabaseReport}, {@link COUNTERItemReport}, {@link COUNTERPlatformReport} or {@link
   *     COUNTERTitleReport}.
   */
  public static Object fromCSV(String csv) throws MapperException {
    return MapperFactory.createCsvToReportMapper(csv).toReport();
  }

  /**
   * Merges COUNTER 5 reports of several months into one report. Input reports must be of same type.
   *
   * @param reports Valid types are {@link COUNTERDatabaseReport}, {@link COUNTERTitleReport},
   *     {@link COUNTERPlatformReport} & {@link COUNTERItemReport}.
   * @param <T> Valid types are {@link COUNTERDatabaseReport}, {@link COUNTERTitleReport}, {@link
   *     COUNTERPlatformReport} & {@link COUNTERItemReport}.
   * @return The merged report.
   * @throws Counter5UtilsException Throws exception if reports cannot be merged (e.g. if reports
   *     are not of the same class).
   */
  public static <T> T merge(List<T> reports) throws Counter5UtilsException {
    boolean allObjectsSameClass =
        reports.stream().map(Object::getClass).distinct().limit(2).count() <= 1;
    if (!allObjectsSameClass) {
      throw new Counter5UtilsException("Cannot merge reports. Reports not of same class.");
    }
    //noinspection unchecked
    ReportsMerger<T> merger = MergerFactory.createMerger(reports.get(0));
    return merger.merge(reports);
  }

  /**
   * Splits a COUNTER 5 report into reports of several months.
   *
   * <p>The report is not copied. Only the report, its header and its report items are created anew,
   * together with the lists they hold; every object those lists hold -- the identifiers,
   * exceptions, item components and performance entries -- is shared with {@code report}, so that
   * splitting does not need memory proportional to the number of months. Modifying a split report
   * below that level therefore modifies {@code report}, and possibly a sibling. Callers that need
   * independent reports have to copy them.
   *
   * @param report Valid types are {@link COUNTERDatabaseReport}, {@link COUNTERTitleReport}, {@link
   *     COUNTERPlatformReport} & {@link COUNTERItemReport}.
   * @return an unmodifiable {@link List} of splitted reports, in chronological order. {@code
   *     report} is left unmodified.
   * @throws Counter5UtilsException Throws exception if report is not an instance of classes
   *     specified above.
   */
  // Cannot use parameterized type as the generated report types only have Object as common
  // super-type.
  @SuppressWarnings({"rawtypes", "java:S3740"})
  public static List split(Object report) throws Counter5UtilsException {
    if (report instanceof COUNTERDatabaseReport) {
      DRReportsSplitter splitter = new DRReportsSplitter();
      return splitter.split((COUNTERDatabaseReport) report);
    } else if (report instanceof COUNTERItemReport) {
      IRReportsSplitter splitter = new IRReportsSplitter();
      return splitter.split((COUNTERItemReport) report);
    } else if (report instanceof COUNTERPlatformReport) {
      PRReportsSplitter splitter = new PRReportsSplitter();
      return splitter.split((COUNTERPlatformReport) report);
    } else if (report instanceof COUNTERTitleReport) {
      TRReportsSplitter splitter = new TRReportsSplitter();
      return splitter.split((COUNTERTitleReport) report);
    } else {
      throw new Counter5UtilsException(
          String.format(
              "Error splitting report. Report of unknown class: %s", report.getClass().toString()));
    }
  }

  public static class Counter5UtilsException extends Exception {

    public Counter5UtilsException(String message, Throwable cause) {
      super(message, cause);
    }

    public Counter5UtilsException(String message) {
      super(message);
    }
  }
}
