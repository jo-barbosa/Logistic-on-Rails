package ui;

import controller.AllocateOrdersController;
import controller.TwoDTreeDataController;

import java.util.Scanner;

public class TwoDTreeDataUI {
    TwoDTreeDataController controller;


    public TwoDTreeDataUI() {

        this.controller = new TwoDTreeDataController();
    }

    public void run(Scanner scanner) {
        while (true) {
            System.out.println("Balanced 2D-Tree on Latitude/Longitude data");
            System.out.println("======================================");
            System.out.println("Node count       : " + controller.getNodeCount());
            System.out.println("Tree height      : " + controller.getKdTreeHeight());
            System.out.println("Bucket sizes (distinct): " + controller.getDistinctBucketSizes());
            System.out.println("======================================");
            System.out.println();
            System.out.println("Select an option:");
            System.out.println("0. Go back");
            System.out.print("Select an option: ");

            int choice = scanUserChoiceInt(scanner);

            switch (choice) {
                case 0:
                    System.out.println("Exiting 2D-Tree data UI...");
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.\n");
            }
        }
    }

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
