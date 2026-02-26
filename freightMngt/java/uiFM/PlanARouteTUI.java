package uiFM;

import controllerFM.PlanARouteController;
import dtoFM.FreightDTO;
import dtoFM.RouteStepDTO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

public class PlanARouteTUI {

    private final PlanARouteController controller;
    private final Scanner in = new Scanner(System.in);

    public PlanARouteTUI() throws SQLException, IOException {
        this.controller = new PlanARouteController();
    }

    public void run() {

        while (true) {
            System.out.println("\n=== Plan A Route ===");
            System.out.println("1) List available freight actions");
            System.out.println("2) Choose freight (by FreightId)");
            System.out.println("3) Show route steps");
            System.out.println("4) Show action timeline");
            System.out.println("5) Finish & save planned route");
            System.out.println("0) Exit");
            System.out.print("> ");

            String op = in.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> showAvailableFreights();
                    case "2" -> chooseFreight();
                    case "3" -> showRouteSteps();
                    case "4" -> showTimeline();
                    case "5" -> finish();
                    case "0" -> { return; }
                    default -> System.out.println("Unknown option.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void showAvailableFreights() {
        Map<FreightDTO, String> actions = controller.getAvailableFreightActions();

        if (actions == null || actions.isEmpty()) {
            System.out.println("No available freights.");
            return;
        }

        System.out.println("\nAvailable actions:");

        // sort by FreightId for convenience
        List<Map.Entry<FreightDTO, String>> entries = new ArrayList<>(actions.entrySet());
        entries.sort(Comparator.comparingInt(e -> e.getKey().getFreightId()));

        for (var e : entries) {
            System.out.printf("  FreightId=%d | %s%n", e.getKey().getFreightId(), e.getValue());
        }
    }

    private void chooseFreight() {
        Map<FreightDTO, String> actions = controller.getAvailableFreightActions();
        if (actions == null || actions.isEmpty()) {
            System.out.println("No available freights to choose.");
            return;
        }

        // Build lookup FreightId -> FreightDTO (since user types an id)
        Map<Integer, FreightDTO> byId = new HashMap<>();
        for (FreightDTO dto : actions.keySet()) {
            byId.put(dto.getFreightId(), dto);
        }

        System.out.print("Enter FreightId: ");
        int id = Integer.parseInt(in.nextLine().trim());

        FreightDTO chosen = byId.get(id);
        if (chosen == null) {
            System.out.println("FreightId not found in available list.");
            return;
        }

        try {
            controller.selectFreight(chosen);
            System.out.println("✔ Added next action for FreightId=" + id);
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void showRouteSteps() {
        LinkedList<RouteStepDTO> steps = controller.getRouteSteps();
        if (steps == null || steps.isEmpty()) {
            System.out.println("Route steps are empty.");
            return;
        }

        System.out.println("\nRoute steps:");
        for (int i = 0; i < steps.size(); i++) {
            RouteStepDTO s = steps.get(i);
            System.out.printf("  %d) %s%n", i + 1, s);
            // If RouteStepDTO doesn't have a good toString(), print its fields instead.
        }
    }

    private void showTimeline() {
        LinkedList<String> timeline = controller.getActionTimeLine();
        if (timeline == null || timeline.isEmpty()) {
            System.out.println("Action timeline is empty.");
            return;
        }

        System.out.println("\nAction timeline:");
        for (int i = 0; i < timeline.size(); i++) {
            System.out.printf("  %d) %s%n", i + 1, timeline.get(i));
        }
    }

    private void finish() {
        try {
            controller.planRoute();
            System.out.println("Route finished and saved to repository.");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        new PlanARouteTUI().run();
    }
}
