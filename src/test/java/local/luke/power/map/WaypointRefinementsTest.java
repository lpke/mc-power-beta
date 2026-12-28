package local.luke.power.map;

import static org.junit.jupiter.api.Assertions.*;
import java.time.ZonedDateTime;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;

class WaypointRefinementsTest {
  @Test void deathTimesUseLocalDateAndTwelveHourClockIncludingMidnightAndSingleDigitDates() {
    TimeZone original = TimeZone.getDefault();
    try {
      TimeZone.setDefault(TimeZone.getTimeZone("Australia/Sydney"));
      long morning = ZonedDateTime.parse("2026-03-07T00:05:00+11:00[Australia/Sydney]").toInstant().toEpochMilli();
      assertEquals("7/3 12:05", WaypointTimes.compact(morning));
      assertEquals("12:05", WaypointTimes.time(morning));
      assertEquals("7/3/2026 12:05 AM", WaypointTimes.detail(morning));
      long afternoon = ZonedDateTime.parse("2026-10-20T15:09:00+11:00[Australia/Sydney]").toInstant().toEpochMilli();
      assertEquals("20/10 03:09", WaypointTimes.compact(afternoon));
      assertEquals("03:09", WaypointTimes.time(afternoon));
      assertEquals("20/10/2026 03:09 PM", WaypointTimes.detail(afternoon));
      TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
      assertEquals("6/3 01:05", WaypointTimes.compact(morning), "cached label must track timezone changes");
      assertEquals("01:05", WaypointTimes.time(morning));
    } finally { TimeZone.setDefault(original); }
  }

  @Test void markerSizeAndBobModeValidateAndFacetsRetainDistinctLightAndShade() {
    var settings = new MapSettings(); settings.validate();
    assertEquals(0x00ecff, settings.destinationArrowColor);
    assertEquals(85, settings.worldMapWaypointSize); assertEquals(1, settings.waypointBobbing);
    settings.waypointBobbing = 1; settings.validate();
    settings.waypointBobbing = 2; assertThrows(IllegalArgumentException.class, settings::validate);
    settings.waypointBobbing = 0; settings.worldMapWaypointSize = 151;
    assertThrows(IllegalArgumentException.class, settings::validate);
    assertNotEquals(WaypointSymbols.facetColor(0xffcc33, 1), WaypointSymbols.facetColor(0xffcc33, 3));
  }
}
