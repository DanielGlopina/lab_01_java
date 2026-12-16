package ua.hotel.util;

import java.time.LocalDate;
import java.time.LocalDateTime;

import ua.common.BaseEntity;
import ua.hotel.model.Booking;
import ua.hotel.model.Guest;
import ua.hotel.model.HotelPayment;
import ua.hotel.model.Room;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Guest guest = Guest.of("  AB123456 ", "ivan", "petrenko", LocalDate.of(1990, 5, 12));
        Room room = new Room(101, " single ", 120.0);
        Booking booking = new Booking(room, guest, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 23), " confirmed ");
        HotelPayment payment = HotelPayment.of("PAY-8801", booking, 360.0, LocalDate.of(2026, 12, 20));

        System.out.println("Гість створений фабричним методом: " + guest);
        System.out.println("Кімната створена конструктором: " + room);
        System.out.println("Нормалізація коду: [" + "  kbp " + "] -> [" + HotelUtils.normalizeCode("  kbp ") + "]");
        System.out.println("Нормалізація email: [" + "Ivan@MAIL.com " + "] -> ["
                + HotelUtils.normalizeEmail("Ivan@MAIL.com ") + "]");
        System.out.println("Статус бронювання після нормалізації: " + booking.getStatus());

        showValidationError("Номер кімнати", new Runnable() {
            @Override
            public void run() {
                new Room(0, "SINGLE", 100.0);
            }
        });
        showValidationError("Тип кімнати", new Runnable() {
            @Override
            public void run() {
                new Room(102, "PENTHOUSE", 100.0);
            }
        });
        showValidationError("Вік гостя", new Runnable() {
            @Override
            public void run() {
                Guest.of("MINOR-1", "Olena", "Koval", LocalDate.now().minusYears(17));
            }
        });

        try {
            room.setPricePerNight(-10.0);
        } catch (IllegalArgumentException exception) {
            System.out.println("Спроба змінити ціну невалідним значенням: " + exception.getMessage());
        }

        Guest sameGuest = Guest.of("AB123456", "Ivan", "Petrenko", LocalDate.of(1990, 5, 12));
        Room sameRoom = new Room(101, "DOUBLE", 150.0);
        Booking sameBooking = new Booking(sameRoom, sameGuest, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 23), "CHECKED_IN");
        Booking differentBooking = new Booking(room, guest, LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 23), "CONFIRMED");

        System.out.println("Посилання однакові (==): " + (booking == sameBooking));
        System.out.println("Об'єкти рівні за equals: " + booking.equals(sameBooking));
        System.out.println("Хеш-коди однакові: " + (booking.hashCode() == sameBooking.hashCode()));
        System.out.println("Інше бронювання рівне за equals: " + booking.equals(differentBooking));

        System.out.println("Кількість ночей: " + HotelUtils.nights(booking));
        System.out.println("Повна вартість: " + HotelUtils.formatMoney(HotelUtils.totalPrice(booking)));

        System.out.println("Усі сутності:");
        System.out.println(guest);
        System.out.println(room);
        System.out.println(booking);
        System.out.println(payment);

        System.out.println("Захищене поле createdAt через клас-нащадок: "
                + new CreatedAtProbe().readCreatedAt());
        System.out.println("Package-private перелік типів кімнат: " + ValidationHelper.ROOM_TYPES);
        System.out.println("Перевірка package-private методу: " + ValidationHelper.requirePositive(1, "Example"));

        // new HotelUtils(); // Does not compile because HotelUtils has a private constructor.
    }

    private static void showValidationError(String label, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            System.out.println(label + ": " + exception.getMessage());
        }
    }

    private static final class CreatedAtProbe extends BaseEntity {
        private LocalDateTime readCreatedAt() {
            return createdAt;
        }
    }
}
