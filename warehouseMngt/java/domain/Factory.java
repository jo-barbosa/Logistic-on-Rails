package domain;

/**
 * Generic factory interface for creating objects from string array data.
 *
 * @param <T> the type of object to create
 */
public interface Factory<T> {
    /**
     * Creates an object of type T from the provided string array data.
     *
     * @param data the string array containing the data needed to create the object
     * @return the created object of type T
     * @throws IllegalArgumentException if the data is invalid or insufficient
     */
    T create(String[] data);
}