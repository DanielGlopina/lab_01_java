package ua.hotel.repository;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import ua.hotel.model.Guest;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;

import static org.junit.jupiter.api.Assertions.*;

class GenericRepositoryTest {
    private final GenericRepository<Room> rooms =
            new GenericRepository<>(Room.class, r -> Integer.toString(r.getRoomNumber()));
    private final Room room = new Room(101, RoomType.SINGLE, 850);

    @Test
    void findsRoomAfterPriceChange() {
        rooms.add(room);
        room.setPricePerNight(900);
        assertSame(room, rooms.findByIdentity("101").orElseThrow());
    }

    @Test
    void missingRoomReturnsEmpty() {
        assertTrue(rooms.findByIdentity("999").isEmpty());
    }

    @Test
    void duplicateReportsTypeAndKey() {
        rooms.add(room);
        var error = assertThrows(DuplicateIdentityException.class,
                () -> rooms.add(new Room(101, RoomType.DOUBLE, 1200)));
        assertTrue(error.getMessage().contains("Room"));
        assertTrue(error.getMessage().contains("101"));
        assertSame(room, rooms.findByIdentity("101").orElseThrow());
    }

    @Test
    void addIfAbsentPreservesSize() {
        assertTrue(rooms.addIfAbsent(room));
        assertFalse(rooms.addIfAbsent(room));
        assertEquals(1, rooms.size());
    }

    @Test
    void removesOnlyOnce() {
        rooms.add(room);
        assertTrue(rooms.removeByIdentity("101"));
        assertFalse(rooms.removeByIdentity("101"));
        assertEquals(0, rooms.size());
    }

    @Test
    void snapshotIsUnmodifiableAndIndependent() {
        rooms.add(room);
        List<Room> snapshot = rooms.findAll();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertEquals(1, rooms.size());
        rooms.removeByIdentity("101");
        assertEquals(List.of(room), snapshot);
    }

    @Test
    void differentTypesCanShareTheSameKey() {
        var guests = new GenericRepository<>(Guest.class, g -> g.passportNumber());
        Guest guest = Guest.of("101", "Anna", "Koval", LocalDate.of(1990, 1, 1));
        guests.add(guest);
        rooms.add(room);
        assertSame(guest, guests.findByIdentity("101").orElseThrow());
        assertSame(room, rooms.findByIdentity("101").orElseThrow());
    }

    @Test
    void rejectsNullItem() {
        assertThrows(IllegalArgumentException.class, () -> rooms.add(null));
    }

    @Test
    void rejectsMissingIdentity() {
        for (String key : new String[] {null, "", "  "}) {
            var invalid = new GenericRepository<>(Room.class, r -> key);
            assertThrows(IllegalArgumentException.class, () -> invalid.add(room));
            assertEquals(0, invalid.size());
        }
    }

    @Test
    void batchPreservesInsertionOrder() {
        Room second = new Room(100, RoomType.DOUBLE, 1100);
        rooms.addAll(List.of(room, second));
        assertEquals(List.of(room, second), rooms.findAll());
    }
}
