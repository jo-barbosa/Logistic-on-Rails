package domain;

import java.util.Objects;

/**
 * Represents a composite key for station lookup based on timezone group and country.
 *
 * This class is immutable and implements Comparable to be used as a key in
 * sorted data structures like an AVL tree. The comparison logic
 * prioritizes timezoneGroup, then country.
 */
public class TimezoneCountryKey implements Comparable<TimezoneCountryKey> {

    private final String timeZoneGroup;
    private final String country;

    /**
     * Constructs a new TimezoneCountryKey.
     *
     * @param timeZoneGroup The timezone group (e.g., "CET", "WET/GMT")
     * @param country       The country code (e.g., "FR", "PT")
     */
    public TimezoneCountryKey(String timeZoneGroup, String country) {

        this.timeZoneGroup = timeZoneGroup;
        this.country = country;
    }

    /**
     * Gets the timezone group.
     * @return the timezone group
     */
    public String getTimeZoneGroup() {
        return timeZoneGroup;
    }

    /**
     * Gets the country code.
     * @return the country code
     */
    public String getCountry() {
        return country;
    }

    /**
     * Compares this key to another.
     * Order is: 1st by timeZoneGroup, 2nd by country.
     *
     * @param other The other key to compare against.
     * @return a negative integer, zero, or a positive integer as this object
     * is less than, equal to, or greater than the specified object.
     */
    @Override
    public int compareTo(TimezoneCountryKey other) {
        // 1. Compare by timezone group
        int groupCompare = this.timeZoneGroup.compareTo(other.timeZoneGroup);
        if (groupCompare != 0) {
            return groupCompare;
        }
        // 2. If groups are equal, compare by country
        return this.country.compareTo(other.country);
    }

    /**
     * Checks if this key is equal to another object.
     * Based on both timeZoneGroup and country.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimezoneCountryKey that = (TimezoneCountryKey) o;
        return timeZoneGroup.equals(that.timeZoneGroup) &&
                country.equals(that.country);
    }

    /**
     * Generates a hash code for this key.
     * Based on both timeZoneGroup and country.
     */
    @Override
    public int hashCode() {
        return Objects.hash(timeZoneGroup, country);
    }
}