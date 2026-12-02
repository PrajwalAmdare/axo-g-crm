package com.axog.crm.util;

import com.axog.crm.exception.BadRequestException;

import java.time.YearMonth;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Standardizes construction start month/year values into canonical {@code MM/YYYY}
 * format (for example, {@code 05/24}, {@code 5/24}, {@code 2024-05}, or {@code May 24}
 * all become {@code 05/2024}).
 */
public final class WorkDateNormalizer {

    private static final String[] FULL_MONTHS = {
            "january", "february", "march", "april", "may", "june",
            "july", "august", "september", "october", "november", "december"
    };
    private static final String[] SHORT_MONTHS = {
            "jan", "feb", "mar", "apr", "may", "jun",
            "jul", "aug", "sep", "oct", "nov", "dec"
    };

    // M/YYYY, MM/YYYY, M-YYYY, MM.YYYY, M YYYY, or 2-digit year variants (05/24, 5/24, 05-24)
    private static final Pattern MONTH_YEAR_PATTERN = Pattern.compile(
            "^(\\d{1,2})\\s*[/\\-.\\s]\\s*(\\d{2}|\\d{4})$");

    // YYYY-MM, YYYY/M, YYYY.MM
    private static final Pattern YEAR_FIRST_PATTERN = Pattern.compile(
            "^(\\d{4})\\s*[/\\-.\\s]\\s*(\\d{1,2})$");

    // DD/MM/YYYY, DD-MM-YYYY, DD/MM/YY, DD-MM-YY
    private static final Pattern DAY_MONTH_YEAR_PATTERN = Pattern.compile(
            "^(\\d{1,2})\\s*[/\\-.]\\s*(\\d{1,2})\\s*[/\\-.]\\s*(\\d{2}|\\d{4})$");

    // YYYY-MM-DD, YYYY/MM/DD
    private static final Pattern ISO_DATE_PATTERN = Pattern.compile(
            "^(\\d{4})\\s*[/\\-.]\\s*(\\d{1,2})\\s*[/\\-.]\\s*(\\d{1,2})$");

    private WorkDateNormalizer() {
    }

    /**
     * Parses a raw work date string into a {@link YearMonth}, or returns {@code null}
     * if empty or invalid/unparseable.
     */
    public static YearMonth parseYearMonth(String rawDate) {
        if (rawDate == null) {
            return null;
        }
        String clean = rawDate.trim();
        if (clean.isEmpty()) {
            return null;
        }

        Matcher m = MONTH_YEAR_PATTERN.matcher(clean);
        if (m.matches()) {
            return toValidYearMonth(Integer.parseInt(m.group(1)), expandYear(m.group(2)));
        }

        m = YEAR_FIRST_PATTERN.matcher(clean);
        if (m.matches()) {
            return toValidYearMonth(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)));
        }

        m = ISO_DATE_PATTERN.matcher(clean);
        if (m.matches()) {
            return toValidYearMonth(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)));
        }

        m = DAY_MONTH_YEAR_PATTERN.matcher(clean);
        if (m.matches()) {
            return toValidYearMonth(Integer.parseInt(m.group(2)), expandYear(m.group(3)));
        }

        // Match month names (e.g. "June 2026", "May 24", "Sept, 2025", "Jun-24")
        String lower = clean.toLowerCase(Locale.ENGLISH);
        for (int i = 0; i < 12; i++) {
            String rest = stripMonthPrefix(lower, FULL_MONTHS[i]);
            if (rest == null && i == 8) {
                rest = stripMonthPrefix(lower, "sept");
            }
            if (rest == null) {
                rest = stripMonthPrefix(lower, SHORT_MONTHS[i]);
            }
            if (rest != null && rest.matches("^\\d{2}|\\d{4}$")) {
                return toValidYearMonth(i + 1, expandYear(rest));
            }
        }

        return null;
    }

    /**
     * Formats a raw date string to {@code MM/YYYY} if valid, or throws {@link BadRequestException}
     * if a non-blank string cannot be interpreted as a valid month and year.
     */
    public static String normalizeForWrite(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            return null;
        }
        YearMonth ym = parseYearMonth(rawDate);
        if (ym == null) {
            throw new BadRequestException(
                    "Invalid Work Month/Year '" + rawDate.trim() + "'. Please use MM/YYYY format (e.g. 05/2024).");
        }
        return format(ym);
    }

    /**
     * Formats a raw date string to {@code MM/YYYY} when parseable, leaving null/unrecognized
     * legacy values intact without failing reads.
     */
    public static String normalizeLenient(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            return null;
        }
        YearMonth ym = parseYearMonth(rawDate);
        return ym != null ? format(ym) : rawDate.trim();
    }

    public static String format(YearMonth ym) {
        return String.format("%02d/%04d", ym.getMonthValue(), ym.getYear());
    }

    /**
     * Generates lowercase database lookup variants for a target {@link YearMonth}
     * (including {@code 05/2024}, {@code 5/2024}, {@code 05/24}, {@code 5/24}, {@code may 24}, etc.)
     * so month queries work fast in SQL even before legacy rows are rewritten.
     */
    public static java.util.List<String> buildDbLookupVariants(YearMonth ym) {
        if (ym == null) {
            return java.util.Collections.emptyList();
        }
        int m = ym.getMonthValue();
        int y4 = ym.getYear();
        String mm = String.format("%02d", m);
        String m1 = String.valueOf(m);
        String yyyy = String.format("%04d", y4);
        String yy = yyyy.substring(2);

        java.util.LinkedHashSet<String> variants = new java.util.LinkedHashSet<>();
        String[] monthNums = m < 10 ? new String[]{mm, m1} : new String[]{mm};
        String[] years = new String[]{yyyy, yy};
        char[] seps = new char[]{'/', '-', '.', ' '};

        for (String mn : monthNums) {
            for (String yr : years) {
                for (char sep : seps) {
                    variants.add(mn + sep + yr);
                }
            }
            for (char sep : seps) {
                variants.add(yyyy + sep + mn);
            }
        }

        String fullName = FULL_MONTHS[m - 1];
        String shortName = SHORT_MONTHS[m - 1];
        for (String name : (m == 9 ? new String[]{fullName, shortName, "sept"} : new String[]{fullName, shortName})) {
            for (String yr : years) {
                variants.add(name + " " + yr);
                variants.add(name + "-" + yr);
                variants.add(name + ", " + yr);
                variants.add(name + "/" + yr);
            }
        }
        return new java.util.ArrayList<>(variants);
    }

    private static int expandYear(String yearToken) {
        int val = Integer.parseInt(yearToken);
        if (yearToken.length() == 2) {
            return val >= 80 ? (1900 + val) : (2000 + val);
        }
        return val;
    }

    private static YearMonth toValidYearMonth(int month, int year) {
        if (month < 1 || month > 12 || year < 1980 || year > 2099) {
            return null;
        }
        return YearMonth.of(year, month);
    }

    private static String stripMonthPrefix(String lower, String monthToken) {
        if (!lower.startsWith(monthToken)) {
            return null;
        }
        String tail = lower.substring(monthToken.length());
        if (!tail.isEmpty() && Character.isLetter(tail.charAt(0))) {
            return null;
        }
        return tail.replaceFirst("^[\\s,/\\-.]+", "").trim();
    }
}
