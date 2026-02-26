package ui;

import controller.DispatchController;
import controller.SelectWarehouseController;

import java.util.Scanner;

/**
 * User interface for dispatching orders in the WMS system.
 */
public class DispatchUI {
    DispatchController controller;
    SelectWarehouseController selectWarehouseController;

    /**
     * Constructs a new DispatchUI, initializing the dispatch and select warehouse controllers.
     */
    public DispatchUI(){
        this.controller = new DispatchController();
        this.selectWarehouseController = new SelectWarehouseController();
    }

    /**
     * Runs the dispatch user story, prompting the user to select and dispatch an order.
     * @param scanner the scanner for reading user input
     */
    public void run(Scanner scanner){
        System.out.println("Running User Story: Dispatch\n");
        System.out.printf("What Order would you like to dispatch?\n");
        String orderId = userSelectOrder(scanner);
        if(orderId == null){
            return;
        }
        System.out.printf("Dispatching Order ID: %s...%n", orderId);
        try {
            controller.dispatchOrder(orderId);
            System.out.printf("Order ID: %s dispatched successfully.%n%n", orderId);
        }catch (Exception e){
            System.out.println("Error: " + e.getMessage());
        }

    }

    /**
     * Prompts the user to select an order from the list of ready orders and confirms the dispatch.
     * @param scanner the scanner for user input
     * @return the selected order ID, or null if cancelled
     */
    private String userSelectOrder(Scanner scanner) {
        var orders = controller.getListOfOrdersIdsReadyForDispatch();
        if(orders.isEmpty()) {
            System.out.println("No orders are ready for dispatch.");
            return null;
        }
        System.out.println("Orders Ready for Dispatch:\n");
        for(int i = 0; i < orders.size(); i++){
            System.out.printf("%d. Order ID: %s%n", i + 1, orders.get(i));
        }
        System.out.printf("0. Cancel operation%n");
        System.out.print("Select an order by number: ");
        int choice = scanUserChoiceInt(scanner);
        if(choice == 0){
            System.out.println("Operation cancelled by user.");
            return null;
        }
        while(choice < 0 || choice > orders.size()){
            System.out.print("Invalid choice. Please select a valid order number: ");
            choice = scanUserChoiceInt(scanner);
            if(choice == 0){
                System.out.println("Operation cancelled by user.");
                return null;
            }
        }
        //show choice for confirmation
        System.out.printf("You have selected Order ID: %s%n", orders.get(choice - 1));
        //ask for confirmation
        System.out.print("Confirm dispatch? (Y/N): ");
        String confirmation = scanner.nextLine().trim().toUpperCase();
        while (!confirmation.equals("Y") && !confirmation.equals("N")) {
            System.out.print("Invalid input. Please enter 'Y' to confirm or 'N' to cancel: ");
            confirmation = scanner.nextLine().trim().toUpperCase();
        }
        if (confirmation.equals("Y")) {
            System.out.printf("Order ID: %s has been dispatched.%n%n", orders.get(choice - 1));
            return orders.get(choice - 1);
        } else {
            System.out.println("Dispatch cancelled by user.");
            return null;
        }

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
