package domainFM;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class Schedule {
    private final int ScheduleId;
    private final int traindId;
    private final Route route;
    private final int routeId;
    private final LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    private Set<Locomotive> locomotives = new HashSet<>();
    private Set<FreightWagon> freightWagons = new HashSet<>();

    public Schedule(int ScheduleId, int routeId, Route route, LocalDateTime departureTime, LocalDateTime arrivalTime, Set<Locomotive> locomotives, Set<FreightWagon> freightWagons) {
        this.ScheduleId = ScheduleId;
        this.traindId = routeId;
        this.route = route;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.routeId = routeId;
        this.locomotives = locomotives;
    }

    public int getScheduleId() {
        return ScheduleId;
    }

    public int getRouteId() {
        return routeId;
    }

    public Route getRoute() {
        return route;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public Set<Locomotive> getLocomotives() {
        return locomotives;
    }

    public Set<FreightWagon> getFreightWagons() {
        return freightWagons;
    }

    public int getTrainId() {
        return traindId;
    }


    @Override
    public String toString() {
        return "Schedule for route [" + routeId + "] with train [" + traindId + "] at [" + departureTime + "]";
    }
}
