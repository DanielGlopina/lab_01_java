package ua.hotel.model;

import java.time.LocalDate;
import ua.hotel.util.HotelUtils;

public record HotelPayment(String paymentId, Booking booking, double amount, LocalDate paymentDate) {

    public HotelPayment {
        paymentId = HotelUtils.requirePaymentId(paymentId);
        booking = HotelUtils.requireBooking(booking);
        amount = HotelUtils.requirePositivePrice(amount, "Payment amount");
        paymentDate = HotelUtils.requirePaymentDate(paymentDate, booking.getCheckInDate());
    }

    public static HotelPayment of(String paymentId, Booking booking, double amount, LocalDate paymentDate) {
        return new HotelPayment(paymentId, booking, amount, paymentDate);
    }
}
