package domainFM;

import graphs.Edge;
import graphs.EdgeWeights;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RailLine extends Edge<LineNode, EdgeWeights> {
    private final int railLineId;
    private final String name;
    private final List<LineSegment> segmentList = new ArrayList<>();

    public RailLine(int railLineId, String name, LineNode vOrig, LineNode vDest, double length) {
        super(vOrig, vDest, new EdgeWeights(length, true));
        this.railLineId = railLineId;
        this.name = name;
    }

    public int getRailLineId() {
        return railLineId;
    }

    public String getName() {
        return name;
    }

    public double getLength() {
        return getWeight().getDistance();
    }

    public LineNode getVOrig() {
        return super.getVOrig();
    }

    public LineNode getVDest() {
        return super.getVDest();
    }

    public List<LineSegment> getSegmentList() {
        return segmentList;
    }

    public void addSegment(LineSegment segment) {
        segmentList.add(segment);
    }

    @Override
    public String toString() {
        return "RailLine [railLineId=" + railLineId + ", name=" + name + "]";
    }

    public List<LineSegment> getSegmentsA2B() {
        List<LineSegment> sorted = new ArrayList<>(segmentList);
        sorted.sort(Comparator.comparingInt(LineSegment::getSeqNo));
        return sorted;
    }

    public List<LineSegment> getSegmentsB2A() {
        List<LineSegment> sorted = new ArrayList<>(segmentList);
        sorted.sort(Comparator.comparingInt(LineSegment::getSeqNo).reversed());
        return sorted;
    }

}
