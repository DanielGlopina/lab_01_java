package ua.hotel.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.hotel.model.Booking;
import ua.hotel.model.BookingStatus;
import ua.hotel.model.Guest;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;
import ua.hotel.util.HotelUtils;

import static org.junit.jupiter.api.Assertions.*;

class RoomLoaderTest {
    @Test
    void createsRoomFromValidLine() throws InvalidDataException {
        Room room = RoomLoader.parseLine("101,SINGLE,850.5", 2);
        assertEquals(101, room.getRoomNumber());
        assertEquals(RoomType.SINGLE, room.getRoomType());
        assertEquals(850.5, room.getPricePerNight());
    }

    @Test
    void reportsMissingColumnWithLineNumber() {
        InvalidDataException error = assertThrows(InvalidDataException.class,
                () -> RoomLoader.parseLine("102,DOUBLE", 7));
        assertTrue(error.getMessage().startsWith("Line 7:"));
    }

    @Test
    void preservesNumberFormatCause() {
        InvalidDataException error = assertThrows(InvalidDataException.class,
                () -> RoomLoader.parseLine("103,DOUBLE,free", 8));
        assertTrue(error.getMessage().startsWith("Line 8:"));
        assertInstanceOf(NumberFormatException.class, error.getCause());
    }

    @Test
    void rejectsHexadecimalPrice() {
        assertThrows(InvalidDataException.class, () -> RoomLoader.parseLine("101,SINGLE,0x1.0p3", 2));
    }

    @Test
    void rejectsUnknownRoomType() {
        InvalidDataException error = assertThrows(InvalidDataException.class,
                () -> RoomLoader.parseLine("104,UNKNOWN,300", 3));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @Test
    void wrapsInvalidPriceFromConstructor() {
        InvalidDataException error = assertThrows(InvalidDataException.class,
                () -> RoomLoader.parseLine("105,SUITE,-1", 4));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @Test
    void continuesAfterBadLine(@TempDir Path directory) throws IOException {
        Path csv = directory.resolve("rooms.csv");
        Files.write(csv, List.of("roomNumber,type,pricePerNight", "101,SINGLE,850",
                "102,DOUBLE,", "103,DELUXE,2400"));
        assertEquals(List.of(101, 103), RoomLoader.load(csv).stream().map(Room::getRoomNumber).toList());
    }

    @Test
    void missingFileReturnsEmptyList(@TempDir Path directory) {
        assertTrue(RoomLoader.load(directory.resolve("absent.csv")).isEmpty());
    }

    @Test
    void failedUpdateKeepsPreviousPrice() {
        Room room = new Room(101, RoomType.SINGLE, 850);
        assertThrows(IllegalArgumentException.class, () -> room.setPricePerNight(-1));
        assertEquals(850, room.getPricePerNight());
    }

    @Test
    void calculatesNightsAndTotalAcrossMonthBoundary() {
        Guest guest = Guest.of("AB123456", "Ivan", "Petrenko", LocalDate.of(1990, 5, 12));
        Booking booking = new Booking(new Room(101, RoomType.DOUBLE, 850.5), guest,
                LocalDate.of(2026, 12, 30), LocalDate.of(2027, 1, 2), BookingStatus.CONFIRMED);
        assertEquals(3, HotelUtils.nights(booking));
        assertEquals(2551.5, HotelUtils.totalPrice(booking));
    }
}
