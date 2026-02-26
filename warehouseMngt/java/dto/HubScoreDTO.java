package dto;

public class HubScoreDTO {
    private String stationId;
    private String stationName;
    private int degree;
    private double strength;
    private double closeness;
    private double betweenness;
    private double normalizedStrength;
    private double normalizedCloseness;
    private double normalizedBetweenness;
    private double hubScore;

    public HubScoreDTO(String stationId, String stationName, int degree, double strength,
                       double closeness, double betweenness, double normalizedStrength,
                       double normalizedCloseness, double normalizedBetweenness, double hubScore) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.degree = degree;
        this.strength = strength;
        this.closeness = closeness;
        this.betweenness = betweenness;
        this.normalizedStrength = normalizedStrength;
        this.normalizedCloseness = normalizedCloseness;
        this.normalizedBetweenness = normalizedBetweenness;
        this.hubScore = hubScore;
    }

    public String getStationId() { return stationId; }
    public String getStationName() { return stationName; }
    public double getHubScore() { return hubScore; }
    public int getDegree() { return degree; }
    public double getStrength() { return strength; }
    public double getCloseness() { return closeness; }
    public double getBetweenness() { return betweenness; }
    public double getNormalizedStrength() { return normalizedStrength; }
    public double getNormalizedCloseness() { return normalizedCloseness; }
    public double getNormalizedBetweenness() { return normalizedBetweenness; }

    /**
     * Returns a formatted string ready for console output (conforming to USEI13 specs).
     */
    @Override
    public String toString() {
        return String.format("| %-6s | %-20s | %4d | %18.4f | %18.4f | %18.4f | %8.4f |",
                stationId,
                (stationName.length() > 20 ? stationName.substring(0, 17) + "..." : stationName),
                degree,
                normalizedStrength,
                normalizedCloseness,
                normalizedBetweenness,
                hubScore);
    }
}