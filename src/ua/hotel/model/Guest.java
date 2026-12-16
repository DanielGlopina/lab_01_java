package ua.hotel.model;

import java.time.LocalDate;
import java.util.Comparator;

import ua.hotel.util.HotelUtils;

public record Guest(String passportNumber, String firstName, String lastName, LocalDate birthDate)
        implements Comparable<Guest> {
    private static final Comparator<Guest> ORDER = Comparator.comparing(Guest::passportNumber)
            .thenComparing(Guest::lastName).thenComparing(Guest::firstName).thenComparing(Guest::birthDate);

    @Override
    public int compareTo(Guest other) {
        return ORDER.compare(this, other);
    }

    public Guest {
        passportNumber = HotelUtils.requirePassportNumber(passportNumber);
        firstName = HotelUtils.requireName(firstName, "First name");
        lastName = HotelUtils.requireName(lastName, "Last name");
        birthDate = HotelUtils.requireAdultBirthDate(birthDate);
    }

    public static Guest of(String passportNumber, String firstName, String lastName, LocalDate birthDate) {
        return new Guest(passportNumber, firstName, lastName, birthDate);
    }
}
