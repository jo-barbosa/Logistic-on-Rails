package domain;

import java.util.Objects;

/**
 * Immutable value object that represents filtering criteria used by the
 * geographic search and station listing code.
 *
 * <p>Filters supports three-valued boolean filters for city/main-station
 * membership via {@link TriState} and a country code filter. The special
 * country value {@link #COUNTRY_ALL} indicates "no country filtering".
 * The constructor normalizes null or lower-cased country inputs to a
 * canonical upper-case representation.</p>
 */
public final class Filters {
    /** Special value for country to indicate no filtering by country */
    public static final String COUNTRY_ALL = "ALL";
    public final TriState isCity;
    public final TriState isMainStation;
    /** "PT", "ES", or "ALL" */
    public final String country;

    /** Constructor for Filters
     * @param isCity TriState filter for city stations (true = only cities, false = only non-cities, ANY = no filter)
     * @param isMainStation TriState filter for main stations (true = only main stations, false = only non-main stations, ANY = no filter)
     * @param country Country code filter (e.g. "PT", "ES"). Passing {@code null} or an empty value will be treated as {@link #COUNTRY_ALL} (no filtering by country)
     */
    public Filters(TriState isCity, TriState isMainStation, String country) {
        this.isCity = isCity == null ? TriState.ANY : isCity;
        this.isMainStation = isMainStation == null ? TriState.ANY : isMainStation;
        this.country = (country == null ? COUNTRY_ALL : country.trim().toUpperCase());
    }

    /** Check if the country filter is set to {@link #COUNTRY_ALL}.
     *
     * @return true if country filter is {@code "ALL"}, false otherwise
     */
    public boolean isCountryAll() { return Objects.equals(country, COUNTRY_ALL); }

    /** String representation of Filters
     * @return String describing the filter settings
     */
    @Override public String toString() {
        return "Filters{isCity=" + isCity + ", isMainStation=" + isMainStation +
                ", country='" + country + "'}";
    }
}
