package ui;

import controller.ComputeMinimalBackboneNetworkController;

import java.util.Map;
import java.util.Scanner;


/**
 * Console-based UI for USEI12 — Minimal Backbone Network.
 * <p>
 * Provides a simple interactive menu that allows the user to:
 * <ul>
 *   <li>Compute the Minimal Backbone Network (Minimum Spanning Tree) over the rail network</li>
 *   <li>Export the computed backbone network to DOT and SVG formats (GraphViz neato)</li>
 * </ul>
 * The UI delegates all business logic to {@link ComputeMinimalBackboneNetworkController}.
 */
public class ComputeMinimalBackboneNetworkUI {

    /**
     * Controller responsible for orchestrating USEI12 operations.
     */
    private final ComputeMinimalBackboneNetworkController controller;

    /**
     * Creates the UI and initializes its controller.
     */
    public ComputeMinimalBackboneNetworkUI() {
        this.controller = new ComputeMinimalBackboneNetworkController();
    }

    /**
     * Runs the UI interaction loop.
     * <p>
     * Displays a menu and processes user input until the user chooses to exit.
     *
     * @param scanner scanner used to read user input from the console
     */
    public void run(Scanner scanner) {

        while (true) {
            System.out.println("\n=== Compute Minimal Backbone Network ===");
            System.out.println("1. Compute Minimal Backbone Network now");
            System.out.println("2. Export Minimal Backbone Network (DOT + SVG)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String input = scanner.nextLine().trim();

            try {
                int option = Integer.parseInt(input);

                switch (option) {
                    case 1:
                        computeMinimalBackboneNetwork();
                        break;
                    case 2:
                        exportMinimalBackboneNetwork();
                        break;

                    case 0:
                        return;

                    default:
                        System.out.println("Invalid selection. Choose 0 or 1.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid selection. Enter 0 or 1.");
            }
        }
    }

    /**
     * Requests computation of the minimal backbone network through the controller
     * and prints a success/failure message.
     */
    private void computeMinimalBackboneNetwork() {
        System.out.println("\nComputing minimal backbone network...");

        boolean success = controller.computeMinimalBackboneNetwork();

        if (success) {
            System.out.println("Minimal backbone network computed successfully!");
        } else {
            System.out.println("Failed to compute minimal backbone network.");
        }
    }

    /**
     * Requests export of the minimal backbone network (DOT + SVG) through the controller.
     * <p>
     * The controller/service is responsible for validating that the backbone has already
     * been computed and for handling any export errors.
     */
    private void exportMinimalBackboneNetwork() {
        controller.exportMinimalBackboneNetwork();
    }
}

