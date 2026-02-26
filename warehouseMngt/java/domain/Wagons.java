package domain;

import java.util.*;

/**
 * Manages a collection of wagons and provides functionality to load and retrieve wagons.
 * Validates wagon data against existing items to ensure data integrity.
 */
public class Wagons {
    private Map<String, Wagon> wagons;
    private final BoxFactory boxFactory = new BoxFactory();

    /**
     * Constructs a new Wagons instance with an empty list of wagons.
     */
    public Wagons() {
        this.wagons = new HashMap<>();
    }

    /**
     * Returns an unmodifiable list of all wagons.
     *
     * @return an unmodifiable list containing all wagons
     */
    public Set<Wagon> getWagons() {
        return Collections.unmodifiableSet(new HashSet<>(wagons.values()));
    }

    /**
     * Loads a new wagon from the provided data array.
     * Validates the wagon data before creating and adding the wagon to the collection.
     *
     * @param wagonData array containing wagon data in the following order:
     *                  [wagonId, boxId, SKU, quantity, expiryDate, receivedDate]
     * @throws IllegalArgumentException if the wagon data is invalid
     */
    public void loadWagon(String[] wagonData) {
        if (wagonData == null || wagonData.length < 5) {
            throw new IllegalArgumentException("Invalid wagon data");
        }
        Wagon wagon;
        String wagonId = wagonData[0];
        if(!wagons.containsKey(wagonId)){
            wagon = new Wagon(wagonId);
            wagons.put(wagonId, wagon);
        }else {
            wagon = wagons.get(wagonId);
        }

        String[] boxData = java.util.Arrays.copyOfRange(wagonData, 1, wagonData.length);
        Box box = boxFactory.create(boxData);
        wagon.addBox(box);
    }

    public Wagon getWagonById(String wagonId) {
        if (wagonId == null) {
            throw new IllegalArgumentException("wagonId cannot be null.");
        }
        return wagons.get(wagonId);
    }


    public Wagon getFirstEmptyWagon() {
        for (Wagon wagon : wagons.values()) {
            if (wagon.isEmpty()) {
                return wagon;
            }
        }
        return null;
    }

    public void carryBoxToWagon(Box box, Wagon wagon) {
        if (box == null) {
            throw new IllegalArgumentException("box cannot be null.");
        }
        if (wagon == null) {
            throw new IllegalArgumentException("wagon cannot be null.");
        }
        wagon.addBox(box);
    }

    public void addWagon(Wagon wagon) {
        if (wagon == null) {
            throw new IllegalArgumentException("wagon cannot be null.");
        }
        wagons.put(wagon.getWagonId(), wagon);
    }
}
