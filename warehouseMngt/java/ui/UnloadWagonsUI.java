package ui;

import controller.UnloadWagonsController;

import java.util.List;
import java.util.Scanner;

/**
 * User interface for unloading wagons in the WMS system.
 */
public class UnloadWagonsUI {
    UnloadWagonsController controller;

    /**
     * Constructs a new UnloadWagonsUI with the unload wagons controller.
     */
    public UnloadWagonsUI(){
        this.controller = new UnloadWagonsController();
    }

    /**
     * Runs the unload wagons user story, allowing the user to select a warehouse and unload wagons.
     * @param scanner the scanner for user input
     */
    public void run(Scanner scanner) {
        System.out.println("Running User Story: Unload Wagons\n");
        String selectedWarehouseId = chooseWarehouse(scanner);
        if (selectedWarehouseId == null) {
            // User cancelled or no warehouses
            return;
        }
        if (!setWarehouse(selectedWarehouseId)) {
            // Error setting warehouse
            return;
        }
        try {
            if(controller.unloadWagons()) {
                System.out.println("Unload completed successfully.\n");
            }else {
                System.out.printf("Sorry, there were no boxes to unload.%n%n");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Prompts the user to select a warehouse from the available list.
     * @param scanner the scanner for user input
     * @return the selected warehouse ID, or null if cancelled
     */
    private String chooseWarehouse(Scanner scanner) {
        List<String> warehouseIds = controller.getWarehouseIds();
        if (warehouseIds.isEmpty()) {
            System.out.println("No warehouses available. Cannot proceed with unloading.");
            return null;
        }
        System.out.println("Available Warehouses:");
        int idex = 0;
        for (var warehouseId : warehouseIds) {
            System.out.printf("%d. %s%n", idex + 1, warehouseId);
        }
        System.out.printf("0. Cancel operation%n");
        System.out.print("Select a warehouse by number: ");
        int choice = scanUserChoiceInt(scanner);
        if (choice == 0) {
            System.out.println("Operation cancelled by user.");
            return null;
        }
        while (choice < 1 || choice > warehouseIds.size()) {
            System.out.print("Invalid choice. Please select a valid warehouse number: ");
            choice = scanUserChoiceInt(scanner);
            if (choice == 0) {
                System.out.println("Operation cancelled by user.");
                return null;
            }
        }
        System.out.printf("You have selected Warehouse: %s%n", warehouseIds.get(choice - 1));
        System.out.printf("Confirm selection? (Y/N): ");
        String confirmation = scanner.nextLine().trim().toUpperCase();
        while (!confirmation.equals("Y") && !confirmation.equals("N")) {
            System.out.print("Invalid input. Please enter 'Y' to confirm or 'N' to cancel: ");
            confirmation = scanner.nextLine().trim().toUpperCase();
        }
        if (confirmation.equals("Y")) {
            System.out.printf("Unloading wagons at Warehouse: %s%n%n", warehouseIds.get(choice - 1));
        } else {
            System.out.println("Selection cancelled by user.");
            return null;
        }
        return warehouseIds.get(choice - 1);
    }

    /**
     * Sets the selected warehouse in the controller.
     * @param warehouseId the ID of the warehouse to set
     * @return true if successful, false otherwise
     */
    private boolean setWarehouse(String warehouseId) {
        try{
            controller.setWarehouse(warehouseId);
            System.out.printf("Selected Warehouse: %s%n%n", warehouseId);
            return true;
        } catch(IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
            return false;
        }catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Main method to run the UnloadWagonsUI.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        UnloadWagonsUI ui = new UnloadWagonsUI();
        Scanner scanner = new Scanner(System.in);
        ui.run(scanner);
        scanner.close();
    }

    /**
     * Scans an integer choice from the user, handling invalid inputs.
     * @param scanner the scanner for user input
     * @return the integer choice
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

}
