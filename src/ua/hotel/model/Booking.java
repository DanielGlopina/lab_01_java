package ua.hotel.model;

import java.time.LocalDate;
import java.util.Objects;
import ua.common.BaseEntity;
import ua.hotel.util.HotelUtils;

public final class Booking extends BaseEntity {

    private final Room room;
    private final Guest guest;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private String status;

    public Booking(Room room, Guest guest, LocalDate checkInDate, LocalDate checkOutDate, String status) {
        super();
        this.room = HotelUtils.requireRoom(room);
        this.guest = HotelUtils.requireGuest(guest);
        this.checkInDate = HotelUtils.requireNotNullDate(checkInDate, "Check-in date");
        this.checkOutDate = HotelUtils.requireCheckoutDate(this.checkInDate, checkOutDate);
        setStatus(status);
    }

    public Room getRoom() {
        return room;
    }

    public Guest getGuest() {
        return guest;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        this.status = HotelUtils.requireBookingStatus(status);
    }

    @Override
    public String toString() {
        return "Booking{room=" + room + ", guest=" + guest + ", checkInDate=" + checkInDate
                + ", checkOutDate=" + checkOutDate + ", status='" + status + "', createdAt=" + createdAt + "}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Booking booking = (Booking) other;
        return room.equals(booking.room)
                && guest.equals(booking.guest)
                && checkInDate.equals(booking.checkInDate)
                && checkOutDate.equals(booking.checkOutDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(room, guest, checkInDate, checkOutDate);
    }
}
