package dtoFM;

import domainFM.PlannedTrainRoute;

public class PlannedTrainRouteDTO {
    private int plannedTrainRouteId;
    private PlannedRouteDTO plannedRouteDTO;
    private TrainDTO trainDTO;

    public PlannedTrainRouteDTO (PlannedTrainRoute plannedTrainRoute) {
        this.plannedTrainRouteId = plannedTrainRoute.getPlannedTrainRouteId();
        this.plannedRouteDTO = new PlannedRouteDTO(plannedTrainRoute.getPlannedRoute());
        this.trainDTO = new TrainDTO(plannedTrainRoute.getTrain());
    }

    public int getPlannedTrainRouteId() {
        return plannedTrainRouteId;
    }

    public PlannedRouteDTO getPlannedRouteDTO() {
        return plannedRouteDTO;
    }

    public TrainDTO getTrainDTO() {
        return trainDTO;
    }

    @Override
    public String toString() {
        return "Planned route [" + plannedRouteDTO.getPlannedRouteId() + "] with train [" + trainDTO.getTrainId() + "]";
    }

}
