package ua.hotel.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import ua.hotel.model.Booking;
import ua.hotel.model.BookingStatus;
import ua.hotel.model.Guest;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;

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
        return ValidationHelper.requireInRange(value, 1, 999, "Room number");
    }

    public static RoomType requireRoomType(RoomType value) {
        return ValidationHelper.requireNotNull(value, "Room type");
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

    public static BookingStatus requireBookingStatus(BookingStatus value) {
        return ValidationHelper.requireNotNull(value, "Booking status");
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

    public static String roomTypeDescription(RoomType roomType) {
        return switch (requireRoomType(roomType)) {
            case SINGLE -> "Single room";
            case DOUBLE -> "Double room";
            case SUITE -> "Suite";
            case DELUXE -> "Deluxe room";
        };
    }

    public static String nextBookingAction(BookingStatus status) {
        return switch (requireBookingStatus(status)) {
            case CONFIRMED -> "Check in the guest";
            case CHECKED_IN -> "Check out the guest";
            case CHECKED_OUT -> "Close the booking";
            case CANCELLED -> "No action available";
        };
    }
}
