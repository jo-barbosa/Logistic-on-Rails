package service;

import adapter.StationAccess;
import domain.Filters;
import domain.GeoRect;
import domain.InvalidBoundsException;
import domain.InvalidFilterException;
import trees.KDTree;
import trees.KDTreeNodeInterface;
import trees.KDTreeRange;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * USEI08 service: rectangle search (inclusive) with optional filters, on top of a KDTree.
 *
 * <p>Results are returned in a deterministic order: latitude ascending, longitude ascending,
 * then station name ascending (case-insensitive). The service uses a {@link StationAccess}
 * adapter to obtain domain-specific fields required for filtering and tie-breaking.</p>
 *
 * @param <E> KD-tree value type which must be Comparable and implement {@link KDTreeNodeInterface}
 */
public class RectangleSearchService<E extends Comparable<E> & KDTreeNodeInterface> {

    /** KD-tree backing the search; key type is not used by this service. */
    private final KDTree<E> tree;
    private final StationAccess<E> access;

    /**
     * Constructs a new RectangleSearchService.
     *
     * @param tree the KD-tree to query (must not be null)
     * @param access adapter exposing name/country/isCity/isMainStation (must not be null)
     */
    public RectangleSearchService(KDTree<E> tree, StationAccess<E> access) {
        this.tree = Objects.requireNonNull(tree, "tree");
        this.access = Objects.requireNonNull(access, "access");
    }

    /**
     * Searches the KD-tree for values within the provided geographic rectangle (inclusive)
     * and that satisfy the optional filters.
     *
     * @param rect the geographic rectangle; must be non-null and within valid lat/lon ranges
     * @param filters optional filters; may be null to indicate no filters
     * @return list of matching values sorted by latitude asc, longitude asc, then name asc
     * @throws InvalidBoundsException if rect is null or lat/lon values out of allowed ranges
     * @throws InvalidFilterException if filters contain unsupported values (e.g. unsupported country)
     */
    public List<E> searchByRectangle(GeoRect rect, Filters filters) {
        GeoRect r = normalizeAndValidate(rect);
        validateFilters(filters);

        Predicate<E> extra = v ->
                filters.isCity.matches(access.isCity(v)) &&
                        filters.isMainStation.matches(access.isMainStation(v)) &&
                        (filters.isCountryAll() || filters.country.equalsIgnoreCase(safe(access.country(v))));

        // Use wildcard-typed tree directly; KDTreeRange will accept the tree and perform the range search.
        List<E> hits = KDTreeRange.rangeSearch(
                tree, r.latMin, r.latMax, r.lonMin, r.lonMax, extra);

        Comparator<E> byLatLonName = Comparator
                .comparingDouble((E e) -> e.getPoint().y)                            // latitude ASC
                .thenComparingDouble(e -> e.getPoint().x)                            // longitude ASC
                .thenComparing(e -> safe(access.name(e)), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(e -> safe(access.name(e)));                           // final tie-breaker (case-sensitive)

        return hits.stream().sorted(byLatLonName).collect(Collectors.toList());
    }

    /**
     * Null-safe string helper used for comparisons and sorting.
     *
     * @param s input string that may be null
     * @return empty string when s is null, otherwise s itself
     */
    private String safe(String s) { return s == null ? "" : s; }

    /**
     * Normalize rectangle bounds (swap min/max if necessary) and validate ranges.
     *
     * @param input the input rectangle
     * @return a normalized GeoRect with lat/lon boundaries in correct order
     * @throws InvalidBoundsException when input is null or values are out of allowed ranges
     */
    private GeoRect normalizeAndValidate(GeoRect input) {
        if (input == null) throw new InvalidBoundsException("rect is null");

        double latMin = input.latMin, latMax = input.latMax;
        double lonMin = input.lonMin, lonMax = input.lonMax;

        if (latMin > latMax) { double tmp = latMin; latMin = latMax; latMax = tmp; }
        if (lonMin > lonMax) { double tmp = lonMin; lonMin = lonMax; lonMax = tmp; }

        if (latMin < -90 || latMax > 90)
            throw new InvalidBoundsException("Latitude must be within [-90, 90]: ["+latMin+","+latMax+"]");
        if (lonMin < -180 || lonMax > 180)
            throw new InvalidBoundsException("Longitude must be within [-180, 180]: ["+lonMin+","+lonMax+"]");

        return new GeoRect(latMin, latMax, lonMin, lonMax);
    }

    /**
     * Validates the provided Filters instance and throws when unsupported values are found.
     *
     * @param f filters to validate; may be null (treated as no filters)
     * @throws InvalidFilterException when filters contain unsupported country codes
     */
    private void validateFilters(Filters f) {
        if (f == null) return;
        // Filters guarantees a non-null, normalized country string; simply normalize case here.
        String c = f.country.trim().toUpperCase(Locale.ROOT);
        if (!c.isEmpty() && !"ALL".equals(c) && !"PT".equals(c) && !"ES".equals(c)) {
            throw new InvalidFilterException("country must be PT|ES|ALL. Got: " + f.country);
        }
    }
}
