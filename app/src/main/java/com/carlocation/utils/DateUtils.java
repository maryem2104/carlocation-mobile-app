package com.carlocation.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DateUtils {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public static String today() {
        return SDF.format(new Date());
    }

    public static long daysBetween(String dateDebut, String dateFin) {
        try {
            Date d1 = SDF.parse(dateDebut);
            Date d2 = SDF.parse(dateFin);
            long diff = d2.getTime() - d1.getTime();
            return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            return 0;
        }
    }

    public static boolean isValidRange(String dateDebut, String dateFin) {
        return daysBetween(dateDebut, dateFin) > 0;
    }

    public static String format(Date date) {
        return SDF.format(date);
    }
}
