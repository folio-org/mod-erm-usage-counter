package org.olf.erm.usage.counter50;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.Test;
import org.olf.erm.usage.counter50.Counter5Utils.Counter5UtilsException;

public class Counter5UtilsFailureTest {

  private static final String READ_ERROR = "Cannot read COUNTER 5 report: ";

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
}
