package uiFM;

import controllerFM.MultiTrainDispatchController;
import domainFM.Schedule;
import dtoFM.GlobalTrafficReportDTO;
import dtoFM.SimulatedTripDTO;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * User Interface for the Multi-Train Dispatch feature (USLP10).
 * <p>
 * This UI allows the user to dispatch train schedules either by dispatching all active schedules at once
 * or by selecting specific schedules to dispatch. It interacts with the MultiTrainDispatchController to
 * perform dispatch operations and displays detailed traffic reports for the dispatched trains.
 * <p>
 * The UI supports two modes:
 * <ul>
 *     <li><b>Dispatch All:</b> Automatically dispatches all active schedules.</li>
 *     <li><b>Dispatch Selected:</b> Allows the user to input specific schedule IDs to dispatch.</li>
 * </ul>
 */
public class MultiTrainDispatchUI implements Runnable {

    private final MultiTrainDispatchController controller;
    private final Scanner sc;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public MultiTrainDispatchUI() {
        this.sc = new Scanner(System.in);
        try {
            this.controller = new MultiTrainDispatchController();
        } catch (Exception e) {
            throw new RuntimeException("Error: " + e.getMessage(), e);
        }
    }

    /**
     * Runs the main UI loop, presenting options to the user for dispatching schedules.
     * The user can choose to dispatch all active schedules, selected schedules, or exit the UI.
     */
    @Override
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n========================================");
            System.out.println("        MULTI-TRAIN DISPATCH (USLP10)    ");
            System.out.println("========================================");
            System.out.println("1. Dispatch ALL active schedules");
            System.out.println("2. Dispatch SELECTED schedules");
            System.out.println("0. Back / Exit");
            System.out.print("Option: ");
            String input = sc.nextLine().trim();

            switch (input) {
                case "1" -> dispatchAllSchedules();
                case "2" -> dispatchSelectedSchedules();
                case "0" -> running = false;
                default -> System.out.println("Invalid.");
            }
        }
    }

    /**
     * Dispatches all active schedules by invoking the controller and displays the resulting global traffic report.
     * Handles and reports any exceptions that occur during the dispatch process.
     */
    private void dispatchAllSchedules() {
        try {
            System.out.println("\nDispatching ALL active schedules...");
            GlobalTrafficReportDTO report = controller.dispatchAll();
            displayGlobalReport(report);
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    /**
     * Allows the user to select specific schedules to dispatch by entering their IDs.
     * Displays available schedules, parses user input, dispatches selected schedules,
     * and shows the resulting global traffic report.
     * Handles invalid input formats and other exceptions gracefully.
     */
    private void dispatchSelectedSchedules() {
        List<Schedule> available = controller.getAvailableSchedules();
        if (available.isEmpty()) {
            System.out.println("No active schedules available.");
            return;
        }

        System.out.println("\n--- Available Schedules ---");
        for (Schedule s : available) {
            System.out.printf("ID: %-5d | Train: %-5d | Route: %-5d | Departs: %s\n",
                    s.getScheduleId(), s.getTrainId(), s.getRouteId(), s.getDepartureTime());
        }

        System.out.println("\nEnter Schedule IDs to dispatch (comma separated, e.g., 1001, 5421):");
        System.out.print("> ");
        String line = sc.nextLine().trim();

        if (line.isEmpty()) return;

        List<Integer> idsToDispatch = new ArrayList<>();
        try {
            String[] parts = line.split(",");
            for (String part : parts) {
                idsToDispatch.add(Integer.parseInt(part.trim()));
            }

            System.out.println("\nDispatching SELECTED schedules (" + idsToDispatch.size() + ")...");
            GlobalTrafficReportDTO report = controller.dispatchSelected(idsToDispatch);
            displayGlobalReport(report);

        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid format. Please enter numbers separated by commas.");
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    /**
     * Displays a detailed global traffic control report based on the provided report data.
     * It prints information about each simulated trip, including delays, statuses, and conflict information.
     *
     * @param report The global traffic report DTO containing simulation results.
     */
    private void displayGlobalReport(GlobalTrafficReportDTO report) {
        System.out.println("===========================================================================================");
        System.out.println("                                GLOBAL TRAFFIC CONTROL REPORT                              ");
        System.out.println("===========================================================================================");

        if (report.getSimulatedTrips().isEmpty()) {
            System.out.println("No trips simulated.");
            return;
        }

        for (SimulatedTripDTO trip : report.getSimulatedTrips()) {
            int trainId = trip.schedule().getTrainId();
            Duration totalDelay = report.getDelayForTrain(trainId);
            String headerStatus = totalDelay.isZero() ? "ON TIME" : "DELAYED +" + totalDelay.toMinutes() + " min";

            System.out.printf("\nTrain ID: %-5d | Final Status: %s\n", trainId, headerStatus);
            System.out.println("-------------------------------------------------------------------------------------------");

            System.out.printf("%-4s | %-6s | %-12s | %-12s | %-8s | %-18s | %s\n",
                    "Seq", "Line", "Start", "End", "Delay", "Status", "Info");
            System.out.println("-----+--------+--------------+--------------+----------+--------------------+----------------");

            trip.timelineSteps().forEach(step -> {
                String delayStr = (step.accumulatedDelay() != null && !step.accumulatedDelay().isZero())
                        ? "+" + step.accumulatedDelay().toMinutes() + "m" : "-";
                String info = (step.conflictInfo() != null) ? step.conflictInfo() : "";

                System.out.printf(" %-3d | Ln %-3d | %-12s | %-12s | %-8s | %-18s | %s\n",
                        step.sequenceId(),
                        step.lineId(),
                        step.departureTime().format(formatter),
                        step.arrivalTime().format(formatter),
                        delayStr,
                        step.getStatus(),
                        info
                );
            });
        }
        System.out.println("\n===========================================================================================\n");
    }
}