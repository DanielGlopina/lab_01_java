package ua.hotel.repository;

public final class DuplicateIdentityException extends IllegalStateException {
    public DuplicateIdentityException(String type, String identity) {
        super("Duplicate " + type + " identity: " + identity);
    }
}
