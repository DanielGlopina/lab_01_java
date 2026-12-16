package ua.hotel.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.hotel.model.Room;
import ua.hotel.model.RoomType;

public final class RoomLoader {
    private static final Logger log = LoggerFactory.getLogger(RoomLoader.class);

    private RoomLoader() {
    }

    public static List<Room> load(Path path) {
        List<Room> rooms = new ArrayList<>();
        int skipped = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            if (!"roomNumber,type,pricePerNight".equals(reader.readLine())) {
                log.error("Invalid or missing header in {}", path);
                return rooms;
            }
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    rooms.add(parseLine(line, lineNumber));
                } catch (InvalidDataException e) {
                    skipped++;
                    log.warn("{}: {}", path, e.getMessage());
                }
            }
        } catch (NoSuchFileException e) {
            log.error("File not found: {}", path);
        } catch (IOException | SecurityException e) {
            log.error("Cannot read {}", path, e);
        } finally {
            log.info("Loaded {} rooms from {}, skipped {} rows", rooms.size(), path, skipped);
        }
        return rooms;
    }

    static Room parseLine(String line, int lineNumber) throws InvalidDataException {
        String[] fields = line.split(",", -1);
        String prefix = "Line " + lineNumber + ": ";
        if (fields.length != 3) {
            throw new InvalidDataException(prefix + "expected 3 columns, got " + fields.length);
        }
        try {
            int number = Integer.parseInt(fields[0].trim());
            RoomType type = RoomType.valueOf(fields[1].trim());
            String priceText = fields[2].trim();
            if (!priceText.matches("[+-]?[0-9]+(?:[.][0-9]+)?")) {
                throw new NumberFormatException("Expected a decimal price, got: " + priceText);
            }
            double price = Double.parseDouble(priceText);
            return new Room(number, type, price);
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException(prefix + e.getMessage(), e);
        }
    }
}
