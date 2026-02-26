package ui;

import controller.PickingPlanController;
import domain.Order;
import domain.OrderLine;
import domain.PickingPlan;
import domain.Trolley;
import domain.PackingHeuristic;
import dto.PickingPlanDTO;

import java.util.*;

/**
 * Text-based User Interface (UI) for the Picking Plan functionality (USEI03).
 * It handles user input (e.g., trolley capacity, heuristic selection, order selection) from the Warehouse Planner
 * and displays the generated plan results (USLP02).
 */
public class PickingPlanUI {

    private final PickingPlanController controller;
    private final String warehouseId;

    /**
     * Constructs the UI and initializes a {@link PickingPlanController} instance that handles the business logic
     * for the specified warehouse.
     *
     * @param warehouseId the unique identifier of the warehouse for which the plan is created
     */
    public PickingPlanUI(String warehouseId) {
        this.controller = new PickingPlanController(warehouseId);
        this.warehouseId = warehouseId;
    }

    /**
     * Executes the main flow for generating a Picking Plan (USEI03).
     * Orchestrates input gathering, validation, user confirmation, and result display.
     * Handles common errors (e.g., no allocated orders) and allows the user to retry
     * or return to the main menu.
     *
     * @param scanner the {@link Scanner} used to read user input
     */
    public void run(Scanner scanner) {
        boolean continueRunning = true;
        while (continueRunning) {
            System.out.println("\n--- Create Picking Plan for Warehouse: " + this.warehouseId + " ---");

            try {

                List<Order> allocatedOrders = controller.getAllocatedOrders();
                if (allocatedOrders.isEmpty()) {
                    System.err.println("Error: No allocated orders retrieved for warehouse " + warehouseId + ".");
                    continueRunning = promptRetryOrReturn(scanner);
                    continue;
                }
                Map<String, Order> selectedOrders = promptForOrderSelection(scanner, allocatedOrders);
                if (selectedOrders.isEmpty()) {
                    System.err.println("Error: No orders selected for dispatch.");
                    continueRunning = promptRetryOrReturn(scanner);
                    continue;
                }

                // 1. Get available heuristics
                List<PackingHeuristic> availableHeuristics = controller.getAvailableHeuristics();
                if (availableHeuristics.isEmpty()) {
                    System.out.println("Error: No packing heuristics are available. Returning.");
                    return;
                }

                // 2. Prompt for input (Capacity and Heuristic Selection)
                double capacity = promptForTrolleyCapacity(scanner);
                PackingHeuristic heuristic = promptForHeuristicSelection(scanner, availableHeuristics);

                // 3. Confirmation
                if (!confirmPlanParameters(scanner, capacity, heuristic)) {
                    System.out.println("Picking plan generation cancelled by user. Returning.");
                    return;
                }

                // 4. Delegate to Controller and get DTO (CTRL -> SERVICE -> REPO -> DTO)
                System.out.println("\nGenerating plan using " + heuristic + "...");

                PickingPlanDTO resultDTO = controller.generatePickingPlan(capacity, heuristic, selectedOrders);

                // 5. Display Results
                displayPickingPlan(resultDTO);

                // Exit loop after successful execution
                continueRunning = false;

            } catch (IllegalArgumentException e) {
                // Catches validation errors from prompt methods or controller logic
                if (e.getMessage().contains("No allocated orders found")) {
                    System.err.println("Error: No allocated orders found for warehouse " + warehouseId + ". Please allocate orders before generating a plan.");
                } else {
                    System.err.println("Input/Validation Error: " + e.getMessage());
                }
                // Prompt to retry or return to menu
                continueRunning = promptRetryOrReturn(scanner);
            } catch (Exception e) {
                // Catches unexpected errors (e.g., repository failure, unchecked exceptions)
                System.err.println("An unexpected error occurred during plan generation: " + e.getMessage());
                e.printStackTrace();
                // Prompt to retry or return to menu
                continueRunning = promptRetryOrReturn(scanner);
            }
        }
    }

    // --- Input Helper Methods ---

    /**
     * Prompts the user to enter the trolley's maximum capacity and validates the input.
     *
     * @param scanner the input scanner
     * @return the valid trolley capacity in kilograms
     */
    private double promptForTrolleyCapacity(Scanner scanner) {
        while (true) {
            System.out.print("Enter maximum trolley capacity (kg): ");
            try {
                if (!scanner.hasNextDouble()) {
                    scanner.nextLine(); // Consume invalid input
                    throw new IllegalArgumentException("Capacity must be a number.");
                }
                double capacity = scanner.nextDouble();
                scanner.nextLine(); // Consume newline
                if (capacity <= 0) {
                    throw new IllegalArgumentException("Capacity must be a positive value (> 0).");
                }
                return capacity;
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid input: " + e.getMessage());
            }
        }
    }

    /**
     * Prompts the user to select a packing heuristic from the available options.
     *
     * @param scanner the input scanner
     * @param availableHeuristics the list of heuristics available for selection
     * @return the selected {@link PackingHeuristic}
     */
    private PackingHeuristic promptForHeuristicSelection(Scanner scanner, List<PackingHeuristic> availableHeuristics) {
        while (true) {
            System.out.println("\nAvailable Packing Heuristics:");
            for (int i = 0; i < availableHeuristics.size(); i++) {
                // Displays options 1. FIRST_FIT, 2. BEST_FIT_DECREASING, etc.
                System.out.printf("%d. %s%n", i + 1, availableHeuristics.get(i).name());
            }
            System.out.print("Select heuristic by number: ");

            try {
                if (!scanner.hasNextInt()) {
                    scanner.nextLine();
                    throw new IllegalArgumentException("Selection must be a number.");
                }
                int selection = scanner.nextInt();
                scanner.nextLine();

                if (selection < 1 || selection > availableHeuristics.size()) {
                    throw new IllegalArgumentException("Invalid selection number. Must be between 1 and " + availableHeuristics.size());
                }
                // Return the selected enum value
                return availableHeuristics.get(selection - 1);
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid input: " + e.getMessage());
            }
        }
    }

    /**
     * Displays a summary of the plan parameters and asks the user for confirmation
     * before generating the plan.
     *
     * @param scanner the input scanner
     * @param capacity the specified trolley capacity
     * @param heuristic the selected packing heuristic
     * @return {@code true} if the user confirms, {@code false} otherwise
     */
    private boolean confirmPlanParameters(Scanner scanner, double capacity, PackingHeuristic heuristic) {
        System.out.println("\n--- Picking Plan Parameters Confirmation ---");
        System.out.printf("Trolley Capacity: %.2f kg%n", capacity);
        System.out.println("Selected Heuristic: " + heuristic.name());
        System.out.print("Proceed with plan generation? (y/n): ");

        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y");
    }

    /**
     * Prompts the user to retry the operation or return to the main menu after an error.
     *
     * @param scanner the input scanner
     * @return {@code true} to retry, {@code false} to return to the menu
     */
    private boolean promptRetryOrReturn(Scanner scanner) {
        while (true) {
            System.out.print("\nRetry with different parameters? (y/n) Or press 0 to go back to menu: ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y")) {
                return true;
            } else if (input.equals("n") || input.equals("0")) {
                return false;
            } else {
                System.err.println("Invalid input. Please enter 'y' to retry, 'n' to cancel, or '0' to return to menu.");
            }
        }
    }

    /**
     * Displays the generated picking plan summary and detailed item list to the Warehouse Planner,
     * fulfilling the USLP02 text output requirement.
     *
     * @param resultDTO the {@link PickingPlanDTO} containing the summarized and detailed plan data
     */
    private void displayPickingPlan(PickingPlanDTO resultDTO) {
        if (resultDTO == null || resultDTO.getPickingPlan() == null) {
            System.out.println("Plan generation failed or resulted in an empty output.");
            return;
        }

        System.out.println("\n=======================================================");
        System.out.println("         PICKING PLAN GENERATED SUCCESSFULLY");
        System.out.println("=======================================================");

        PickingPlan plan = resultDTO.getPickingPlan(); // Get the domain object from DTO
        System.out.println("Heuristic Used: " + plan.getHeuristic().name());
        System.out.println("Total Trolleys Used: " + plan.getTrolleys().size());

        System.out.println("\n--- Trolley Utilization Summary ---");
        if (plan.getTrolleys().isEmpty()) {
            System.out.println("(No trolleys were needed)");
        } else {
            plan.getTrolleys().forEach(trolley ->
                    System.out.printf("Trolley #%d: Capacity %.2f kg | Used %.2f kg | Utilization: %.2f%%%n",
                            trolley.getId(), trolley.getCapacity(), trolley.getCurrentWeight(), trolley.getUtilization() * 100)
            );
        }

        System.out.println("\n--- Detailed Picking List ---");
        if (plan.getTrolleys().isEmpty()) {
            System.out.println("(No items to pick)");
        } else {
            for (Trolley trolley : plan.getTrolleys()) {
                System.out.printf("\nTrolley #%d (%.2f / %.2f kg)%n", trolley.getId(), trolley.getCurrentWeight(), trolley.getCapacity());
                if (trolley.getFragments().isEmpty()) {
                    System.out.println("  (Empty)");
                    continue;
                }
                // Header
                System.out.println("  | Order ID | Line | Aisle | Bay  | Box ID | SKU    | Qty | Weight |");
                System.out.println("  |----------|------|-------|------|--------|--------|-----|--------|");
                // Fragment details
                trolley.getFragments().forEach(frag ->
                        System.out.printf("  | %-8s | %-4d | %-5s | %-4s | %-6s | %-6s | %-3d | %6.2f |%n",
                                frag.getOrderId(),
                                frag.getLineNo(),
                                frag.getAisleId(),
                                frag.getBayId(),
                                frag.getBoxId(),
                                frag.getSku(),
                                frag.getQty(),
                                frag.getCalculatedWeight())
                );
            }
        }
        System.out.println("\n================ END OF PLAN ================\n");
    }

    /**
     * Prompts the user to select orders (full or partial) for dispatch from the list of allocated orders.
     *
     * @param scanner the input scanner
     * @param allocatedOrders the list of available orders
     * @return a map of selected orders with their IDs as keys
     */
    private Map<String, Order> promptForOrderSelection(Scanner scanner, List<Order> allocatedOrders) {
        Map<String, Order> selectedOrders = new HashMap<>();
        System.out.println("\nAvailable Allocated Orders:");
        for (int i = 0; i < allocatedOrders.size(); i++) {
            Order order = allocatedOrders.get(i);
            System.out.printf("%d. Order ID: %s, Total Lines: %d%n", i + 1, order.getOrderId(), order.getOrderLines().size());
        }

        while (true) {
            System.out.print("Enter order numbers to dispatch (comma-separated, e.g., 1,3) or 0 to finish: ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                break;
            }

            String[] selections = input.split(",");
            for (String sel : selections) {
                try {
                    int index = Integer.parseInt(sel.trim()) - 1;
                    if (index < 0 || index >= allocatedOrders.size()) {
                        throw new IllegalArgumentException("Invalid order number.");
                    }
                    Order order = allocatedOrders.get(index);
                    System.out.println("\nDispatch full order " + order.getOrderId() + " or partial? (f/p): ");
                    String choice = scanner.nextLine().trim().toLowerCase();
                    if (choice.equals("f")) {
                        selectedOrders.put(order.getOrderId(), order);
                    } else if (choice.equals("p")) {
                        // Collect line numbers for partial order and pass to controller
                        System.out.println("Order Lines for " + order.getOrderId() + ":");
                        List<OrderLine> lines = order.getOrderLines();
                        for (int i = 0; i < lines.size(); i++) {
                            OrderLine line = lines.get(i);
                            System.out.printf("%d. Line No: %d, SKU: %s, Quantity: %d%n", i + 1, line.getLineNo(), line.getSKU(), line.getQuantity());
                        }
                        System.out.print("Enter line numbers to include (comma-separated, e.g., 1,3): ");
                        String lineInput = scanner.nextLine().trim();
                        String[] lineSelections = lineInput.split(",");
                        List<Integer> selectedLineNumbers = new ArrayList<>();
                        for (String lineSel : lineSelections) {
                            selectedLineNumbers.add(Integer.parseInt(lineSel.trim()) - 1);
                        }
                        // Pass order and selected line indices to controller
                        Order partialOrder = controller.createPartialOrder(order, selectedLineNumbers);
                        selectedOrders.put(order.getOrderId(), partialOrder);
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Invalid input: " + sel + " is not a number.");
                } catch (IllegalArgumentException e) {
                    System.err.println("Error: " + e.getMessage());
                }
            }
        }
        return selectedOrders;
    }
}