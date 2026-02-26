package uiFM;

import controllerFM.SchedulerController;
import dtoFM.CrossingOperationDTO;
import dtoFM.ScheduledTripDTO;
import dtoFM.SegmentEstimateDTO;
import reposFM.*;
import serviceFM.SchedulerServiceOld;
import serviceFM.TravelTimeService;
import infraFM.OracleConnectionFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;

/**
 * Console UI for USLP07, using SchedulerController.
 */
public class SchedulerConsoleUIOld {
    private final SchedulerController controller;
    private final reposFM.StationRepository stationRepo;

    public SchedulerConsoleUIOld(SchedulerController controller, reposFM.StationRepository stationRepo) {
        this.controller = controller;
        this.stationRepo = stationRepo;
    }

    public void run() {
        controller.loadScheduledTrips();
        List<String> summaries = controller.getTripSummaries();

        System.out.println("\n=== Train Dispatch Scheduler ===");
        // Handle case where there are no scheduled trips
        if (summaries == null || summaries.isEmpty()) {
            System.out.println("No scheduled trips available.");
            return;
        }

        for (int i = 0; i < summaries.size(); i++) {
            System.out.printf("[%d] %s\n", i + 1, summaries.get(i));
        }

        Scanner scanner = new Scanner(System.in);
        int idx = -1;

        // Ask the user for a selection and validate input robustly
        while (true) {
            System.out.print("\nSelect a train to view details (number), or 0 to exit: ");

            if (!scanner.hasNext()) {
                System.out.println("No input available. Exiting.");
                return;
            }

            if (!scanner.hasNextInt()) {
                System.out.println("Please enter a valid number.");
                scanner.next(); // consume the invalid token
                continue;
            }

            int input = scanner.nextInt();
            if (input == 0) {
                System.out.println("Exiting.");
                return;
            }

            idx = input - 1;
            if (idx < 0 || idx >= summaries.size()) {
                System.out.println("Invalid selection. Try again.");
                continue;
            }

            break;
        }

        try {
            ScheduledTripDTO trip = controller.getTripByIndex(idx);
            showTripDetails(trip);
        } catch (IndexOutOfBoundsException e) {
            // Shouldn't happen because we validated the index, but handle defensively
            System.out.println("Invalid selection.");
        }
    }

    private void showTripDetails(ScheduledTripDTO trip) {
        System.out.println("\n=== Trip Details ===");
        System.out.printf("Train: %s\n", trip.scheduleOld().trainId());
        System.out.printf("Route: %d\n", trip.scheduleOld().routeId());
        System.out.printf("Departure: %s\n", trip.scheduleOld().departureTime());
        System.out.println("\nSegments:");
        double cumulativeTime = 0;
        for (SegmentEstimateDTO seg : trip.segmentEstimates()) {
            cumulativeTime += seg.timeSec();
            System.out.printf("  Segment #%d | Length: %.0f m | Speed: %.1f km/h | Time: %.1f min | Electrified: %s\n",
                    seg.seqNo(), seg.lengthM(), seg.appliedSpeedKmH(), seg.timeSec() / 60.0, seg.electrified());
        }
        System.out.printf("\nTotal estimated time: %.1f min\n", cumulativeTime / 60.0);

        // Print passage times if available
        if (trip.passageTimes() != null && !trip.passageTimes().isEmpty()) {
            System.out.println("\nPassage times (per segment):");
            for (var p : trip.passageTimes()) {
                String startNodeName = "(unknown)";
                String endNodeName = "(unknown)";
                if (stationRepo != null) {
                    if (p.startNodeId() > 0) {
                        var sn = stationRepo.findById(p.startNodeId());
                        if (sn != null) startNodeName = sn.name();
                    }
                    if (p.endNodeId() > 0) {
                        var en = stationRepo.findById(p.endNodeId());
                        if (en != null) endNodeName = en.name();
                    }
                }
                System.out.printf("  LineSegment %d (seq %d) | %s -> %s | start: %s | arrival: %s | stopAtNode: %s\n",
                        p.lineSegmentId(), p.seqNo(), startNodeName, endNodeName, p.startTime(), p.arrivalTime(), p.stopAtNode());
            }
        }

        if (!trip.crossings().isEmpty()) {
            System.out.println("\nRequired Crossings:");
            for (CrossingOperationDTO cross : trip.crossings()) {
                String stationName = "(unknown)";
                if (cross.stationId() > 0 && stationRepo != null) {
                    var st = stationRepo.findById(cross.stationId());
                    if (st != null) stationName = st.name();
                }
                System.out.printf("  At station %s (id %d), segment %d, time %s: Wait for train %d (%s)\n",
                        stationName, cross.stationId(), cross.segmentId(), cross.estimatedTime(), cross.conflictingTrainId(), cross.reason());
            }
        } else {
            System.out.println("\nNo crossings required for this trip.");
        }
    }


    public static void main(String[] args) {
        try {
             // Load database properties
             Properties p = new Properties();
             p.load(SchedulerConsoleUIOld.class.getResourceAsStream("/application.properties"));

             // Initialize DataSource using OracleConnectionFactory
             DataSource dataSource = new OracleConnectionFactory(
                     p.getProperty("db.url"),
                     p.getProperty("db.user"),
                     p.getProperty("db.password")
             ).getDataSource();

             // Initialize repositories
             LineSegmentRepository lineSegmentRepo = new LineSegmentRepository(dataSource);
             LocomotiveRepository locoRepo = new LocomotiveRepository(dataSource);
             StationRepository stationRepo = new StationRepository(dataSource);
             RailLineRepository railLineRepo = new RailLineRepository(dataSource);
             ScheduleRepository scheduleRepo = new ScheduleRepository(dataSource);
             RouteRepository routeRepo = new RouteRepository(dataSource);
             TrainRepository trainRepo = new TrainRepository(dataSource);
             TrainLocomotiveRepository trainLocoRepo = new TrainLocomotiveRepository(dataSource);
             TrainFreightRepository trainFreightRepo = new TrainFreightRepository(dataSource);
             FreightWagonRepository freightWagonRepo = new FreightWagonRepository(dataSource);
             WagonRepository wagonRepo = new WagonRepository(dataSource);
             WagonModelRepository wagonModelRepo = new WagonModelRepository(dataSource);

             // Initialize services
             TravelTimeService travelTimeService = new TravelTimeService(
                     stationRepo,
                     railLineRepo,
                     lineSegmentRepo,
                     locoRepo
             );

             RouteSegmentRepository routeSegmentRepo = new RouteSegmentRepository(dataSource);

             SchedulerServiceOld schedulerServiceOld = new SchedulerServiceOld(
                     scheduleRepo,
                     routeRepo,
                     routeSegmentRepo, // <-- add this!
                     trainRepo,
                     trainLocoRepo,
                     trainFreightRepo,
                     freightWagonRepo,
                     wagonRepo,
                     wagonModelRepo,
                     travelTimeService
             );

             // Initialize controller and UI
             SchedulerController controller = new SchedulerController(schedulerServiceOld);
             SchedulerConsoleUIOld ui = new SchedulerConsoleUIOld(controller, stationRepo);

             // Run the UI on demand
             ui.run();
        } catch (IOException e) {
            System.err.println("Failed to load application properties: " + e.getMessage());
            e.printStackTrace(System.err);
        } catch (Exception e) {
            System.err.println("Failed to initialize scheduler UI: " + e.getMessage());
            e.printStackTrace(System.err);
         }
     }



}