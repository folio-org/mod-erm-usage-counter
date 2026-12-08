## 7.0.0 (IN PROGRESS)
* [MODEUSCNT-72](https://folio-org.atlassian.net/browse/MODEUSCNT-72) Bump Apache CXF from 4.1.4 to 4.1.7 fixing vulnerabilities
* [MODEUSCNT-73](https://folio-org.atlassian.net/browse/MODEUSCNT-73) Bump Vert.x from 5.0.10 to 5.1.5 fixing Netty vulnerabilities
* [MODEUSCNT-74](https://folio-org.atlassian.net/browse/MODEUSCNT-74) Allow both registry.countermetrics.org and registry.projectcounter.org domains for Registry_Record in COUNTER 5.1 reports
* [MODEUSCNT-66](https://folio-org.atlassian.net/browse/MODEUSCNT-66) Refactor JSON cloning into a reusable method in counter50 splitters and converters
* [MODEUSCNT-38](https://folio-org.atlassian.net/browse/MODEUSCNT-38) Don't clone reports during split. Splitting no longer returns independent deep copies: a split report shares its sub-objects with the report it was split from, so modifying one in place can change the source and the other split reports. Callers that modify split reports have to copy them first.
* [MODEUSCNT-77](https://folio-org.atlassian.net/browse/MODEUSCNT-77) Validate beans without cascading during deserialization, fixing validation cost growing quadratically with COUNTER 5.1 report size
* [MODEUSCNT-75](https://folio-org.atlassian.net/browse/MODEUSCNT-75) *BREAKING* Make the COUNTER 5.0 splitter implementation internal. The package `org.olf.erm.usage.counter50.splitter` is removed; split COUNTER 5.0 reports with `Counter5Utils.split`.
* [MODEUSCNT-79](https://folio-org.atlassian.net/browse/MODEUSCNT-79) *BREAKING* `fromJSON` and `toCSV` of `Counter4Utils` and `Counter5Utils` throw a checked exception that gives the reason instead of returning null or failing with an NPE. Callers catch it instead of checking for null.
* [MODEUSCNT-80](https://folio-org.atlassian.net/browse/MODEUSCNT-80) Make the exceptions thrown by `Counter51Utils` public, so that callers can catch them by type: `ReportConverterException`, `ReportValidatorException`, `ReportProcessingException`, `UnknownReportException`, `UnsupportedReportException`, `SplitterException` and `MergerException` in `org.olf.erm.usage.counter51`

## 6.0.0
* [MODEUSCNT-61](https://folio-org.atlassian.net/browse/MODEUSCNT-61) Create utility to convert COUNTER 5.1 Master Reports (TSV/CSV/XLSX) to JSON
* [MODEUSCNT-62](https://folio-org.atlassian.net/browse/MODEUSCNT-62) Upgrade commons-beanutils from 1.10.1 to 1.11.0 fixing CVE-2025-48734
* [MODEUSCNT-65](https://folio-org.atlassian.net/browse/MODEUSCNT-65) Separate COUNTER client models from HTTP client implementation
* [MODEUSCNT-67](https://folio-org.atlassian.net/browse/MODEUSCNT-67) Update dependencies to address multiple CVEs
* [MODEUSCNT-64](https://folio-org.atlassian.net/browse/MODEUSCNT-64) Upgrade Vert.x dependency to v5.0.6
* [MODEUSCNT-68](https://folio-org.atlassian.net/browse/MODEUSCNT-68) Migrate from Jenkins to Github Workflows
* [MODEUSCNT-69](https://folio-org.atlassian.net/browse/MODEUSCNT-69) Use order-insensitive comparison for R5.1 report attribute arrays
* [MODEUSCNT-70](https://folio-org.atlassian.net/browse/MODEUSCNT-70) Use order-insensitive comparison in report merging logic
* [MODEUSCNT-71](https://folio-org.atlassian.net/browse/MODEUSCNT-71) Bump Vert.x to 5.0.10 and Jackson to 2.21.2

## 5.0.0
* [MODEUSCNT-48](https://folio-org.atlassian.net/browse/MODEUSCNT-48) Add models and client for COUNTER 5.1
* [MODEUSCNT-49](https://folio-org.atlassian.net/browse/MODEUSCNT-49) Add utility methods to split/merge COUNTER 5.1 reports
* [MODEUSCNT-50](https://folio-org.atlassian.net/browse/MODEUSCNT-50) Adjust/Fix COUNTER 5.1 models
* [MODEUSCNT-51](https://folio-org.atlassian.net/browse/MODEUSCNT-51) Counter 5.1: Add ability to convert Master Reports into Standard Views
* [MODEUSCNT-52](https://folio-org.atlassian.net/browse/MODEUSCNT-52) Counter 5.1: Add ability to convert reports to CSV/XLSX
* [MODEUSCNT-53](https://folio-org.atlassian.net/browse/MODEUSCNT-53) Counter 5.1: IR reports are not split correctly
* [MODEUSCNT-59](https://folio-org.atlassian.net/browse/MODEUSCNT-59) Update to mod-erm-usage-counter Java 21
* [MODEUSCNT-55](https://folio-org.atlassian.net/browse/MODEUSCNT-55) Update Apache CXF to v4.1.0
* [MODEUSCNT-56](https://folio-org.atlassian.net/browse/MODEUSCNT-56) Enhance Counter 5.1 Report Validation
* [MODEUSCNT-58](https://folio-org.atlassian.net/browse/MODEUSCNT-58) Update openapi-generator to v7.12.0

## 4.1.0
* [MODEUSCNT-47](https://folio-org.atlassian.net/browse/MODEUSCNT-47) Update dependencies for Q release

## 4.0.0

* [MODEUSCNT-45](https://issues.folio.org/browse/MODEUSCNT-45) Update Counter OpenAPI specification
* Bump Guava to 32.0.1-jre
* [MODEUSCNT-44](https://issues.folio.org/browse/MODEUSCNT-44) Update to Java 17

## 3.0.0

* [MODEUSCNT-8](https://issues.folio.org/browse/MODEUSCNT-8) Switch OpenAPI generator to java/vertx
* [MODEUSCNT-37](https://issues.folio.org/browse/MODEUSCNT-37) Reduce memory usage when creating csv and xlsx data
* [MODEUSCNT-39](https://issues.folio.org/browse/MODEUSCNT-39) Incorrect format in csv/xlsx
* [MODEUSCNT-41](https://issues.folio.org/browse/MODEUSCNT-41) Merging reports fails if `Institution_ID` is missing in report header

## 2.2.7

* [MODEUSCNT-35](https://issues.folio.org/browse/MODEUSCNT-35) Update dependencies with vulnerabilities
* [MODEUSCNT-33](https://issues.folio.org/browse/MODEUSCNT-33) Replace retired Apache Oltu
* [MODEUSCNT-32](https://issues.folio.org/browse/MODEUSCNT-32) Okhttp 3 Information Exposure from illegal character in a header
* [MODEUSCNT-31](https://issues.folio.org/browse/MODEUSCNT-31) Remove unused dependencies

## 2.2.6

* [MODEUSCNT-30](https://issues.folio.org/browse/MODEUSCNT-30) Update title matching in csv mapper
* [MODEUSCNT-29](https://issues.folio.org/browse/MODEUSCNT-29) Missing report name/title definitions

## 2.2.5

* [MODEUSCNT-27](https://issues.folio.org/browse/MODEUSCNT-27) Report date only updated when a performance period exists
* [MODEUSCNT-26](https://issues.folio.org/browse/MODEUSCNT-26) Publish javadoc and sources to maven repository

## 2.2.4

* [MODEUSCNT-25](https://issues.folio.org/browse/MODEUSCNT-25) Conflicting jackson versions

## 2.2.3

* [MODEUSCNT-24](https://issues.folio.org/browse/MODEUSCNT-24) Update depencendies
* [MODEUSCNT-23](https://issues.folio.org/browse/MODEUSCNT-23) commons-beanutils Arbitrary Code Execution (CVE-2014-0114)
* [MODEUSCNT-22](https://issues.folio.org/browse/MODEUSCNT-22) Remove spring-context dependency

## 2.2.2

* [MODEUSCNT-20](https://issues.folio.org/browse/MODEUSCNT-20) Reading data from CSV reports results in invalid JSON report data

## 2.2.1

* [MODEUSCNT-19](https://issues.folio.org/browse/MODEUSCNT-19) Fix wrong column type used in PRCsvToReport.java

## 2.2.0

* [MODEUSCNT-17](https://issues.folio.org/browse/MODEUSCNT-17) Security vulnerabilites CVE-2021-21429, CVE-2021-21430
* [MODEUSCNT-16](https://issues.folio.org/browse/MODEUSCNT-16) Incorrect cell formatting in xlsx
* [MODEUSCNT-15](https://issues.folio.org/browse/MODEUSCNT-15) NullPointerException when converting master reports into standard views
* [MODEUSCNT-13](https://issues.folio.org/browse/MODEUSCNT-13) CSV files not recognized as report if the first line contains quotes
* [MODEUSCNT-11](https://issues.folio.org/browse/MODEUSCNT-11) Create csv mappings for Standard Report Views

## 2.1.0

* Add functionality for converting Master Reports into Standard Report
  Views ([MODEUSCNT-10](https://issues.folio.org/browse/MODEUSCNT-10))

## 2.0.2

* [MODEUSCNT-9](https://issues.folio.org/browse/MODEUSCNT-9) Update Counter Sushi 5.0 API
  Specification
* Bump Guava from 29.0-jre to 31.1.1-jre

## 2.0.1

* XMLGregorianCalendar serialization/deserialization mismatch (MODEUSCNT-7)

## 2.0.0

* Update to JDK11 (MODEUSCNT-3)
* Generating COP5 report from csv fails (MODEUSCNT-4)
* Add missing mappingEntries to Counter4Utils (MODEUSCNT-5)

## 1.7.0

* counter41: Add toXML() functions (MODEUSCNT-1)

## 1.6.0

* Add functions for converting csv to xlsx and vice versa (MODEUS-60)

## 1.5.0

* Add COP5 CSV mappings for multiple months (json & csv) (UIEUS-162 & MODEUS-54)

## 1.4.0

* Add COP5 CSV mappings for single months (UIEUS-106)

## 1.3.0

* counter41: Do not check vendor attributes when merging reports
* counter41: When splitting a report, do not include a ReportItem in a month when there is no
  ItemPerformance for this month
* counter41: Add method for splitting a report into separate months
* Update jackson-databind to 2.10.0
* counter41: Add report mappings for csv (JR1, PR1, DB1, BR1, BR2)
* counter41: Fix JR1 mapping incorrect DOI and PROPRIETARY ItemIdentifiers
* counter41: Dont create empty lines in csv

## 1.2.3

* Update jackson-databind to 2.9.9.3 CVE-2019-14379, CVE-2019-14439

## 1.2.2

* Update jackson-databind to 2.9.9.1 CVE-2019-12814

## 1.2.1

* counter41: Fix counting in MonthPerformanceProcessor
* counter41: Fix possible NPE when getting error messages

## 1.2.0

* Add Counter5Utils

## 1.1.0

* Add COP4 CSV mappings for reports BR1, BR2, DB1, PR1
* Add model and client for COUNTER/SUSHI 5.0

## 1.0.0

* generated model and client for COUNTER/SUSHI 4.1
* utility functions for working with reports, e.g. XML/JSON/CSV conversion
