package ua.hotel.repository;

@FunctionalInterface
public interface IdentityExtractor<T> {
    String identityOf(T item);
}
