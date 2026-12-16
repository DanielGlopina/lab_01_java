package ua.hotel.repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ua.hotel.model.Guest;

public final class GuestRepository extends GenericRepository<Guest> {
    public GuestRepository() {
        super(Guest.class, Guest::passportNumber);
    }

    public List<Guest> byName() {
        return findAllSorted("surname, first name", Comparator.comparing(Guest::lastName)
                .thenComparing(Guest::firstName));
    }

    public List<Guest> youngestFirst() {
        return findAllSorted("birth date DESC", Comparator.comparing(Guest::birthDate).reversed());
    }

    public List<Guest> findByLastName(String name) {
        return results("surname = " + name, stream()
                .filter(guest -> guest.lastName().equalsIgnoreCase(name)).toList());
    }

    public List<Guest> bornBetween(LocalDate start, LocalDate end) {
        return results("born in [" + start + ", " + end + "]", stream()
                .filter(guest -> !guest.birthDate().isBefore(start) && !guest.birthDate().isAfter(end))
                .toList());
    }

    public List<Guest> findByFullName(String first, String last) {
        return results("name = " + first + " " + last, stream()
                .filter(guest -> guest.firstName().equalsIgnoreCase(first)
                        && guest.lastName().equalsIgnoreCase(last)).toList());
    }

    public List<String> uniqueLastNames() {
        return results("unique surnames ASC", stream().map(Guest::lastName).distinct().sorted().toList());
    }

    public Map<Integer, Long> countByBirthYear() {
        return stream().collect(Collectors.groupingBy(guest -> guest.birthDate().getYear(), Collectors.counting()));
    }
}
