package checks;

import java.util.TimeZone;

class TimeZoneIdCheckSample {

  private static final String VALID_CONST = "America/Los_Angeles";
  private static final String INVALID_CONST = "America/Los_Angele";
  private static final String SPACED_CONST = "America/Los Angeles";

  void namedIds() {
    TimeZone.getTimeZone("America/Los_Angele");

    TimeZone.getTimeZone("America/New_Yorkk");

    TimeZone.getTimeZone("Europe/Pariss");

    TimeZone.getTimeZone("Unknown/Invalid_Zone");

  }

  void quickFixes() {
    TimeZone.getTimeZone("America/Los Angeles");

    // fix@qf1 {{Replace spaces with underscores}}


    TimeZone.getTimeZone("America/New York");

    // fix@qf2 {{Replace spaces with underscores}}


    TimeZone.getTimeZone("America/Port of Spain");

    // fix@qf3 {{Replace spaces with underscores}}


    TimeZone.getTimeZone("Some Unknown City");

  }

  void customOffsets() {
    TimeZone.getTimeZone("GMT+24");

    TimeZone.getTimeZone("GMT-25");

    TimeZone.getTimeZone("GMT+01:60");

    TimeZone.getTimeZone("GMT-8:99");

    TimeZone.getTimeZone("GMT+1260");

    TimeZone.getTimeZone("GMT+01:00:60");

    TimeZone.getTimeZone("GMT+010030");

    TimeZone.getTimeZone("GMT-080030");

    TimeZone.getTimeZone("GMT+0100:30");

    TimeZone.getTimeZone("GMT+01:0030");

    TimeZone.getTimeZone("GMT1");

    TimeZone.getTimeZone("GMT12");

    TimeZone.getTimeZone("GMT+");

    TimeZone.getTimeZone("GMT+ ");

    TimeZone.getTimeZone("GMT- ");

    TimeZone.getTimeZone("UTC+0");

    TimeZone.getTimeZone("UTC+1");

    TimeZone.getTimeZone("UT+1");

  }

  void constantsAndConcatenation() {
    TimeZone.getTimeZone(VALID_CONST);
    TimeZone.getTimeZone(INVALID_CONST);

    TimeZone.getTimeZone(SPACED_CONST);

    TimeZone.getTimeZone("America/" + "Los_Angeles");
    TimeZone.getTimeZone("America/" + "Los_Angele");

    TimeZone.getTimeZone("America/" + "Los Angeles");

  }

  void dynamicAndEdgeCases(String dynamicZone) {
    TimeZone.getTimeZone(dynamicZone);
    TimeZone.getTimeZone(getDynamicZone());
    TimeZone.getTimeZone((String) null);
    TimeZone.getTimeZone(java.time.ZoneId.of("UTC"));
    java.time.ZoneId.of("America/Los_Angeles");
    new OtherClass().getTimeZone("America/Los_Angele");
  }

  void compliantCases() {
    TimeZone.getTimeZone("America/Los_Angeles");
    TimeZone.getTimeZone("America/New_York");
    TimeZone.getTimeZone("Europe/Paris");
    TimeZone.getTimeZone("UTC");
    TimeZone.getTimeZone("GMT");
    TimeZone.getTimeZone("PST");
    TimeZone.getTimeZone("EST");
    TimeZone.getTimeZone("HST");
    TimeZone.getTimeZone("CST");
    TimeZone.getTimeZone("JST");
    TimeZone.getTimeZone("US/Pacific");
    TimeZone.getTimeZone("Etc/GMT+8");
    TimeZone.getTimeZone("SystemV/PST8");

    TimeZone.getTimeZone("GMT+10");
    TimeZone.getTimeZone("GMT-8");
    TimeZone.getTimeZone("GMT+0");
    TimeZone.getTimeZone("GMT-0");
    TimeZone.getTimeZone("GMT+00:00");
    TimeZone.getTimeZone("GMT-8:00");
    TimeZone.getTimeZone("GMT+12:30");
    TimeZone.getTimeZone("GMT+0800");
    TimeZone.getTimeZone("GMT-0800");
    TimeZone.getTimeZone("GMT+123");
    TimeZone.getTimeZone("GMT-800");
    TimeZone.getTimeZone("GMT+23");
    TimeZone.getTimeZone("GMT-23");
    TimeZone.getTimeZone("GMT+23:59");
    TimeZone.getTimeZone("GMT-2359");

    TimeZone.getTimeZone("GMT+01:00:30");
    TimeZone.getTimeZone("GMT-8:00:00");
    TimeZone.getTimeZone("GMT+00:00:00");
    TimeZone.getTimeZone("GMT+23:59:59");
    TimeZone.getTimeZone("GMT-23:59:59");
  }

  private String getDynamicZone() {
    return "America/New_York";
  }

  private static class OtherClass {
    public TimeZone getTimeZone(String id) {
      return null;
    }
  }
}
