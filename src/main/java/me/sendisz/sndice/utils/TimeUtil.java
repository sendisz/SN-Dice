package me.sendisz.sndice.utils;

import me.sendisz.sndice.files.ConfigFile;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TimeUtil {
    public static String getFormattedNow() {
        String format = ConfigFile.getDateFormat();
        String timezone = ConfigFile.getTimeZone();

        ZonedDateTime now = ZonedDateTime.now(ZoneId.of(timezone));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);

        return now.format(formatter);
    }
}
