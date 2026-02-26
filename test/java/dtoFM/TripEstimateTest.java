package dtoFM;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link TripEstimate}.
 * Each test contains a single assertion as requested.
 */
public class TripEstimateTest {

    @Test
    public void lineName_isStored() {
        TripEstimate te = new TripEstimate("LineA", List.of(new SegmentEstimateDTO(1, 1000, 50, 40.0, 40.0, 25.0, true)), 1000.0, 25.0, 40.0);
        assertEquals("LineA", te.lineName());
    }

    @Test
    public void segments_referenceIsPreserved() {
        List<SegmentEstimateDTO> segs = List.of(new SegmentEstimateDTO(1, 1000, 50, 40.0, 40.0, 25.0, true));
        TripEstimate te = new TripEstimate("L", segs, 1000.0, 25.0, 40.0);
        assertSame(segs, te.segments());
    }

    @Test
    public void totalLengthM_isStored() {
        TripEstimate te = new TripEstimate("L", List.of(), 1234.5, 10.0, 5.0);
        assertEquals(1234.5, te.totalLengthM(), 1e-9);
    }

    @Test
    public void totalTimeSec_isStored() {
        TripEstimate te = new TripEstimate("L", List.of(), 10.0, 4321.25, 5.0);
        assertEquals(4321.25, te.totalTimeSec(), 1e-9);
    }

    @Test
    public void averageSpeedKmH_isStored() {
        TripEstimate te = new TripEstimate("L", List.of(), 10.0, 20.0, 88.88);
        assertEquals(88.88, te.averageSpeedKmH(), 1e-9);
    }

    @Test
    public void equals_sameContent_areEqual() {
        TripEstimate a = new TripEstimate("LineX", List.of(new SegmentEstimateDTO(1, 1000, 50, 40.0, 40.0, 25.0, true)), 1000.0, 25.0, 40.0);
        TripEstimate b = new TripEstimate("LineX", List.of(new SegmentEstimateDTO(1, 1000, 50, 40.0, 40.0, 25.0, true)), 1000.0, 25.0, 40.0);
        assertEquals(a, b);
    }

    @Test
    public void hashCode_equalForEqualObjects() {
        TripEstimate a = new TripEstimate("LineX", List.of(new SegmentEstimateDTO(1, 1000, 50, 40.0, 40.0, 25.0, true)), 1000.0, 25.0, 40.0);
        TripEstimate b = new TripEstimate("LineX", List.of(new SegmentEstimateDTO(1, 1000, 50, 40.0, 40.0, 25.0, true)), 1000.0, 25.0, 40.0);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void toString_containsLineName() {
        TripEstimate te = new TripEstimate("MyLine", List.of(), 0.0, 0.0, 0.0);
        assertTrue(te.toString().contains("MyLine"));
    }
}

