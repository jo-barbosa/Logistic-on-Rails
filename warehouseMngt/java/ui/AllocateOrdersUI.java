package ui;

import dto.AllocationFragmentDTO;
import dto.LineEligibilityDTO;
import controller.AllocateOrdersController;
import domain.AllocationMode;

import java.util.*;

/**
 * Console UI for the "Allocate Orders" user story.
 * <p>
 * Allows an operator to:
 * <ul>
 *   <li>Review and change per-order allocation modes</li>
 *   <li>Execute allocation</li>
 *   <li>Display allocation and eligibility results</li>
 * </ul>
 * The UI is menu-driven and uses a blocking {@link Scanner} for input.
 */
public class AllocateOrdersUI {

    /** Backing controller that coordinates the allocation use case. */
    AllocateOrdersController controller;

    /**
     * Creates the UI bound to a specific warehouse context.
     *
     * @param warehouseId the warehouse identifier used by the controller to resolve data
     * @throws IllegalArgumentException if the warehouse id is invalid in the repository
     */
    public AllocateOrdersUI(String warehouseId) {

        this.controller = new AllocateOrdersController(warehouseId);
    }

    /**
     * Runs the main UI loop.
     * <p>
     * Presents a menu to change modes, allocate, or exit. The loop ends when the
     * user selects option {@code 0}.
     * </p>
     *
     * @param scanner input source for user interaction; must not be {@code null}
     */
    public void run(Scanner scanner) {
        while (true) {
            System.out.println("Running User Story: Allocate Orders\n");
            System.out.println("1. Change allocation modes");
            System.out.println("2. Allocate now");
            System.out.println("0. Back");
            System.out.print("Select an option: ");

            int choice = scanUserChoiceInt(scanner);

            switch (choice) {
                case 0:
                    System.out.println("Exiting allocation UI...");
                    return;

                case 1:
                    userChooseOrderMode(scanner);
                    break;

                case 2:
                    try {
                        boolean ok = controller.allocate();
                        if (ok) {
                            System.out.println("Allocation completed successfully.\n");

                            userChooseResultDisplay(scanner);
                        } else {
                            System.out.println("Allocation finished with no results.");
                        }
                    } catch (Exception e) {
                        System.out.println("Error during allocation: " + e.getMessage());
                    }
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.\n");
            }
        }
    }


    /**
     * Lets the user choose how to display the latest allocation outcome.
     * <p>
     * Options:
     * <ul>
     *   <li>Allocation result (per allocation fragment)</li>
     *   <li>Eligibility result (per order line)</li>
     * </ul>
     * Returns to the previous menu on {@code 0}.
     * </p>
     *
     * @param scanner input source for user interaction
     */
    private void userChooseResultDisplay(Scanner scanner) {
        while (true) {
            System.out.println();
            System.out.println("Pick one of the following options to display, 0 to return.");
            System.out.println("1. Per Allocation result");
            System.out.println("2. Per OrderLine eligibility");
            System.out.println("0. Back");
            System.out.print("Select an option: ");

            int choice = scanUserChoiceInt(scanner);

            switch (choice) {
                case 0:
                    System.out.println("Returning...");
                    return;

                case 1: {
                    LinkedList<AllocationFragmentDTO> list = controller.displayAllocation();
                    if (list == null || list.isEmpty()) {
                        System.out.println("No allocation data to display, warehouse might be empty. \n");
                    } else {
                        System.out.println("[ALLOCATION RESULT]");
                        list.forEach(System.out::println);
                    }
                    break;
                }

                case 2: {
                    LinkedList<LineEligibilityDTO> list = controller.displayEligibility();
                    if (list == null || list.isEmpty()) {
                        System.out.println("No allocation data to display, warehouse might be empty. \n");
                    } else {
                        System.out.println("[ELIGIBILITY RESULT]");
                        list.forEach(System.out::println);
                    }
                    break;
                }

                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }

            System.out.println();
            System.out.print("Choose another option, or 0 to go back: ");
        }

    }

    /**
     * Menu to review and change the allocation mode for each order.
     * <p>
     * Lists orders with their current {@link AllocationMode}. The user selects an
     * order and picks a new mode. Changes are applied immediately in the controller.
     * Select {@code 0} to finish and return.
     * </p>
     *
     * @param scanner input source for user interaction
     */
    private void userChooseOrderMode(Scanner scanner) {
        Map<String, AllocationMode> modeByOrderId = controller.getModeByOrderIdMap();
        if (modeByOrderId == null || modeByOrderId.isEmpty()) {
            System.out.println("No orders to configure.");
            return;
        }

        List<String> orderIds = new ArrayList<>(modeByOrderId.keySet());

        while (true) {
            System.out.println();
            System.out.println("Choose an order to change allocation mode (0 = Save & Allocate)");

            for (int i = 0; i < orderIds.size(); i++) {
                String id = orderIds.get(i);
                AllocationMode mode = modeByOrderId.get(id);
                System.out.printf("%d. %s | %s%n", i + 1, id, mode);
            }
            System.out.printf("0. Save modes\n");
            System.out.println("Your choice: ");

            int orderChoice = scanUserChoiceInt(scanner);
            if (orderChoice == 0) {
                System.out.println("Changes validated.");

                return;
            }
            if (orderChoice < 0 || orderChoice > orderIds.size()) {
                System.out.println("Invalid order choice. Please try again.");
                continue;
            }

            String selectedOrderId = orderIds.get(orderChoice - 1);
            AllocationMode current = modeByOrderId.get(selectedOrderId);
            System.out.printf("Selected: %s (current mode: %s)%n", selectedOrderId, current);

            String[] modes = controller.getAllocationModes();

            displayModes(modes);
            int modeChoice;
            while (true) {
                modeChoice = scanUserChoiceInt(scanner);
                if (modeChoice >= 0 && modeChoice < modes.length) break;
                System.out.print("Invalid choice. Please select a valid allocation mode number: \n");
                displayModes(modes);
            }

            AllocationMode newMode = AllocationMode.fromLabel(modes[modeChoice]);

            controller.changeMode(selectedOrderId, newMode);
            System.out.printf("Mode for %s set to %s.%n", selectedOrderId, newMode);
        }
    }

    /**
     * Entry point for running the UI standalone for testing purposes.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        AllocateOrdersUI ui = new AllocateOrdersUI("111");
        Scanner scanner = new Scanner(System.in);
        ui.run(scanner);
        scanner.close();
    }

    /**
     * Reads an integer choice from the user, re-prompting until a valid number is entered.
     *
     * @param scanner input source
     * @return the parsed integer choice
     */
    private static int scanUserChoiceInt(Scanner scanner) {
        while (true) {
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                System.out.println();
                return choice;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }

    /**
     * Prints the list of available allocation mode labels with their numeric indices.
     *
     * @param modes array of human-readable allocation mode labels
     */
    private void displayModes(String[] modes) {
        for (int i = 0; i < modes.length; i++) {
            System.out.printf("%d. %s%n", i, modes[i]);
        }
    }

}
