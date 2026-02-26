package domain;

import dto.BayDTO;
import dto.BoxDTO;

import java.util.*;

/**
 * Represents a warehouse containing bays organized by aisles and managing box ID uniqueness.
 */
public class Warehouse {
    private final String warehouseId;
    private final Map<String, Map<String, Bay>> aislesBays = new HashMap<>();
    private final Set<String> boxIds = new HashSet<>(); // For uniqueness validation
    private final BayFactory bayFactory = new BayFactory();
    //alterar linkedList para priorityqueue se necessario Sprint 2
    private final Map<String, LinkedList<Box>> skuBoxMap = new HashMap<>();

    /**
     * Constructs a new Warehouse with the specified ID.
     *
     * @param warehouseId the unique identifier for this warehouse
     */
    public Warehouse(String warehouseId) {
        this.warehouseId = warehouseId;
    }


    /**
     * Adds a bay to the warehouse, ensuring the bay ID is unique within its aisle.
     *
     * @param bay the bay to add
     * @throws IllegalArgumentException if the bay ID is not unique within its aisle
     */
    private void addBay(Bay bay) {
        String aisleId = bay.getAisleId();
        String bayId = bay.getBayId();
        if (aisleId == null || bayId == null) {
            throw new IllegalArgumentException("Aisle ID and Bay ID cannot be null");
        } else if (!isBayIdUnique(aisleId, bayId)) {
            throw new IllegalArgumentException("Bay ID must be unique within its aisle");
        } else {
            aislesBays.computeIfAbsent(aisleId, k -> new HashMap<>()).put(bayId, bay);
        }
    }

    /**
     * Checks if a bay ID is unique within its aisle.
     *
     * @param aisleId the aisle identifier
     * @param bayId   the bay identifier to check
     * @return true if the bay ID is unique within the aisle, false otherwise
     */
    private boolean isBayIdUnique(String aisleId, String bayId) {
        Map<String, Bay> baysInAisle = aislesBays.get(aisleId);
        return baysInAisle == null || !baysInAisle.containsKey(bayId);
    }

    /**
     * Load a bay from the provided data array.
     *
     * @param bayData array containing bay data
     */
    public void loadBay(String[] bayData) {
        if (bayData == null) {
            throw new IllegalArgumentException("Bay data cannot be null");
        }

        Bay bay = bayFactory.create(bayData);
        addBay(bay);
    }

    /**
     * Gets all bays in a specific aisle.
     *
     * @param aisleId the aisle identifier
     * @return a list of bays in the aisle, or empty list if aisle doesn't exist
     */
    public List<Bay> getBaysInAisle(String aisleId) {
        Map<String, Bay> baysInAisle = aislesBays.get(aisleId);
        if (baysInAisle != null) {
            List<Bay> bays = new ArrayList<>(baysInAisle.values());
            bays.sort(Comparator.comparing(bay -> Integer.parseInt(bay.getBayId())));
            return bays;
        }
        return Collections.emptyList();
    }

    /**
     * Gets all aisle IDs in this warehouse.
     *
     * @return a set of aisle identifiers
     */
    public Set<String> getAisleIds() {
        return new HashSet<>(aislesBays.keySet());
    }

    /**
     * Gets all bays in this warehouse.
     *
     * @return a list of all bays
     */
    public List<Bay> getAllBays() {
        List<Bay> allBays = new ArrayList<>();
        for (Map<String, Bay> bays : aislesBays.values()) {
            allBays.addAll(bays.values());
        }
        allBays.sort(Comparator.comparing((Bay bay) -> Integer.parseInt(bay.getAisleId())).thenComparing(bay -> Integer.parseInt(bay.getBayId())));
        return allBays;
    }


    /**
     * Checks if a box ID is unique within this warehouse and adds it if unique.
     *
     * @param boxId the box identifier to check
     * @return true if the box ID was unique and added, false if it already exists
     */
    public boolean isBoxIdUnique(String boxId) {
        return !boxIds.contains(boxId);
    }


    /**
     * Registers a box ID in the warehouse.
     *
     * @param boxId the box identifier to register
     * @return true if the box ID was successfully registered, false if it already exists
     */
    public boolean registerBoxId(String boxId) {
        return boxIds.add(boxId);
    }

    /**
     * Gets the warehouse ID.
     *
     * @return the warehouse identifier
     */
    public String getWarehouseId() {
        return warehouseId;
    }

    /**
     * Finds the first bay in the warehouse with available capacity.
     * Bays are checked in order of aisle and bay IDs.
     *
     * @return the first bay with available capacity, or null if no such bay exists
     */
    public Bay getFirstFreeLocation() {
        //need this to be sorted by aisle and bay, because hashmaps are not sorted by integer value

        List<String> sortedAisleIds = new ArrayList<>(aislesBays.keySet());
        sortedAisleIds.sort(Comparator.comparing(Integer::parseInt));
        for (String aisleId : sortedAisleIds) {
            Map<String, Bay> bays = aislesBays.get(aisleId);
            List<String> sortedBayIds = new ArrayList<>(bays.keySet());
            sortedBayIds.sort(Comparator.comparing(Integer::parseInt));
            for (String bayId : sortedBayIds) {
                Bay bay = bays.get(bayId);
                if (bay.hasCapacity()) {
                    return bay;
                }
            }
        }
        return null;
    }

    /**
     * Stores a box in the first available bay in the warehouse.
     * Ensures the box ID is unique and inserts the box in the correct position for its SKU.
     *
     * @param box the box to store
     * @return true if the box was successfully stored
     * @throws IllegalArgumentException if the box is null or its ID is not unique
     * @throws IllegalStateException if no free location is available
     */
    public boolean storeBox(Box box) {
        if (box == null) {
            throw new IllegalArgumentException("Box cannot be null");
        }
        if (!isBoxIdUnique(box.getBoxId())) {
            throw new IllegalArgumentException("Box with ID " + box.getBoxId() + " already exists");
        }
        Bay bay = getFirstFreeLocation();
        if (bay == null) {
            throw new IllegalStateException("No free location available");
        }
        bay.addBox(box);
        registerBoxId(box.getBoxId());
        insertBoxInCorretPosition(box);
        return true;
    }

    /**
     * Inserts a box into the correct position in the SKU-specific list, maintaining order.
     *
     * @param newBox the box to insert
     */
    private void insertBoxInCorretPosition(Box newBox) {
        String sku = newBox.getSKU();
        LinkedList<Box> boxes = skuBoxMap.computeIfAbsent(sku, k -> new LinkedList<>());
        if (boxes.isEmpty()) {
            boxes.add(newBox);
            return;
        }
        int index = 0;
        while (index < boxes.size()) {
            Box currentBox = boxes.get(index);
            if (newBox.compareTo(currentBox) < 0) {
                break;
            }
            index++;
        }
        boxes.add(index, newBox);
    }

    /**
     * Gets the total number of unique boxes stored in the warehouse.
     *
     * @return the total number of boxes
     */
    public int getTotalBoxesStored() {
        return boxIds.size();
    }

    /**
     * Removes a fully allocated box from the warehouse.
     *
     * @param box the box to remove
     * @return true if the box was successfully removed
     * @throws IllegalArgumentException if the box is null
     */
    public boolean removeEmptyBox(Box box) {
        if (box == null) {
            throw new IllegalArgumentException("Box cannot be null");
//        } else if (!boxIds.contains(box.getBoxId())) {
//            throw new IllegalArgumentException("Box with ID " + box.getBoxId() + " does not exist in the warehouse");
        } else {
            // Find the bay where the box is located
            String bayId = box.getBayId();
            String aisleId = box.getAisleId();
            Map<String, Bay> baysInAisle = aislesBays.get(aisleId);
            if (baysInAisle != null) {
                Bay bay = baysInAisle.get(bayId);
                if (bay != null) {
                    boolean removedFromBay = bay.removeBox(box);
                    if (removedFromBay) {
                        boxIds.remove(box.getBoxId());
                        // Also remove from skuBoxMap
                        LinkedList<Box> boxes = skuBoxMap.get(box.getSKU());
                        if (boxes != null) {
                            boxes.remove(box);
                            if (boxes.isEmpty()) {
                                skuBoxMap.remove(box.getSKU());
                            }
                        }
                        return true;
                    }
                }
            }
            return false; // Box not found in its recorded location
        }
    }

    /**
     * Relocates a box from its current bay to a target bay.
     * Updates the box's location information and removes it from the current bay.
     *
     * @param box the box to relocate
     * @param targetBay the target bay to which the box will be relocated
     */
    public void relocateBox(Box box, Bay targetBay) {
        String currentAisleId = box.getAisleId();
        String currentBayId = box.getBayId();
        Bay currentBay = aislesBays.get(currentAisleId).get(currentBayId);
        targetBay.relocateBox(box, currentBay);

    }


    public Box getBoxByDTO(BoxDTO boxDTO) {
        String boxId = boxDTO.getBoxId();
        String aisleId = boxDTO.getAisleId();
        String bayId = boxDTO.getBayId();
        if (boxIds.contains(boxId)){
            Bay bay = aislesBays.get(aisleId).get(bayId);
            if (bay != null) {
                return bay.getBoxById(boxId);
            }
        }
        return null;
    }

    public Bay getBayByDTO(BayDTO targetBayDTO) {
        String aisleId = targetBayDTO.getAisleId();
        String bayId = targetBayDTO.getBayId();
        if (aislesBays.containsKey(aisleId)){
            return aislesBays.get(aisleId).get(bayId);
        }
        return null;
    }

    /**
     * Returns the boxes stored for the given {@code sku} in this warehouse.
     * <p>
     * This method never returns {@code null}. It returns a <em>defensive copy</em> of the
     * internal list so that callers can iterate/sort/mutate the returned list without
     * affecting the warehouse's internal state.
     * </p>
     *
     * @param sku the stock keeping unit key; must not be {@code null} or blank
     * @return a (possibly null) list of boxes that carry the given SKU
     * @throws IllegalArgumentException if {@code sku} is {@code null} or blank
     */
    public LinkedList<Box> getBoxesBySKU(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU must not be null or blank");
        }
        return skuBoxMap.get(sku);
    }

    public Bay getBayByData(String aisleId, String bayId) {
        Map<String, Bay> baysInAisle = aislesBays.get(aisleId);
        if (baysInAisle != null) {
            return baysInAisle.get(bayId);
        }
        return null;
    }

}
