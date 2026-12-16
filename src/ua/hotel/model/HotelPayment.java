package ua.hotel.model;

import java.time.LocalDate;
import java.util.Objects;

import ua.common.BaseEntity;
import ua.hotel.util.HotelUtils;

public final class HotelPayment extends BaseEntity {

    private final String paymentId;
    private final Booking booking;
    private final double amount;
    private final LocalDate paymentDate;

    private HotelPayment(String paymentId, Booking booking, double amount, LocalDate paymentDate) {
        super();
        this.paymentId = HotelUtils.requirePaymentId(paymentId);
        this.booking = HotelUtils.requireBooking(booking);
        this.amount = HotelUtils.requirePositivePrice(amount, "Payment amount");
        this.paymentDate = HotelUtils.requirePaymentDate(paymentDate, booking.getCheckInDate());
    }

    public static HotelPayment of(String paymentId, Booking booking, double amount, LocalDate paymentDate) {
        return new HotelPayment(paymentId, booking, amount, paymentDate);
    }

    public String getPaymentId() {
        return paymentId;
    }

    public Booking getBooking() {
        return booking;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    @Override
    public String toString() {
        return "HotelPayment{paymentId='" + paymentId + "', booking=" + booking + ", amount="
                + HotelUtils.formatMoney(amount) + ", paymentDate=" + paymentDate + ", createdAt=" + createdAt + "}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        HotelPayment payment = (HotelPayment) other;
        return paymentId.equals(payment.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }
}
