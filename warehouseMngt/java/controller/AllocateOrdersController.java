package controller;

import dto.AllocationFragmentDTO;
import dto.LineEligibilityDTO;
import mapper.AllocationMapper;
import repos.WMSRepository;
import domain.*;
import mapper.EligibilityMapper;
import service.AllocationService;

import java.util.*;

/**
 * Controller for USEI02 - Order Eligibility & Allocation
 * This controller wires the DataLoader and constructs a DispatchService.
 */
public class AllocateOrdersController {

    /** Service orchestrating allocation. */
    private AllocationService service;

    /** Repository providing access to orders, warehouses and items. */
    private WMSRepository repository;

    /** Target warehouse identifier for which allocation is executed. */
    private String warehouseId;

    /** The warehouse entity resolved from {@code warehouseId}. */
    private Warehouse warehouse;

    /** All orders managed by the system (fetched from the repository). */
    private Orders orders;

    /** Default allocation mode when an order-specific mode is not provided. */
    private final AllocationMode defaultMode = AllocationMode.valueOf("STRICT");

    /** Allocation result lines produced by the latest run (if applicable). */
    private List<OrderLine> result;

    /**
     * Mapping of order id → allocation mode, used to parameterize allocation per order.
     */
    private Map<String, AllocationMode> modeByOrderIdMap  = new LinkedHashMap<>();


    /**
     * Creates a controller bound to a specific warehouse.
     *
     * @param warehouseId the identifier of the warehouse to allocate from; must exist in the repository
     * @throws IllegalArgumentException if the warehouse cannot be found
     */
    public AllocateOrdersController(String warehouseId) {
        this.repository = WMSRepository.getInstance();
        this.orders = repository.getOrders();
        this.warehouseId = warehouseId;
        this.warehouse = repository.getWarehouse(warehouseId);
        this.modeByOrderIdMap = createModeByOrderIdMap();
    }

    /**
     * Returns the per-order allocation mode configuration.
     *
     * @return a map from order id to {@link AllocationMode}
     */
    public Map<String, AllocationMode> getModeByOrderIdMap() {
        return modeByOrderIdMap;
    }


    /**
     * Call the execution of the allocation workflow for the current warehouse/orders context.
     * <p>
     * Lazily initializes an {@link AllocationService} (if not already created)
     * using the current {@code warehouse}, {@code orders}, and {@code modeByOrderIdMap},
     * then invokes {@link AllocationService#allocate()} and stores the resulting
     * {@link OrderLine} list in {@code result}.
     * </p>
     *
     * @return {@code true} once the allocation has been executed
     *
     * @throws IllegalStateException if required dependencies are missing
     *         (e.g., {@code warehouse} or {@code orders} is {@code null})
     */
    public Boolean allocate() {

        if (this.service == null) {
            this.service = new AllocationService(warehouse, orders, modeByOrderIdMap);
        }

        this.result = service.allocate();

        //repository.saveAllocations(warehouseId, orders);

        return true;
    }

    /**
     * Sets this order allocation mode to user selected mode in the map for later allocation
     * @param orderId: selected user orderId
     * @param selectedMode: selected user mode
     */

    public boolean changeMode(String orderId, AllocationMode selectedMode) {
        modeByOrderIdMap.put(orderId, selectedMode);
        return true;
    }


    /**
     * Builds a map of allocation modes for the current set of orders, including
     * only those orders that are not yet processed.
     * <p>
     * For each unprocessed order, the map will contain an entry where the key is
     * the order ID and the value is the {@link AllocationMode} initialized to the
     * controller's {@code defaultMode}. Processed orders are intentionally
     * excluded.
     * </p>
     *
     * @return a new {@link LinkedHashMap} mapping order IDs to their initial
     *         {@link AllocationMode} for all unprocessed orders; never {@code null}.
     *
     */
    public Map<String, AllocationMode> createModeByOrderIdMap() {
        Map<String, Order> entries = orders.getOrders();
        Map<String, AllocationMode> modeByOrderIdMap = new LinkedHashMap<>();
        for (Map.Entry<String, Order> entry : entries.entrySet()) {
            if (!(entry.getValue().isProcessed())) {
                String orderId = entry.getKey();
                modeByOrderIdMap.put(orderId, defaultMode);
            }
        }
        return modeByOrderIdMap;
    }

    /**
     * Returns the list of available allocation modes for display/selection in the UI.
     * <p>
     * The values are sourced from {@link AllocationMode#getValues()} and
     * represent the user-facing labels of the supported modes.
     * </p>
     *
     * @return an array of allocation mode names; never {@code null}. The order
     *         matches that provided by {@code AllocationMode#getValues()}.
     *
     */
    public String[] getAllocationModes() {
        return AllocationMode.getValues();
    }

    /**
     * Produces a UI-ready view of the latest allocation result.
     * <p>
     * Maps the internal allocation output
     * into a list of {@link AllocationFragmentDTO} using {@link AllocationMapper}.
     * </p>
     *
     * @return a {@link LinkedList} of {@link AllocationFragmentDTO} representing
     *         the most recent allocation;
     * @see AllocationMapper
     * @see AllocationFragmentDTO
     */
    public LinkedList<AllocationFragmentDTO> displayAllocation()  {
        AllocationMapper mapper = new AllocationMapper();
        return mapper.toFragmentDTO(result);
    }

    /**
     * Produces a UI-ready view of the latest line-level eligibility result.
     * <p>
     * Maps the internal allocation output in {@code result} into a list of
     * {@link LineEligibilityDTO} using {@link EligibilityMapper}. Intended for
     * rendering eligibility/dispatch readiness per line.
     * </p>
     *
     * @return a {@link LinkedList} of {@link LineEligibilityDTO} derived from the
     *         most recent allocation output
     * @see EligibilityMapper
     * @see LineEligibilityDTO
     */
    public LinkedList<LineEligibilityDTO> displayEligibility()  {
        EligibilityMapper mapper = new EligibilityMapper();
        return mapper.toEligibilityDTO(result);
    }
}
