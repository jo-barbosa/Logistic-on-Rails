package uiFM;

import controllerFM.TravelTimeController;
import domainFM.Station;
import dtoFM.LocomotiveWithGauge;
import dtoFM.SegmentEstimateDTO;
import dtoFM.TripEstimate;
import reposFM.LineSegmentRepository;
import reposFM.LocomotiveRepository;
import reposFM.RailLineRepository;
import reposFM.StationRepository;
import serviceFM.TravelTimeService;
import infraFM.OracleConnectionFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Properties;

import java.util.*;


public class CalculateEstimatedTravelTimeUI {

    private StationRepository stRepo;
    private RailLineRepository rlRepo;
    private LineSegmentRepository lsRepo;
    private LocomotiveRepository loRepo;
    private TravelTimeService svc;
    private TravelTimeController ctrl;

    public CalculateEstimatedTravelTimeUI() throws IOException {
        Properties p = new Properties();
        p.load(CalculateEstimatedTravelTimeUI.class.getResourceAsStream("/application.properties"));

        DataSource ds = new OracleConnectionFactory(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password")
        ).getDataSource();


        this.stRepo = new StationRepository(ds);
        this.rlRepo = new RailLineRepository(ds);
        this.lsRepo = new LineSegmentRepository(ds);
        this.loRepo = new LocomotiveRepository(ds);
        this.svc = new TravelTimeService(stRepo, rlRepo, lsRepo, loRepo);
        this.ctrl = new TravelTimeController(stRepo, loRepo, svc);
    }

    public void run(Scanner sc) {

        System.out.println("=== USLP03 — Estimate Travel Time (Direct Connection) ===\n");

        List<Station> stations = ctrl.listStations();
        if (stations.isEmpty()) {
            System.err.println("No stations found. Check database and seed data.");
            return;
        }
        List<LocomotiveWithGauge> locomotives = ctrl.listLocomotivesWithGauge();
        if (locomotives.isEmpty()) {
            System.err.println("No locomotives found. Check database and seed data.");
            return;
        }

        System.out.println("Available Stations:");
        printStations(stations);
        int idxA = promptIndex(sc, "Select Station A [1-" + stations.size() + "]: ", stations.size());
        Station a = stations.get(idxA - 1);

        System.out.println();
        System.out.println("Select Station B:");
        printStations(stations);
        int idxB;
        do {
            idxB = promptIndex(sc, "Select Station B [1-" + stations.size() + "]: ", stations.size());
            if (idxB == idxA) System.out.println("Station B must be different from Station A.");
        } while (idxB == idxA);
        Station b = stations.get(idxB - 1);

        System.out.println();
        System.out.println("Available Locomotives:");
        printLocomotives(locomotives);
        int idxL = promptIndex(sc, "Select Locomotive [1-" + locomotives.size() + "]: ", locomotives.size());
        LocomotiveWithGauge loco = locomotives.get(idxL - 1);

        System.out.println();
        System.out.printf("Calculating from '%s' to '%s' with locomotive %d '%s'...%n",
                a.name(), b.name(), loco.id(), loco.name());

        try {
            TripEstimate te = ctrl.estimateTravelTime(a.name(), b.name(), loco.id());
            printTrip(te);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.err.println("Cannot compute estimate: " + ex.getMessage());
        }

    }

    public static void main(String[] args) throws IOException {
        // Create the application instance and run it with a Scanner on System.in
        try (Scanner sc = new Scanner(System.in)) {
            CalculateEstimatedTravelTimeUI app = new CalculateEstimatedTravelTimeUI();
            app.run(sc);
        }
    }
/*    public static void main(String[] args) throws IOException {

        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("=== USLP03 — Estimated Travel Time (Direct Connection) ===\n");

            List<Station> stations = ctrl.listStations();
            if (stations.isEmpty()) {
                System.err.println("No stations found. Check database and seed data.");
                return;
            }
            List<Locomotive> locomotives = ctrl.listLocomotives();
            if (locomotives.isEmpty()) {
                System.err.println("No locomotives found. Check database and seed data.");
                return;
            }

            System.out.println("Available Stations:");
            printStations(stations);
            int idxA = promptIndex(sc, "Select Station A [1-" + stations.size() + "]: ", stations.size());
            Station a = stations.get(idxA - 1);

            System.out.println();
            System.out.println("Select Station B:");
            printStations(stations);
            int idxB;
            do {
                idxB = promptIndex(sc, "Select Station B [1-" + stations.size() + "]: ", stations.size());
                if (idxB == idxA) System.out.println("Station B must be different from Station A.");
            } while (idxB == idxA);
            Station b = stations.get(idxB - 1);

            System.out.println();
            System.out.println("Available Locomotives:");
            printLocomotives(locomotives);
            int idxL = promptIndex(sc, "Select Locomotive [1-" + locomotives.size() + "]: ", locomotives.size());
            Locomotive loco = locomotives.get(idxL - 1);

            System.out.println();
            System.out.printf("Calculating from '%s' to '%s' with locomotive %d '%s'...%n",
                    a.name(), b.name(), loco.id(), loco.name());

            try {
                TripEstimate te = ctrl.estimateTravelTime(a.name(), b.name(), loco.id());
                printTrip(te);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.err.println("Cannot compute estimate: " + ex.getMessage());
            }
        }*/
    //}

    // --- helpers ---

    private static void printStations(List<Station> stations) {
        int width = String.valueOf(stations.size()).length();
        for (int i = 0; i < stations.size(); i++) {
            Station s = stations.get(i);
            System.out.printf("%" + width + "d) %s%n", (i + 1), s.name());
        }
    }


    private static void printLocomotives(List<LocomotiveWithGauge> locos) {
        // ---- 1) Pre-compute column widths from data (two-pass approach) ----
        int idxW   = String.valueOf(locos.size()).length(); // width for the leading "n)"
        int typeW  = 0;
        int idW    = 0;
        int nameW  = 0;
        int gaugeW = 0;
        int capW   = 0;


        // Build once so we don't recompute strings in the print loop
        record Row(String type, String idStr, String name, String gaugeStr, String capStr) {}
        List<Row> rows = new java.util.ArrayList<>(locos.size());

        for (LocomotiveWithGauge l : locos) {
            String type   = l.electric() ? "Electric" : "Diesel";
            String idStr  = String.valueOf(l.id());
            String name   = l.name();
            String gauge  = "gauge=%d mm (%s)".formatted(l.gaugeWidthMm(), l.gaugeName());
            String cap    = "cap=%.1f km/h".formatted(l.locoCapKmH());

            rows.add(new Row(type, idStr, name, gauge, cap));

            typeW  = Math.max(typeW,  type.length());
            idW    = Math.max(idW,    idStr.length());
            nameW  = Math.max(nameW,  name.length());
            gaugeW = Math.max(gaugeW, gauge.length());
            capW   = Math.max(capW,   cap.length());
        }

        // ---- 2) Print with aligned widths ----
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int n = i + 1;
            // Example output: " 1) Electric | id=5621 | Inês                 | gauge=1668 mm (Iberian gauge) | cap=70.0 km/h"
            System.out.printf(
                    "%" + idxW + "d) %-" + typeW + "s | id=%-" + idW + "s | %-" + nameW + "s | %-" + gaugeW + "s | %"
                            + capW + "s%n",
                    n, r.type, r.idStr, r.name, r.gaugeStr, r.capStr
            );
        }

    }


    private static int promptIndex(Scanner sc, String prompt, int max) {
        while (true) {
            System.out.print(prompt);
            String token = sc.nextLine().trim();
            try {
                int idx = Integer.parseInt(token);
                if (idx >= 1 && idx <= max) return idx;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid selection. Please enter a number between 1 and " + max + ".");
        }
    }

    private static void printTrip(TripEstimate te) {
        System.out.println("\n=== Result ===");
        System.out.printf("Line: %s%n", te.lineName());
        System.out.println("Segments (travel order):");
        System.out.println("Seq | Electrified | Length(m) | SegLimit(km/h) | LocoCap(km/h) | Applied(km/h) | Time(s)");
        te.segments().stream()
                .sorted(Comparator.comparingInt(SegmentEstimateDTO::seqNo))
                .forEach(s -> System.out.printf(
                        "%3d | %11s | %9.0f | %14d | %13.1f | %12.1f | %7.1f%n",
                        s.seqNo(), s.electrified() ? "YES" : "NO",
                        s.lengthM(), s.segmentLimitKmH(), s.locoCapKmH(), s.appliedSpeedKmH(), s.timeSec()
                ));
        System.out.printf("%nTotal length: %.1f km%n", te.totalLengthM() / 1000d);
        System.out.printf("Total time:   %.1f min%n", te.totalTimeSec() / 60d);
        System.out.printf("Avg speed:    %.1f km/h%n", te.averageSpeedKmH());
    }


}