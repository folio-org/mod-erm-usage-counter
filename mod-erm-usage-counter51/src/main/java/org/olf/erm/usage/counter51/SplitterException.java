package org.olf.erm.usage.counter51;

public class SplitterException extends RuntimeException {

  public static final String MSG_ERROR_SPLITTING_REPORT = "Error splitting report: ";

  public SplitterException(Throwable cause) {
    super(MSG_ERROR_SPLITTING_REPORT + cause.getMessage(), cause);
  }

  /** Used to reject a report that {@code splitReport} cannot make sense of. */
  public SplitterException(String message) {
    super(MSG_ERROR_SPLITTING_REPORT + message);
  }
}
