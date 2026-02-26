package ui;

import dto.BayDTO;
import dto.BoxDTO;
import controller.RelocateBoxesController;

import java.util.Scanner;

/**
 * User interface for relocating boxes in the WMS system.
 */
public class RelocateBoxesUI {
    RelocateBoxesController controller;

    /**
     * Constructs a new RelocateBoxesUI with the relocate boxes controller.
     */
    public RelocateBoxesUI(){
        this.controller = new RelocateBoxesController();
    }

    /**
     * Runs the relocate box user story, allowing the user to select a box and target bay for relocation.
     * @param scanner the scanner for user input
     */
    public void run(Scanner scanner){
        System.out.println("Running User Story: Relocate Box\n");
        BoxDTO box = userSelectBox(scanner);
        if(box == null){
            System.out.println("No box selected. Exiting relocation process.");
            return;
        }
        System.out.printf("Selected Box ID: %s, SKU: %s, Quantity: %d, Warehouse: %s, Aisle: %s, Bay: %s%n",
                box.getBoxId(), box.getSku(), box.getQuantity(),
                box.getWarehouseId(), box.getAisleId(), box.getBayId());
        BayDTO targetBay = userSelectTargetBay(scanner, box);
        if(targetBay == null){
            System.out.println("No target bay selected. Exiting relocation process.");
            return;
        }
        try{
            boolean success = controller.relocateBox(box, targetBay);
            if(success){
                System.out.printf("Box %s successfully relocated to Bay %s in Aisle %s of Warehouse %s.%n",
                        box.getBoxId(), targetBay.getBayId(), targetBay.getAisleId(), targetBay.getWarehouseId());
            } else {
                System.out.printf("Failed to relocate Box %s to Bay %s.%n", box.getBoxId(), targetBay.getBayId());
            }
        } catch(IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }

    }

    /**
     * Prompts the user to select a target bay for the given box.
     * @param scanner the scanner for user input
     * @param box the box to relocate
     * @return the selected target bay, or null if cancelled
     */
    private BayDTO userSelectTargetBay(Scanner scanner, BoxDTO box) {
        System.out.println("Available Target Bays for Relocation:");
        var bays = controller.getAvailableTargetBays(box);
        if (bays.isEmpty()) {
            System.out.println("No available bays for relocation.");
            return null;
        }
        for (int i = 0; i < bays.size(); i++) {
            BayDTO bay = bays.get(i);
            System.out.printf("%d. Bay ID: %s, Aisle: %s, Warehouse: %s, Capacity: %d/%d%n",
                    i + 1, bay.getBayId(), bay.getAisleId(),
                    bay.getWarehouseId(), bay.getCapacity(), bay.getCurrentLoad());
        }
        System.out.printf("0. Cancel operation%n");
        System.out.print("Select a target bay by number: ");
        int choice = scanUserChoiceInt(scanner, bays.size());
        if (choice == 0) {
            System.out.println("Operation cancelled by user.");
            return null;
        }
        BayDTO selectedBay = bays.get(choice - 1);
        System.out.printf("Selected Target Bay ID: %s, Aisle: %s, Warehouse: %s%n",
                selectedBay.getBayId(), selectedBay.getAisleId(), selectedBay.getWarehouseId());
        System.out.printf("Confirm relocation to this bay? (Y/N): ");
        String confirmation = scanner.nextLine().trim().toUpperCase();
        while (!confirmation.equals("Y") && !confirmation.equals("N")) {
            System.out.print("Invalid input. Please enter 'Y' to confirm or 'N' to cancel: ");
            confirmation = scanner.nextLine().trim().toUpperCase();
        }
        if (confirmation.equals("Y")) {
            System.out.printf("Relocation to Bay ID: %s confirmed.%n", selectedBay.getBayId());
        } else {
            System.out.println("Relocation cancelled by user.");
            return null;
        }
        return selectedBay;

    }

    /**
     * Prompts the user to select a box for relocation.
     * @param scanner the scanner for user input
     * @return the selected box, or null if cancelled
     */
    private BoxDTO userSelectBox(Scanner scanner) {
        System.out.println("Available Boxes:");
        var boxes = controller.getAllBoxes();
        if (boxes.isEmpty()) {
            System.out.println("No boxes available for relocation.");
            return null;
        }
        for (int i = 0; i < boxes.size(); i++) {
            BoxDTO box = boxes.get(i);
            System.out.printf("%d. Box ID: %s, SKU: %s, Quantity: %d, Warehouse: %s, Aisle: %s, Bay: %s%n",
                    i + 1, box.getBoxId(), box.getSku(), box.getQuantity(),
                    box.getWarehouseId(), box.getAisleId(), box.getBayId());
        }
        System.out.printf("0. Cancel operation%n");
        System.out.print("Select a box by number: ");
        int choice = scanUserChoiceInt(scanner, boxes.size());
        if (choice == 0) {
            System.out.println("Operation cancelled by user.");
            return null;
        }
        return boxes.get(choice - 1);
    }

    /**
     * Scans an integer choice from the user within the specified range, handling invalid inputs.
     * @param scanner the scanner for user input
     * @param maxOption the maximum valid option
     * @return the integer choice
     */
    private int scanUserChoiceInt(Scanner scanner, int maxOption) {
        int choice;
        while (true) {
            try {
                choice = Integer.parseInt(scanner.nextLine());
                if (choice >= 0 && choice <= maxOption) {
                    break;
                } else {
                    System.out.print("Invalid choice. Please select a valid number: ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
        return choice;
    }

}
