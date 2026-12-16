package ua.hotel.model;

import java.time.LocalDateTime;
import java.util.Objects;

import ua.hotel.util.HotelUtils;

public final class Room implements Comparable<Room> {

    private final int roomNumber;
    private final RoomType roomType;
    private final LocalDateTime createdAt;
    private double pricePerNight;

    public Room(int roomNumber, RoomType roomType, double pricePerNight) {
        this.roomNumber = HotelUtils.requireRoomNumber(roomNumber);
        this.roomType = HotelUtils.requireRoomType(roomType);
        this.createdAt = LocalDateTime.now();
        setPricePerNight(pricePerNight);
    }

    public String identity() {
        return Integer.toString(roomNumber);
    }

    @Override
    public int compareTo(Room other) {
        return Integer.compare(roomNumber, other.roomNumber);
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public final void setPricePerNight(double pricePerNight) {
        this.pricePerNight = HotelUtils.requirePositivePrice(pricePerNight, "Price per night");
    }

    @Override
    public String toString() {
        return "Room{roomNumber=" + roomNumber + ", roomType=" + roomType + ", pricePerNight="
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
