package ua.hotel.util;

import java.nio.file.Path;
import java.time.LocalDate;

import ua.hotel.io.RoomLoader;
import ua.hotel.model.Booking;
import ua.hotel.model.BookingStatus;
import ua.hotel.model.Guest;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;
import ua.hotel.repository.DuplicateIdentityException;
import ua.hotel.repository.GenericRepository;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        var rooms = new GenericRepository<>(Room.class, r -> Integer.toString(r.getRoomNumber()));
        var guests = new GenericRepository<>(Guest.class, g -> g.passportNumber());
        var bookings = new GenericRepository<>(Booking.class,
                b -> b.getRoom().getRoomNumber() + "/" + b.getCheckInDate());

        for (Room room : RoomLoader.load(Path.of("data", "rooms.csv"))) {
            try {
                rooms.add(room);
            } catch (DuplicateIdentityException e) {
                System.out.println("add викликав DuplicateIdentityException для кімнати №" + room.getRoomNumber());
                System.out.println("addIfAbsent для тієї ж кімнати повернув " + rooms.addIfAbsent(room));
            }
        }
        System.out.println("Унікальних кімнат у CSV: " + rooms.size());
        var found = rooms.findByIdentity("101");
        System.out.println("Пошук 101" + (found.isPresent() ? " — знайдено" : " — не знайдено"));
        showSearch(rooms, "999");
        Room room = found.orElseGet(() -> new Room(101, RoomType.SINGLE, 850));
        Guest guest = Guest.of("AB123456", "Olena", "Koval", LocalDate.of(1995, 5, 10));
        guests.add(guest);
        LocalDate arrival = LocalDate.of(2027, 1, 10);
        bookings.add(new Booking(room, guest, arrival, arrival.plusDays(2), BookingStatus.CONFIRMED));

        showSearch(guests, "AB123456", "AB000000");
        showSearch(bookings, "101/" + arrival, "999/" + arrival);

        System.out.println("Видалення кімнати №101: " + rooms.removeByIdentity("101"));
        System.out.println("Повторне видалення: " + rooms.removeByIdentity("101"));
        try {
            rooms.add(null);
        } catch (IllegalArgumentException e) {
            System.out.println("Порожній запис кімнати відхилено.");
        }
    }

    private static void showSearch(GenericRepository<?> repository, String... keys) {
        for (String key : keys) {
            System.out.println("Пошук " + key + (repository.findByIdentity(key).isPresent()
                    ? " — знайдено" : " — не знайдено"));
        }
    }
}
