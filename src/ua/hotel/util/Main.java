package ua.hotel.util;

import java.time.LocalDate;

import ua.hotel.model.Booking;
import ua.hotel.model.BookingStatus;
import ua.hotel.model.Guest;
import ua.hotel.model.HotelPayment;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Guest guest = Guest.of("  AB123456 ", "ivan", "petrenko", LocalDate.of(1990, 5, 12));
        Room room = new Room(101, RoomType.SINGLE, 120.0);
        Booking booking = new Booking(room, guest, LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 23), BookingStatus.CONFIRMED);
        HotelPayment payment = HotelPayment.of("PAY-8801", booking, 360.0, LocalDate.of(2026, 12, 20));

        System.out.println("Гість створений фабричним методом: " + guest);
        System.out.println("Кімната створена конструктором: " + room);
        System.out.println("Ім'я з компонента record: " + guest.firstName());
        System.out.println("Сума з компонента record: " + payment.amount());
        System.out.println("Нормалізація коду: [" + "  kbp " + "] -> [" + HotelUtils.normalizeCode("  kbp ") + "]");
        System.out.println("Нормалізація email: [" + "Ivan@MAIL.com " + "] -> ["
                + HotelUtils.normalizeEmail("Ivan@MAIL.com ") + "]");
        System.out.println("Статус бронювання: " + booking.getStatus());

        System.out.println("Усі типи кімнат і коефіцієнти ціни:");
        for (RoomType roomType : RoomType.values()) {
            System.out.println(roomType + ": " + roomType.getPriceFactor());
        }
        try {
            RoomType.valueOf("PENTHOUSE");
        } catch (IllegalArgumentException exception) {
            System.out.println("Невідомий тип кімнати: " + exception.getMessage());
        }
        System.out.println("Опис типу кімнати: " + HotelUtils.roomTypeDescription(room.getRoomType()));
        System.out.println("Наступна дія для бронювання: "
                + HotelUtils.nextBookingAction(booking.getStatus()));

        showValidationError("Номер кімнати", new Runnable() {
            @Override
            public void run() {
                new Room(0, RoomType.SINGLE, 100.0);
            }
        });
        showValidationError("Номер кімнати поза діапазоном", new Runnable() {
            @Override
            public void run() {
                new Room(1000, RoomType.SINGLE, 100.0);
            }
        });
        try {
            room.setPricePerNight(-10.0);
        } catch (IllegalArgumentException exception) {
            System.out.println("Спроба змінити ціну невалідним значенням: " + exception.getMessage());
        }

        Booking differentBooking = new Booking(room, guest, LocalDate.of(2026, 12, 21),
                LocalDate.of(2026, 12, 23), BookingStatus.CONFIRMED);

        Guest identicalGuest = Guest.of("AB123456", "Ivan", "Petrenko", LocalDate.of(1990, 5, 12));
        System.out.println("Посилання на записи однакові (==): " + (guest == identicalGuest));
        System.out.println("Однакові записи рівні за equals: " + guest.equals(identicalGuest));
        System.out.println("Хеш-коди однакових записів рівні: " + (guest.hashCode() == identicalGuest.hashCode()));
        System.out.println("Інше бронювання рівне за equals: " + booking.equals(differentBooking));

        showValidationError("Невалідний record", new Runnable() {
            @Override
            public void run() {
                Guest.of("MINOR-1", "Olena", "Koval", LocalDate.now().minusYears(17));
            }
        });

        System.out.println("Кількість ночей: " + HotelUtils.nights(booking));
        System.out.println("Повна вартість: " + HotelUtils.formatMoney(HotelUtils.totalPrice(booking)));

        System.out.println("Усі сутності:");
        System.out.println(guest);
        System.out.println(room);
        System.out.println(booking);
        System.out.println(payment);

        System.out.println("Час створення кімнати: " + room.getCreatedAt());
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

}
