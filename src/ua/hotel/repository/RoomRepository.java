package ua.hotel.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import ua.hotel.model.Room;
import ua.hotel.model.RoomType;

public final class RoomRepository extends GenericRepository<Room> {
    private static final Comparator<Room> BY_PRICE = Comparator.comparingDouble(Room::getPricePerNight);

    public RoomRepository() {
        super(Room.class, Room::identity);
    }

    public List<Room> byPrice() {
        return findAllSorted("nightly price ASC", BY_PRICE);
    }

    public List<Room> byTypeAndPrice() {
        return findAllSorted("type ASC, price DESC, number ASC", Comparator.comparing(Room::getRoomType)
                .thenComparing(BY_PRICE.reversed()).thenComparingInt(Room::getRoomNumber));
    }

    public List<Room> findByTypeName(String name) {
        return results("type = " + name, stream()
                .filter(room -> room.getRoomType().name().equalsIgnoreCase(name)).toList());
    }

    public List<Room> findByPrice(double min, double max) {
        return results("price in [" + min + ", " + max + "]", stream()
                .filter(room -> room.getPricePerNight() >= min && room.getPricePerNight() <= max)
                .toList());
    }

    public List<Room> cheapestOfType(RoomType type, double budget, int limit) {
        return results(type + " up to " + budget + ", price ASC, limit " + limit, stream()
                .filter(room -> room.getRoomType() == type && room.getPricePerNight() <= budget)
                .sorted(BY_PRICE).limit(limit).toList());
    }

    public Optional<Room> firstOfType(RoomType type) {
        Optional<Room> match = stream().filter(room -> room.getRoomType() == type).findFirst();
        logSearch("first " + type, match.isPresent() ? 1 : 0);
        return match;
    }

    public Map<RoomType, List<Room>> groupByType() {
        return stream().collect(Collectors.groupingBy(Room::getRoomType));
    }

    public double totalNightlyPrice() {
        return stream().mapToDouble(Room::getPricePerNight).sum();
    }
}
