package org.olf.erm.usage.counter41;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.Test;
import org.olf.erm.usage.counter41.Counter4Utils.ReportParseException;

public class Counter4UtilsFailureTest {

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
}
