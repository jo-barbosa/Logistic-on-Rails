package domainFM;

public class LineSegment {
    private final int segmentId;
    private final int numTracks;
    private final int lineId;
    private final boolean isElectrified;
    private final double length;
    private final double maxWeight;
    private final double speedLimit;
    private final int seqNo;

    public LineSegment(int segmentId,
                       int numTracks,
                       int lineId,
                       int isElectrified,
                       double length,
                       double maxWeight,
                       double speedLimit,
                       int seqNo) {
        this.segmentId = segmentId;
        this.numTracks = numTracks;
        this.lineId = lineId;

        this.isElectrified = isElectrified != 0;

        this.length = length;
        this.maxWeight = maxWeight;
        this.speedLimit = speedLimit;
        this.seqNo = seqNo;
    }

    public int getSegmentId() {
        return segmentId;
    }

    public int getNumTracks() {
        return numTracks;
    }

    public int getLineId() {
        return lineId;
    }
    public boolean isElectrified() {
        return isElectrified;
    }

    public double getLength() {
        return length;
    }

    public double getMaxWeight() {
        return maxWeight;
    }

    public double getSpeedLimit() {
        return speedLimit;
    }

    public int getSeqNo() {
        return seqNo;
    }

    public String toString() {
        return "LineSegment [segmentId=" + segmentId + ", numTracks=" + numTracks + ", lineId=" + lineId + ", isElectrified=" + isElectrified + "SeqNo=" + seqNo + "]";
    }
}
