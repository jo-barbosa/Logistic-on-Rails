package ui;

import service.PickingPlanService;
import domain.DistanceCalculator;
import domain.PickPath;
import domain.PickStop;
import domain.DeterministicSweep;
import domain.SequencingStrategy;
import domain.NearestNeighbour; // If your class is named nearestNeighbour (lowercase), change this import

import java.util.ArrayList;
import java.util.List;

/**
 * Text-based UI for USEI04 – Pick Path Sequencing.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Receives allocations (from USEI03 output or a caller),</li>
 *   <li>Merges duplicate bays into unique stops,</li>
 *   <li>Executes Strategy A (deterministic sweep) and Strategy B (nearest neighbour),</li>
 *   <li>Prints paths and per-leg distances in a readable way (no return leg).</li>
 * </ul>
 *
 * <p>How to integrate:
 * <ul>
 *   <li>In your main menu (USLP02), create an option that builds the allocations list
 *       from your previously computed picking plan, then call:
 *       {@code new PickPathSequencingUI().run(warehouseId, allocations);}</li>
 * </ul>
 */
public class PickPathSequencingUI {

    private final DistanceCalculator calc;
    private final SequencingStrategy stratA;
    private final SequencingStrategy stratB;
    private final PickingPlanService service;

    /**
     * Default constructor that wires default implementations:
     * {@link DistanceCalculator}, {@link DeterministicSweep}, {@link NearestNeighbour}
     * and {@link PickingPlanService}.
     */
    public PickPathSequencingUI() {
        // Wire defaults
        this.calc = new DistanceCalculator();
        this.stratA = new DeterministicSweep();
        this.stratB = new NearestNeighbour();
        this.service = new PickingPlanService(calc, stratA, stratB);
    }

    /**
     * Constructor allowing dependency injection for testing or customization.
     *
     * @param calc the distance calculator to use for leg computations
     * @param stratA sequencing strategy A (deterministic sweep)
     * @param stratB sequencing strategy B (nearest neighbour)
     * @param service picking plan service that builds stops and sequences paths
     */
    public PickPathSequencingUI(DistanceCalculator calc,
                                SequencingStrategy stratA,
                                SequencingStrategy stratB,
                                PickingPlanService service) {
        this.calc = calc;
        this.stratA = stratA;
        this.stratB = stratB;
        this.service = service;
    }

    /**
     * Entry point for the UI flow.
     *
     * <p>Performs the following steps:
     * <ol>
     *   <li>Merge duplicate allocations into unique {@link PickStop} entries,</li>
     *   <li>Sequence using deterministic sweep (Strategy A),</li>
     *   <li>Sequence using nearest neighbour (Strategy B),</li>
     *   <li>Print results to standard output.</li>
     * </ol>
     *
     * @param warehouseId optional warehouse identifier; may be {@code null} if not relevant
     */
    public void run(String warehouseId) {
        println("");
        println("USEI04 – Pick Path Sequencing");
        println("Origin: (0,0) | Aisle spacing: 3 | No return leg");
        println("");

        // 1) Merge duplicate bays into unique stops
        List<PickStop> stops = new ArrayList<>();
        try {
            stops = service.buildStopsFromAllocations();
            printMergedStops(stops);
        } catch (Exception e) {
            println("Error while building or printing merged stops: " + e.getMessage());
            e.printStackTrace();
        }

        // 2) Strategy A – deterministic sweep
        try {
            PickPath pathA = service.sequenceDeterministic(stops);
            printPath("Strategy A – Deterministic sweep (aisle↑, bay↑)", pathA);
        } catch (Exception e) {
            println("Error while sequencing Strategy A: " + e.getMessage());
            e.printStackTrace();
        }

        // 3) Strategy B – nearest neighbour
        try {
            PickPath pathB = service.sequenceNearestNeighbour(stops);
            printPath("Strategy B – Nearest neighbour (greedy by D)", pathB);
        } catch (Exception e) {
            println("Error while sequencing Strategy B: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ---------- Helpers (printing) ----------
    /**
     * Print merged stops (unique by warehouseId, aisle, bay).
     *
     * @param stops the list of merged {@link PickStop} instances
     */
    private void printMergedStops(List<PickStop> stops) {
        try {
            println("Merged input stops (unique (warehouseId, aisle, bay)):");
            if (stops.isEmpty()) {
                println("  (none) – distance will be 0");
                println("");
                return;
            }
            for (int i = 0; i < stops.size(); i++) {
                PickStop s = stops.get(i);
                println(String.format("  %2d) (%s,%d,%d)  qty=%d",
                        i + 1,
                        s.warehouseId() == null ? "-" : s.warehouseId(),
                        s.aisle(), s.bay(), s.totalQty()));
            }
            println("");
        } catch (Exception e) {
            println("Error printing merged stops: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Print a sequencing path including per-leg distances from the origin (0,0).
     *
     * <p>The printed legs use the configured {@link DistanceCalculator} to compute distances
     * between successive stops. No return leg to origin is included.
     *
     * @param title descriptive title for the path being printed
     * @param path the {@link PickPath} containing ordered stops to print
     */
    private void printPath(String title, PickPath path) {
        try {
            println(title);
            List<PickStop> list = path.orderedStops();
            if (list.isEmpty()) {
                println("  Path: (empty)");
                println("  Total distance: 0");
                println("");
                return;
            }

            // Summary list
            for (int i = 0; i < list.size(); i++) {
                PickStop s = list.get(i);
                println(String.format("  %2d) (aisle=%d, bay=%d)  qty=%d  [wh=%s]",
                        i + 1, s.aisle(), s.bay(), s.totalQty(),
                        s.warehouseId() == null ? "-" : s.warehouseId()));
            }

            // Per-leg distances using the assignment's D
            println("  Legs (D):");
            int total = 0;
            int a = 0, b = 0; // origin (0,0)
            for (PickStop s : list) {
                int leg = calc.distance(a, b, s.aisle(), s.bay());
                println(String.format("    (%d,%d) -> (%d,%d) = %d",
                        a, b, s.aisle(), s.bay(), leg));
                total += leg;
                a = s.aisle();
                b = s.bay();
            }

            println(String.format("  Total distance: %d", total));
            println("");
        } catch (Exception e) {
            println("Error printing path \"" + title + "\": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Simple println wrapper used by this UI.
     *
     * @param s string to print
     */
    private static void println(String s) {
        System.out.println(s);
    }

    // ---------- Demo main ----------
//    /**
//     * Demo entry point that constructs sample allocations and runs the UI.
//     *
//     * <p>Intended for local demonstration only; remove or replace when integrating.
//     *
//     * @param args not used
//     */
//    public static void main(String[] args) {
//        PickPathSequencingUI ui = new PickPathSequencingUI();
//
//        // Demo allocations (to be replaced with real USEI03 output)
//        List<PickingPlanService.AllocationInput> demo = new ArrayList<>();
//        // Original entries plus expanded cases to test merging, zeros and multiple warehouses
//        demo.add(new PickingPlanService.AllocationInput("W1", 1, 8, 5));
//        demo.add(new PickingPlanService.AllocationInput("W1", 2, 2, 2));
//        demo.add(new PickingPlanService.AllocationInput("W1", 3, 4, 4));
//        demo.add(new PickingPlanService.AllocationInput("W1", 2, 2, 10));   // duplicate bay (2,2)
//        demo.add(new PickingPlanService.AllocationInput("W1", 8, 2, 3));
//        demo.add(new PickingPlanService.AllocationInput("W1", 4, 6, 20));
//        demo.add(new PickingPlanService.AllocationInput("W1", 7, 4, 12));
//        demo.add(new PickingPlanService.AllocationInput("W1", 2, 8, 1));
//        demo.add(new PickingPlanService.AllocationInput("W1", 4, 6, 0));   // zero qty
//        demo.add(new PickingPlanService.AllocationInput("W1", 9, 5, 15));
//
//        // Additional entries to stress-test sequencing & merging
//        demo.add(new PickingPlanService.AllocationInput("W1", 1, 8, 3));   // duplicate bay (1,8)
//        demo.add(new PickingPlanService.AllocationInput("W1", 3, 4, 6));   // duplicate bay (3,4)
//        demo.add(new PickingPlanService.AllocationInput("W1", 5, 1, 7));
//        demo.add(new PickingPlanService.AllocationInput("W1", 6, 9, 9));
//        demo.add(new PickingPlanService.AllocationInput("W2", 2, 2, 5));   // different warehouse
//        demo.add(new PickingPlanService.AllocationInput("W2", 4, 6, 2));
//        demo.add(new PickingPlanService.AllocationInput("W2", 7, 4, 4));
//        demo.add(new PickingPlanService.AllocationInput("W2", 9, 5, 1));
//        demo.add(new PickingPlanService.AllocationInput("W1", 10, 10, 8));
//        demo.add(new PickingPlanService.AllocationInput("W1", 11, 3, 11));
//        demo.add(new PickingPlanService.AllocationInput("W1", 12, 12, 0));  // zero qty
//        demo.add(new PickingPlanService.AllocationInput("W1", 8, 2, 5));   // duplicate bay (8,2)
//        demo.add(new PickingPlanService.AllocationInput("W1", 2, 8, 4));   // duplicate bay (2,8)
//        demo.add(new PickingPlanService.AllocationInput("W3", 1, 1, 13));  // another warehouse
//
//
//        try {
//            ui.run("W1", demo);
//        } catch (Exception e) {
//            println("Unhandled error running UI: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
}