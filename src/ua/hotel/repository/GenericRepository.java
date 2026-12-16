package ua.hotel.repository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GenericRepository<T> {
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
            log.warn("Missing {} {}", typeName, identity);
        } else {
            log.info("Found {} {}", typeName, identity);
        }
        return Optional.ofNullable(item);
    }

    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public int size() {
        return items.size();
    }
}
