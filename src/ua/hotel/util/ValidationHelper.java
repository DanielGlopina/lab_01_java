package ua.hotel.util;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

final class ValidationHelper {

    static final Set<String> ROOM_TYPES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("SINGLE", "DOUBLE", "SUITE", "DELUXE")));
    static final Set<String> BOOKING_STATUSES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("CONFIRMED", "CHECKED_IN", "CHECKED_OUT", "CANCELLED")));

    private ValidationHelper() {
    }

    static <T> T requireNotNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null, got: null");
        }
        return value;
    }

    static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank, got: " + value);
        }
        return value;
    }

    static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than 0, got: " + value);
        }
        return value;
    }

    static double requirePositive(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be a finite number greater than 0, got: " + value);
        }
        return value;
    }

    static int requireInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(fieldName + " must be between " + min + " and " + max
                    + ", got: " + value);
        }
        return value;
    }

    static String requireOneOf(String value, String fieldName, Set<String> allowedValues) {
        String normalized = FormatHelper.normalize(requireNotBlank(value, fieldName));
        if (!allowedValues.contains(normalized)) {
            throw new IllegalArgumentException(fieldName + " must be one of " + allowedValues + ", got: " + value);
        }
        return normalized;
    }

    static LocalDate requireAdultBirthDate(LocalDate birthDate, String fieldName) {
        requireNotNull(birthDate, fieldName);
        LocalDate latestAllowedBirthDate = LocalDate.now().minusYears(18);
        if (birthDate.isAfter(latestAllowedBirthDate)) {
            throw new IllegalArgumentException(fieldName + " must be on or before "
                    + latestAllowedBirthDate + " (age at least 18), got: " + birthDate);
        }
        return birthDate;
    }

    static LocalDate requireAfter(LocalDate date, LocalDate earlierDate, String fieldName) {
        requireNotNull(date, fieldName);
        if (!date.isAfter(earlierDate)) {
            throw new IllegalArgumentException(fieldName + " must be later than " + earlierDate + ", got: " + date);
        }
        return date;
    }

    static LocalDate requireNotBefore(LocalDate date, LocalDate earliestDate, String fieldName) {
        requireNotNull(date, fieldName);
        if (date.isBefore(earliestDate)) {
            throw new IllegalArgumentException(fieldName + " must be on or after " + earliestDate + ", got: " + date);
        }
        return date;
    }
}
