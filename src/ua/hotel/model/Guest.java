package ua.hotel.model;

import java.time.LocalDate;
import java.util.Objects;

import ua.common.BaseEntity;
import ua.hotel.util.HotelUtils;

public final class Guest extends BaseEntity {

    private final String passportNumber;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDate;

    private Guest(String passportNumber, String firstName, String lastName, LocalDate birthDate) {
        super();
        this.passportNumber = HotelUtils.requirePassportNumber(passportNumber);
        this.firstName = HotelUtils.requireName(firstName, "First name");
        this.lastName = HotelUtils.requireName(lastName, "Last name");
        this.birthDate = HotelUtils.requireAdultBirthDate(birthDate);
    }

    public static Guest of(String passportNumber, String firstName, String lastName, LocalDate birthDate) {
        return new Guest(passportNumber, firstName, lastName, birthDate);
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    @Override
    public String toString() {
        return "Guest{passportNumber='" + passportNumber + "', firstName='" + firstName + "', lastName='"
                + lastName + "', birthDate=" + birthDate + ", createdAt=" + createdAt + "}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Guest guest = (Guest) other;
        return passportNumber.equals(guest.passportNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passportNumber);
    }
}
