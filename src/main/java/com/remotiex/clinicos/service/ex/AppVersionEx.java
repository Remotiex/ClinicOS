package com.remotiex.clinicos.service.ex;

import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Pattern;

/** A version of the app, such as 1.10.0. Compared by number, so 1.10.0 is newer than 1.9.0. */
public record AppVersionEx(int major, int minor, int patch) implements Comparable<AppVersionEx> {
    private static final Pattern FORMAT = Pattern.compile("\\d{1,4}\\.\\d{1,4}\\.\\d{1,4}");

    /** Empty for anything that isn't three numbers. */
    public static Optional<AppVersionEx> parse(String text) {
        if (text == null || !FORMAT.matcher(text).matches()) {
            return Optional.empty();
        }
        int[] parts = Arrays.stream(text.split("\\.")).mapToInt(Integer::parseInt).toArray();
        return Optional.of(new AppVersionEx(parts[0], parts[1], parts[2]));
    }

    @Override
    public int compareTo(AppVersionEx other) {
        int difference = Integer.compare(major, other.major);
        if (difference == 0) {
            difference = Integer.compare(minor, other.minor);
        }
        return difference == 0 ? Integer.compare(patch, other.patch) : difference;
    }
}
