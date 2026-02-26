package domainFM;

import java.time.LocalDateTime;

/**
 * Represents a scheduled train journey along a route.
 *
 * @param id            Unique identifier for the schedule.
 * @param trainId       Identifier of the train.
 * @param routeId       Identifier of the route.
 * @param departureTime Planned departure time.
 * @param arrivalTime   Planned arrival time (nullable).
 */
public record ScheduleOld(int id, int trainId, int routeId, LocalDateTime departureTime, LocalDateTime arrivalTime) {}
