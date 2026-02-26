// file: warehouseMngt/java/usei08/StationAccessImpl.java
package adapter;

import domain.Station;

/**
 * Concrete {@link StationAccess} implementation for the {@link domain.Station} domain type.
 *
 * <p>This adapter exposes the fields required by search/filter code: name, country,
 * and boolean flags indicating whether a station is a city or a main station.</p>
 */
public final class StationAccessImpl implements StationAccess<Station> {
    /**
     * Returns the station's display name.
     *
     * @param v the station instance
     * @return the station name (non-null)
     */
    @Override public String name(Station v) { return v.getName(); }

    /**
     * Returns the station's country code (ISO alpha-2) or other canonical value.
     *
     * @param v the station instance
     * @return the country code for the station
     */
    @Override public String country(Station v) { return v.getCountry(); }

    /**
     * Whether the station is located in a city.
     *
     * @param v the station instance
     * @return true if the station is a city station
     */
    @Override public boolean isCity(Station v) { return v.isCity(); }

    /**
     * Whether the station is a main station.
     *
     * @param v the station instance
     * @return true if the station is a main station
     */
    @Override public boolean isMainStation(Station v) { return v.isMainStation(); }
}