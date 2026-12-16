package ua.hotel.repository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import ua.hotel.model.Guest;

public final class SearchBenchmark {
    private static volatile Optional<Guest> result;

    private SearchBenchmark() {
    }

    public static void main(String[] args) {
        IdentityExtractor<Guest> extractor = g -> g.passportNumber();
        var repository = new GenericRepository<>(Guest.class, extractor);
        LocalDate birth = LocalDate.of(1990, 1, 1);
        for (int i = 1; i <= 100_000; i++) {
            repository.add(Guest.of("ID" + i, "Anna", "Koval", birth));
        }
        List<Guest> list = repository.findAll();
        System.out.println("Key       Map (ns)   List (ns)");
        for (String key : List.of("ID1", "ID100000", "ID100001")) {
            Supplier<Optional<Guest>> mapSearch = () -> repository.findByIdentity(key);
            Supplier<Optional<Guest>> listSearch = () -> linearSearch(list, key, extractor);
            if (!mapSearch.get().equals(listSearch.get())) {
                throw new IllegalStateException("Search results differ for " + key);
            }
            System.out.printf("%-9s %8d %11d%n", key, median(mapSearch, 100_000),
                    median(listSearch, key.equals("ID1") ? 100_000 : 100));
        }
    }

    private static long median(Supplier<Optional<Guest>> search, int repetitions) {
        long[] samples = new long[9];
        for (int round = -5; round < samples.length; round++) {
            long start = System.nanoTime();
            for (int i = 0; i < repetitions; i++) {
                result = search.get();
            }
            if (round >= 0) {
                samples[round] = (System.nanoTime() - start) / repetitions;
            }
        }
        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    private static <E> Optional<E> linearSearch(
            List<E> items, String identity, IdentityExtractor<E> extractor) {
        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
