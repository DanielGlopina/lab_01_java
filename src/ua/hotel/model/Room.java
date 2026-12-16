package ua.hotel.model;

import java.util.Objects;

import ua.common.BaseEntity;
import ua.hotel.util.HotelUtils;

public final class Room extends BaseEntity {

    private final int roomNumber;
    private final String roomType;
    private double pricePerNight;

    public Room(int roomNumber, String roomType, double pricePerNight) {
        super();
        this.roomNumber = HotelUtils.requireRoomNumber(roomNumber);
        this.roomType = HotelUtils.requireRoomType(roomType);
        setPricePerNight(pricePerNight);
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public final void setPricePerNight(double pricePerNight) {
        this.pricePerNight = HotelUtils.requirePositivePrice(pricePerNight, "Price per night");
    }

    @Override
    public String toString() {
        return "Room{roomNumber=" + roomNumber + ", roomType='" + roomType + "', pricePerNight="
                + HotelUtils.formatMoney(pricePerNight) + ", createdAt=" + createdAt + "}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Room room = (Room) other;
        return roomNumber == room.roomNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber);
    }
}
