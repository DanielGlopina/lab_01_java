package ua.hotel.model;

import java.time.LocalDate;
import ua.hotel.util.HotelUtils;

public record Guest(String passportNumber, String firstName, String lastName, LocalDate birthDate) {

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
