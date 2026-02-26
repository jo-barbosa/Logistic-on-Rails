package dtoFM;

// RouteStepDTO.java
public class RouteStepDTO {
    private String stationName;       // A estação onde o comboio passa/para
    private int freightId;       // A carga envolvida (pode ser null se for apenas passagem)
    private ActionType action;      // Enum: LOAD, UNLOAD, PASS_THROUGH (Nenhuma ação)


    // Enum simples para a ação
    public enum ActionType {
        LOAD,
        UNLOAD,
        NONE
    }

    // Construtor, Getters e Setters
    public RouteStepDTO(String stationName, int freightId, ActionType action) {
        this.stationName = stationName;
        this.freightId = freightId;
        this.action = action;
    }

    public String getStationName() {
        return stationName;
    }

    public int getFreightId() {
        return freightId;
    }

    public ActionType getAction() {
        return action;
    }

    @Override
    public String toString() {
        String actionStr = "";
        switch (action) {
            case LOAD:
                actionStr = "LOAD ";
                break;
            case UNLOAD:
                actionStr = "UNLOAD ";
                break;
            case NONE:
                actionStr = "NONE ";
                break;
        }
        String returnStr = actionStr + "Freight " + freightId + " at [" + stationName + "]\n";
        return returnStr;
    }
}

