package ua.hotel.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ua.hotel.model.Guest;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;

class HotelRepositoryTest {
    private final RoomRepository rooms = new RoomRepository();
    private final GuestRepository guests = new GuestRepository();
    private final Room a = new Room(101, RoomType.SINGLE, 900.25);
    private final Room b = new Room(102, RoomType.SINGLE, 900.50);
    private final Room c = new Room(103, RoomType.DOUBLE, 900.25);
    private final LocalDate date = LocalDate.of(1995, 5, 10);
    private final Guest anna = Guest.of("AA123456", "Anna", "Koval", date);
    private final Guest ivan = Guest.of("BB123456", "Ivan", "Koval", date.minusYears(1));
    private final Guest other = Guest.of("CC123456", "Anna", "Bondar", date.minusDays(1));

    @BeforeEach
    void populate() {
        rooms.addAll(List.of(b, c, a));
        guests.addAll(List.of(other, ivan, anna));
    }

    @Test
    void naturalRoomOrder() {
        List<Room> list = new ArrayList<>(rooms.findAll());
        Collections.sort(list);
        assertEquals(List.of(a, b, c), list);
        assertEquals(0, a.compareTo(new Room(101, RoomType.DOUBLE, 500)));
    }

    @Test
    void naturalGuestOrderRespectsRecordEquality() {
        List<Guest> list = new ArrayList<>(guests.findAll());
        Collections.sort(list);
        assertEquals(List.of(anna, ivan, other), list);
        assertNotEquals(0, anna.compareTo(Guest.of("AA123456", "Anna", "Koval", date.plusDays(1))));
    }

    @Test
    void typeThenDescendingPrice() {
        assertEquals(List.of(b, a, c), rooms.byTypeAndPrice());
    }

    @Test
    void fractionalPricesKeepTheirOrder() {
        assertEquals(List.of(c, a, b), rooms.byPrice());
    }

    @Test
    void identityDirectionsAreOpposite() {
        assertEquals(List.of(a, b, c), rooms.findAllSortedByIdentity(SortOrder.ASC));
        assertEquals(List.of(c, b, a), rooms.findAllSortedByIdentity(SortOrder.DESC));
        assertEquals(List.of(b, c, a), rooms.findAll());
    }

    @Test
    void treeSetKeepsFirstRoomAtSamePrice() {
        TreeSet<Room> set = new TreeSet<>(Comparator.comparingDouble(Room::getPricePerNight));
        assertNotEquals(a, c);
        set.add(a);
        assertFalse(set.add(c));
        assertEquals(1, set.size());
        assertSame(a, set.first());
    }

    @Test
    void typeNameIgnoresCase() {
        assertEquals(List.of(b, a), rooms.findByTypeName("single"));
    }

    @Test
    void priceRangeIncludesEndpointsOnlyWithinBounds() {
        rooms.add(new Room(104, RoomType.SUITE, 1000));
        assertEquals(List.of(b), rooms.findByPrice(900.50, 900.50));
        assertEquals(List.of(b, c, a), rooms.findByPrice(900.25, 900.50));
    }

    @Test
    void typeAndBudgetApplyBeforeLimit() {
        assertEquals(List.of(a), rooms.cheapestOfType(RoomType.SINGLE, 900.25, 5));
        assertEquals(List.of(a), rooms.cheapestOfType(RoomType.SINGLE, 950, 1));
    }

    @Test
    void firstRoomMayBeAbsent() {
        assertEquals(Optional.of(b), rooms.firstOfType(RoomType.SINGLE));
        assertEquals(Optional.empty(), rooms.firstOfType(RoomType.SUITE));
    }

    @Test
    void guestSorts() {
        assertEquals(List.of(other, anna, ivan), guests.byName());
        assertEquals(List.of(anna, other, ivan), guests.youngestFirst());
    }

    @Test
    void surnameMatchesAndDistinctNames() {
        assertEquals(List.of(ivan, anna), guests.findByLastName("koval"));
        assertEquals(List.of("Bondar", "Koval"), guests.uniqueLastNames());
    }

    @Test
    void birthDateBoundsAreInclusive() {
        assertEquals(List.of(anna), guests.bornBetween(date, date));
    }

    @Test
    void fullNameRequiresBothParts() {
        assertEquals(List.of(anna), guests.findByFullName("Anna", "Koval"));
    }

    @Test
    void groupsAndTotals() {
        var groups = rooms.groupByType();
        assertEquals(2, groups.size());
        assertEquals(List.of(b, a), groups.get(RoomType.SINGLE));
        assertEquals(Map.of(1994, 1L, 1995, 2L), guests.countByBirthYear());
        assertEquals(2701.0, rooms.totalNightlyPrice(), 0.001);
    }

    @Test
    void emptyTotalIsZero() {
        assertEquals(0.0, new RoomRepository().totalNightlyPrice());
    }

    @Test
    void streamIsSingleUse() {
        Stream<Room> stream = rooms.stream();
        assertEquals(3, stream.count());
        assertThrows(IllegalStateException.class, stream::findFirst);
    }
}
