package ua.hotel.util;

import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.hotel.io.RoomLoader;
import ua.hotel.model.Room;

public final class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {
        List<Room> rooms = RoomLoader.load(Path.of("data", "rooms.csv"));
        System.out.println("Завантажено кімнат: " + rooms.size());
        for (Room room : rooms) {
            System.out.println("Кімната №" + room.getRoomNumber() + ", тип " + room.getRoomType()
                    + ", ціна за ніч: " + HotelUtils.formatMoney(room.getPricePerNight()));
        }

        System.out.println("Перевірка читання відсутнього файлу");
        RoomLoader.load(Path.of("data", "missing.csv"));

        if (!rooms.isEmpty()) {
            Room room = rooms.get(0);
            try {
                room.setPricePerNight(-1);
            } catch (IllegalArgumentException e) {
                log.warn("Price update rejected for room {}: {}", room.getRoomNumber(), e.getMessage());
                System.out.println("Ціна має бути додатною. Попередня ціна збережена: "
                        + HotelUtils.formatMoney(room.getPricePerNight()));
            }
        }
    }
}
