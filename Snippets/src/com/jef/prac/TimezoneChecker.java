package com.jef.prac;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAccessor;

public class TimezoneChecker {
    public static boolean hasTimezoneDetail(String timestamp) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM uuuu HH:mm:ss");
        try {
            TemporalAccessor parsedDate = formatter.parse(timestamp);
            // Convert to OffsetDateTime or ZonedDateTime to check for time zone information
            OffsetDateTime offsetDateTime = OffsetDateTime.from(parsedDate);
            ZonedDateTime zonedDateTime = ZonedDateTime.from(parsedDate);
            return offsetDateTime.getOffset() != null || zonedDateTime.getZone() != null;
        } catch (DateTimeParseException | UnsupportedOperationException | ClassCastException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        String timestamp = "15 Nov 2024 15:43:00 UTC";
        if (hasTimezoneDetail(timestamp)) {
            System.out.println("The timestamp has timezone detail.");
        } else {
            System.out.println("The timestamp does not have timezone detail.");
        }
    }
}


