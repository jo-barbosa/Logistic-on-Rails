package ui;

import dto.WarehouseDTO;
import controller.SelectWarehouseController;

import java.util.List;
import java.util.Scanner;

public class SelectWarehouseUI {
    private final SelectWarehouseController controller;

    public SelectWarehouseUI() {
        this.controller = new SelectWarehouseController();
    }

    /**
     * Interactive selection.
     * @return selected warehouseId, or null if user backed out.
     */
    public String run(Scanner scanner) {
        List<WarehouseDTO> list = controller.listWarehouses();
        if (list.isEmpty()) {
            System.out.println("No warehouses available.");
            return null;
        }

        while (true) {
            System.out.println("\n=== Select a Warehouse ===");
            for (int i = 0; i < list.size(); i++) {
                WarehouseDTO w = list.get(i);
                System.out.printf("%d. %s%n", i + 1, w);
            }
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            Integer choice = readInt(scanner);
            if (choice == null) {
                System.out.println("Please enter a number.");
                continue;
            }
            if (choice == 0) return null;

            try {
                WarehouseDTO selected = controller.selectByIndex(list, choice);
                System.out.printf("Selected: %s%n", selected);
                return selected.getWarehouseId();
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private Integer readInt(Scanner scanner) {
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return null;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
