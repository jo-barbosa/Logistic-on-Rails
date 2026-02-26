package dtoFM;

import domainFM.Train;

public class TrainDTO {
    private final int trainId;
    private final String code;
    private final double maxLength;

    public TrainDTO (Train train) {
        this.trainId = train.getTrainId();
        this.code = train.getCode();
        this.maxLength = train.getMaxLength();
    }

    public int getTrainId() {
        return trainId;
    }

    public String getCode() {
        return code;
    }

    public double getMaxLength() {
        return maxLength;
    }

    @Override
    public String toString() {
        return "Train " + trainId + " (" + code + ")";
    }
}
