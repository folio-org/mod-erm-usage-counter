package org.olf.erm.usage.counter51;

public class MergerException extends RuntimeException {

  public static final String MSG_ERROR_MERGING_REPORT = "Error merging report: ";

  public MergerException(Throwable cause) {
    super(MSG_ERROR_MERGING_REPORT + cause.getMessage(), cause);
  }
}
