package uiFM;

import controllerFM.AssembleAndAssignTrainToRouteController;
import domain.Pair;
import dtoFM.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

public class AssembleAndAssignTrainToRouteUI {

    private AssembleAndAssignTrainToRouteController controller;
    private final Scanner sc = new Scanner(System.in);

    public AssembleAndAssignTrainToRouteUI() throws SQLException, IOException {
        this.controller = new AssembleAndAssignTrainToRouteController();
    }

    public static void main(String[] args) {
        try {
            System.out.println("1. Plan route");
            System.out.println("2. Freight route");
                new PlanARouteTUI().run();
                new AssembleAndAssignTrainToRouteUI().run();
        } catch (Exception e) {
            System.out.println("Fatal error starting CLI:");
            e.printStackTrace();
        }
    }

    void run() {
        while (true) {
            System.out.println("\n=== Assemble & Assign Train To Route (CLI) ===");
            System.out.println("1) List available planned routes");
            System.out.println("2) Select planned route");
            System.out.println("3) List available trains");
            System.out.println("4) Select train");
            System.out.println("5) List free locomotives");
            System.out.println("6) Select locomotive");
            System.out.println("7) Show in-transit locomotives");
            System.out.println("8) Show required wagons (needs route selected)");
            System.out.println("9) Show in-transit freight wagons");
            System.out.println("10) Save planned train route");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listRoutes();
                    case "2" -> selectRoute();
                    case "3" -> listTrains();
                    case "4" -> selectTrain();
                    case "5" -> listFreeLocos();
                    case "6" -> selectLoco();
                    case "7" -> showInTransitLocos();
                    case "8" -> showRequiredWagons();
                    case "9" -> showInTransitFreightWagons();
                    case "10" -> savePlannedTrainRoute();
                    case "0" -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("\n[ERROR] " + e.getClass().getSimpleName() + ": " + e.getMessage());
                // Uncomment if you want full stack traces:
                // e.printStackTrace();
            }
        }
    }

    // ---------- MENU ACTIONS ----------

    private void listRoutes() throws SQLException {
        Map<Integer, PlannedRouteDTO> routes = controller.getAvailablePlannedRoutes();
        if (routes.isEmpty()) {
            System.out.println("(no planned routes)");
            return;
        }
        System.out.println("\nPlanned Routes:");
        routes.values().stream()
                .sorted(Comparator.comparingInt(PlannedRouteDTO::getPlannedRouteId))
                .forEach(r -> System.out.printf("  id=%d  %s%n", r.getPlannedRouteId(), safeToString(r)));
    }

    private void selectRoute() throws SQLException {
        Map<Integer, PlannedRouteDTO> routes = controller.getAvailablePlannedRoutes();
        if (routes.isEmpty()) {
            System.out.println("(no planned routes to select)");
            return;
        }
        int id = askInt("Route id to select: ");
        PlannedRouteDTO dto = routes.get(id);
        if (dto == null) {
            System.out.println("No route with id " + id);
            return;
        }
        controller.selectPlannedRoute(dto);
        System.out.println("Selected route id=" + id);
    }

    private void listTrains() throws SQLException {
        Map<Integer, TrainDTO> trains = controller.getAvailableTrains();
        if (trains.isEmpty()) {
            System.out.println("(no free trains)");
            return;
        }
        System.out.println("\nAvailable Trains:");
        trains.values().stream()
                .sorted(Comparator.comparingInt(TrainDTO::getTrainId))
                .forEach(t -> System.out.printf("  id=%d  %s%n", t.getTrainId(), safeToString(t)));
    }

    private void selectTrain() throws SQLException {
        Map<Integer, TrainDTO> trains = controller.getAvailableTrains();
        if (trains.isEmpty()) {
            System.out.println("(no trains to select)");
            return;
        }
        int id = askInt("Train id to select: ");
        TrainDTO dto = trains.get(id);
        if (dto == null) {
            System.out.println("No train with id " + id);
            return;
        }
        controller.selectTrain(dto);
        System.out.println("Selected train id=" + id);
    }

    private void listFreeLocos() {
        Map<Integer, LocomotiveDTO> locos = controller.getFreeLocomotives();
        if (locos.isEmpty()) {
            System.out.println("(no free locomotives)");
            return;
        }
        System.out.println("\nFree Locomotives:");
        locos.values().stream()
                .sorted(Comparator.comparingInt(LocomotiveDTO::getLocomotiveId))
                .forEach(l -> System.out.printf("  id=%d  %s%n", l.getLocomotiveId(), safeToString(l)));
    }

    private void selectLoco() {
        Map<Integer, LocomotiveDTO> locos = controller.getFreeLocomotives();
        if (locos.isEmpty()) {
            System.out.println("(no locomotives to select)");
            return;
        }
        int id = askInt("Locomotive id to add/select: ");
        LocomotiveDTO dto = locos.get(id);
        if (dto == null) {
            System.out.println("No locomotive with id " + id);
            return;
        }
        controller.selectLocomotive(dto);
        System.out.println("Selected locomotive id=" + id);
    }

    private void showInTransitLocos() {
        Map<LocomotiveDTO, StationDTO> map = controller.getInTransitLocomotives();
        if (map == null || map.isEmpty()) {
            System.out.println("(no in-transit locomotives)");
            return;
        }

        System.out.println("\nIn-transit locomotives:");
        map.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> e.getKey().getLocomotiveId()))
                .forEach(e -> {
                    LocomotiveDTO loco = e.getKey();
                    StationDTO station = e.getValue();
                    System.out.printf("  locoId=%d  %-30s  ->  station=%s%n",
                            loco.getLocomotiveId(),
                            safeToString(loco),
                            safeToString(station));
                });
    }

    private void showRequiredWagons() throws SQLException {
        List<Map.Entry<FreightWagonDTO, Pair<StationDTO, Double>>> map = controller.getRequiredFreightWagons();
        if (map == null || map.isEmpty()) {
            System.out.println("(no required wagons or route not selected)");
            return;
        }

        System.out.println("\nRequired Freight Wagons (sorted by distance):");
        for (var e : map) {
            FreightWagonDTO wagon = e.getKey();
            StationDTO station = e.getValue().getKey();
            double dist = e.getValue().getValue();

            System.out.printf("  WagonId: %d  Parked at: %s  Dist: %.2f  %s%n",
                    wagon.getFreightWagonId(),
                    safeToString(station),
                    dist,
                    safeToString(wagon));
        }
    }

    // ---------- HELPERS ----------

    private int askInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter an integer.");
            }
        }
    }

    private String safeToString(Object o) {
        if (o == null) return "null";
        String s = o.toString();
        return (s == null || s.isBlank()) ? o.getClass().getSimpleName() : s;
    }

    private void showInTransitFreightWagons() throws SQLException {
        Map<FreightWagonDTO, StationDTO> map = controller.getInTransitFreightWagons();
        if (map == null || map.isEmpty()) {
            System.out.println("(no in-transit freight wagons)");
            return;
        }

        System.out.println("\nIn-transit freight wagons:");
        map.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> e.getKey().getFreightWagonId()))
                .forEach(e -> {
                    FreightWagonDTO fw = e.getKey();
                    StationDTO station = e.getValue();
                    System.out.printf("  wagonId=%d  %-30s  ->  station=%s%n",
                            fw.getFreightWagonId(),
                            safeToString(fw),
                            safeToString(station));
                });
    }

    private void savePlannedTrainRoute() throws SQLException {
        controller.savePlannedTrainRoute();
    }
}
