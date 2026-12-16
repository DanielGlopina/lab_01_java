package ua.hotel.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import ua.hotel.model.Booking;
import ua.hotel.model.Guest;
import ua.hotel.model.Room;

public final class HotelUtils {

    private HotelUtils() {
    }

    public static String normalizeCode(String value) {
        return FormatHelper.normalize(ValidationHelper.requireNotBlank(value, "Code"));
    }

    public static String normalizeEmail(String value) {
        return FormatHelper.normalizeEmail(ValidationHelper.requireNotBlank(value, "Email"));
    }

    public static String capitalize(String value) {
        return FormatHelper.capitalize(ValidationHelper.requireNotBlank(value, "Text"));
    }

    public static String formatMoney(double amount) {
        ValidationHelper.requirePositive(amount, "Amount");
        return FormatHelper.formatMoney(amount);
    }

    public static String requirePassportNumber(String value) {
        return ValidationHelper.requireNotBlank(value, "Passport number").trim();
    }

    public static String requireName(String value, String fieldName) {
        return FormatHelper.capitalize(ValidationHelper.requireNotBlank(value, fieldName));
    }

    public static LocalDate requireAdultBirthDate(LocalDate value) {
        return ValidationHelper.requireAdultBirthDate(value, "Birth date");
    }

    public static int requireRoomNumber(int value) {
        return ValidationHelper.requirePositive(value, "Room number");
    }

    public static String requireRoomType(String value) {
        return ValidationHelper.requireOneOf(value, "Room type", ValidationHelper.ROOM_TYPES);
    }

    public static double requirePositivePrice(double value, String fieldName) {
        return ValidationHelper.requirePositive(value, fieldName);
    }

    public static LocalDate requireNotNullDate(LocalDate value, String fieldName) {
        return ValidationHelper.requireNotNull(value, fieldName);
    }

    public static Room requireRoom(Room room) {
        return ValidationHelper.requireNotNull(room, "Room");
    }

    public static Guest requireGuest(Guest guest) {
        return ValidationHelper.requireNotNull(guest, "Guest");
    }

    public static LocalDate requireCheckoutDate(LocalDate checkInDate, LocalDate checkOutDate) {
        return ValidationHelper.requireAfter(checkOutDate, checkInDate, "Check-out date");
    }

    public static String requireBookingStatus(String value) {
        return ValidationHelper.requireOneOf(value, "Booking status", ValidationHelper.BOOKING_STATUSES);
    }

    public static Booking requireBooking(Booking booking) {
        return ValidationHelper.requireNotNull(booking, "Booking");
    }

    public static String requirePaymentId(String value) {
        return ValidationHelper.requireNotBlank(value, "Payment ID").trim();
    }

    public static LocalDate requirePaymentDate(LocalDate value, LocalDate checkInDate) {
        return ValidationHelper.requireNotBefore(value, checkInDate, "Payment date");
    }

    public static long nights(Booking booking) {
        Booking checkedBooking = requireBooking(booking);
        return ChronoUnit.DAYS.between(checkedBooking.getCheckInDate(), checkedBooking.getCheckOutDate());
    }

    public static double totalPrice(Booking booking) {
        Booking checkedBooking = requireBooking(booking);
        return nights(checkedBooking) * checkedBooking.getRoom().getPricePerNight();
    }
}
