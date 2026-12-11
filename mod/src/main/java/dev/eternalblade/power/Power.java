package dev.eternalblade.power;

import java.util.Locale;

/** Big FE amounts as people read them: 2B FE, 15.3M FE, 820k FE. */
public final class Power {
    private static final String[] UNITS = {"k", "M", "B", "T", "P", "E"};

    private Power() {}

    public static String format(long fe) {
        if (Math.abs(fe) < 1000) return fe + " FE";
        double value = fe;
        int unit = -1;
        while (Math.abs(value) >= 1000 && unit < UNITS.length - 1) {
            value /= 1000;
            unit++;
        }
        String number = Math.abs(value) >= 100 ? String.format(Locale.ROOT, "%.0f", value)
                : Math.abs(value) >= 10 ? String.format(Locale.ROOT, "%.1f", value) : String.format(Locale.ROOT, "%.2f", value);
        if (number.contains(".")) number = number.replaceAll("0+$", "").replaceAll("\\.$", "");
        return number + UNITS[unit] + " FE";
    }
}
