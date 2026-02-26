package controllerFM;

import domainFM.Schedule;
import dtoFM.GlobalTrafficReportDTO;
import reposFM.RailwayRepository;
import serviceFM.MultiTrainDispatchService;
import serviceFM.TrainDispatchService;

import java.util.List;

/**
 * GRASP Controller class for USLP10.
 *
 * This controller coordinates the interaction between the user interface and the MultiTrainDispatchService.
 * It handles requests related to dispatching multiple train schedules but does not contain any business logic itself.
 */
public class MultiTrainDispatchController {

    private final MultiTrainDispatchService dispatchService;

    /**
     * Constructs a MultiTrainDispatchController.
     *
     * Initializes the necessary repositories and services required for dispatching train schedules.
     * May throw exceptions if repository or service initialization fails.
     *
     * @throws Exception if initialization of repositories or services fails
     */
    public MultiTrainDispatchController() throws Exception {
        RailwayRepository repo = RailwayRepository.getInstance();
        TrainDispatchService tds = new TrainDispatchService(repo);
        this.dispatchService = new MultiTrainDispatchService(tds, repo);
    }

    /**
     * Dispatches all available train schedules.
     *
     * @return a GlobalTrafficReportDTO containing the results of dispatching all schedules
     */
    public GlobalTrafficReportDTO dispatchAll() {
        return dispatchService.dispatchAll();
    }

    /**
     * Retrieves the list of active schedules available for dispatch.
     *
     * This list can be used by the user interface to present options to the user.
     *
     * @return a list of active Schedule objects available for dispatch
     */
    public List<Schedule> getAvailableSchedules() {
        return dispatchService.getActiveSchedules();
    }

    /**
     * Dispatches only the train schedules identified by the specified list of schedule IDs.
     *
     * @param scheduleIds a list of schedule IDs to be dispatched
     * @return a GlobalTrafficReportDTO containing the results of dispatching the selected schedules
     */
    public GlobalTrafficReportDTO dispatchSelected(List<Integer> scheduleIds) {
        return dispatchService.dispatchSpecific(scheduleIds);
    }
}