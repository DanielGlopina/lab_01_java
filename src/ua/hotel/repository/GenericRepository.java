package ua.hotel.repository;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GenericRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);
    private final Map<String, T> items = new LinkedHashMap<>();
    private final IdentityExtractor<T> extractor;
    private final String typeName;

    public GenericRepository(Class<T> type, IdentityExtractor<T> extractor) {
        this.typeName = type.getSimpleName();
        this.extractor = extractor;
    }

    public void add(T item) {
        String identity = identityOf(item);
        if (!insert(identity, item)) {
            throw new DuplicateIdentityException(typeName, identity);
        }
    }

    public boolean addIfAbsent(T item) {
        return insert(identityOf(item), item);
    }

    private String identityOf(T item) {
        String identity = item == null ? null : extractor.identityOf(item);
        if (identity == null || identity.isBlank()) {
            log.error("Cannot add {} without an item and a non-blank identity", typeName);
            throw new IllegalArgumentException("Expected a non-null item with a non-blank identity");
        }
        return identity;
    }

    private boolean insert(String identity, T item) {
        if (items.putIfAbsent(identity, item) != null) {
            log.warn("Rejected duplicate {} {}", typeName, identity);
            return false;
        }
        log.info("Added {} {}", typeName, identity);
        return true;
    }

    public void addAll(Collection<? extends T> batch) {
        for (T item : batch) {
            add(item);
        }
    }

    public boolean removeByIdentity(String identity) {
        if (items.remove(identity) == null) {
            log.warn("Cannot remove missing {} {}", typeName, identity);
            return false;
        }
        log.info("Removed {} {}", typeName, identity);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        T item = items.get(identity);
        if (item == null) {
            log.warn("Missing {} {}: 0 matches", typeName, identity);
        } else {
            log.info("Found {} {}: 1 match", typeName, identity);
        }
        return Optional.ofNullable(item);
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public Stream<T> stream() {
        return items.values().stream();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        return findAllSorted(comparator == Comparator.naturalOrder() ? "natural order" : comparator.toString(), comparator);
    }

    protected List<T> findAllSorted(String criterion, Comparator<T> comparator) {
        List<T> sorted = stream().sorted(comparator).toList();
        log.info("Sorted {} by {}: {} items", typeName, criterion, sorted.size());
        return sorted;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Comparator<String> keys = switch (order) {
            case ASC -> Comparator.naturalOrder();
            case DESC -> Comparator.reverseOrder();
        };
        List<T> sorted = items.entrySet().stream().sorted(Map.Entry.comparingByKey(keys))
                .map(Map.Entry::getValue).toList();
        log.info("Sorted {} by identity {}: {} items", typeName, order, sorted.size());
        return sorted;
    }

    protected <R> List<R> results(String criterion, List<R> matches) {
        logSearch(criterion, matches.size());
        return matches;
    }

    protected void logSearch(String criterion, int count) {
        if (count == 0) {
            log.warn("Search {} by {}: 0 matches", typeName, criterion);
        } else {
            log.info("Search {} by {}: matches = {}", typeName, criterion, count);
        }
    }

    public int size() {
        return items.size();
    }
}
