package dtoFM;

import domainFM.Schedule;

public class ScheduleDTO {
    private int scheduleId;
    private String scheduleInfo;

    public ScheduleDTO(Schedule schedule) {
        this.scheduleId = schedule.getScheduleId();
        this.scheduleInfo = schedule.toString();
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public String getScheduleInfo() {
        return scheduleInfo;
    }

    @Override
    public String toString() {
        return scheduleInfo;
    }
}
