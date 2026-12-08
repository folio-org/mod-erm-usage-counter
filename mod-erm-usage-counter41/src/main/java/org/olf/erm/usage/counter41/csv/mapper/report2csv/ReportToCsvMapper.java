package org.olf.erm.usage.counter41.csv.mapper.report2csv;

import org.olf.erm.usage.counter41.csv.mapper.MapperException;

public interface ReportToCsvMapper {

  /**
   * Returns a CSV representation of the report.
   *
   * @return CSV formatted String, never {@code null}
   * @throws MapperException if the report cannot be converted; the message gives the reason
   */
  String toCSV() throws MapperException;
}
