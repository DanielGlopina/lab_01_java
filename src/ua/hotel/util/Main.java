package ua.hotel.util;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ua.hotel.model.Guest;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;
import ua.hotel.repository.GuestRepository;
import ua.hotel.repository.RoomRepository;
import ua.hotel.repository.SortOrder;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        RoomRepository rooms = new RoomRepository();
        Room first = new Room(202, RoomType.DOUBLE, 950.50);
        Room second = new Room(101, RoomType.SINGLE, 950.50);
        rooms.addAll(List.of(first, second, new Room(103, RoomType.SINGLE, 950.25)));

        GuestRepository guests = new GuestRepository();
        guests.addAll(List.of(
                Guest.of("BC123456", "Olena", "Koval", LocalDate.of(1995, 5, 10)),
                Guest.of("AB123456", "Ivan", "Koval", LocalDate.of(1990, 1, 1)),
                Guest.of("CD123456", "Anna", "Bondar", LocalDate.of(1995, 3, 2))));

        showRooms("За номером", rooms.findAllSorted(Comparator.naturalOrder()));
        showRooms("За ціною", rooms.byPrice());
        showRooms("За типом, від дорожчих до дешевших", rooms.byTypeAndPrice());
        showRooms("Ключі за зростанням", rooms.findAllSortedByIdentity(SortOrder.ASC));
        showRooms("Ключі за спаданням", rooms.findAllSortedByIdentity(SortOrder.DESC));
        showGuests("За паспортом", guests.findAllSorted(Comparator.naturalOrder()));
        showGuests("За прізвищем та ім’ям", guests.byName());
        showGuests("Від наймолодших", guests.youngestFirst());

        TreeSet<Room> prices = new TreeSet<>(Comparator.comparingDouble(Room::getPricePerNight));
        prices.add(first);
        prices.add(second);
        System.out.println("Кімнат у TreeSet після додавання двох за однаковою ціною: " + prices.size());

        showRooms("Одномісні", rooms.findByTypeName("single"));
        showRooms("Від 950 до 951", rooms.findByPrice(950, 951));
        showRooms("Найдешевша одномісна до 1000", rooms.cheapestOfType(RoomType.SINGLE, 1000, 1));
        System.out.println("Люкс: " + rooms.firstOfType(RoomType.SUITE).map(Room::identity).orElse("не знайдено"));
        showGuests("Прізвище Koval", guests.findByLastName("Koval"));
        showGuests("Народжені у 1995 році", guests.bornBetween(LocalDate.of(1995, 1, 1), LocalDate.of(1995, 12, 31)));
        showGuests("Пошук за ім’ям та прізвищем", guests.findByFullName("Ivan", "Koval"));
        System.out.println("Унікальні прізвища: " + guests.uniqueLastNames());
        rooms.groupByType().forEach((type, group) -> showRooms(type.name(), group));
        System.out.println("Гостей за роками народження: " + guests.countByBirthYear());
        System.out.println("Вартість усіх кімнат за ніч: " + HotelUtils.formatMoney(rooms.totalNightlyPrice()));

        Stream<Room> stream = rooms.stream();
        System.out.println("Кількість кімнат: " + stream.count());
        try {
            stream.findFirst();
        } catch (IllegalStateException e) {
            log.error("Cannot reuse a consumed stream: {}", e.getMessage());
            System.out.println("Потік уже використано.");
        }
    }

    private static void showRooms(String label, List<Room> rooms) {
        System.out.println(label + ": " + rooms.stream()
                .map(room -> room.identity() + " (" + HotelUtils.formatMoney(room.getPricePerNight()) + ")").toList());
    }

    private static void showGuests(String label, List<Guest> guests) {
        System.out.println(label + ": " + guests.stream().map(g -> g.firstName() + " " + g.lastName()).toList());
    }
}
