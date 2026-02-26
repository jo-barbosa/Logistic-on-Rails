package dtoFM;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SegmentEstimateTest {

    private final SegmentEstimateDTO se = new SegmentEstimateDTO(1, 1000.5, 80, 90.0, 80.0, 40.0, true);

    @Test
    void seqNo_returnsValue() {
        assertEquals(1, se.seqNo());
    }

    @Test
    void lengthM_returnsValue() {
        assertEquals(1000.5, se.lengthM(), 1e-9);
    }

    @Test
    void segmentLimitKmH_returnsValue() {
        assertEquals(80, se.segmentLimitKmH());
    }

    @Test
    void locoCapKmH_returnsValue() {
        assertEquals(90.0, se.locoCapKmH(), 1e-9);
    }

    @Test
    void appliedSpeedKmH_returnsValue() {
        assertEquals(80.0, se.appliedSpeedKmH(), 1e-9);
    }

    @Test
    void timeSec_returnsValue() {
        assertEquals(40.0, se.timeSec(), 1e-9);
    }

    @Test
    void electrified_returnsValue() {
        assertTrue(se.electrified());
    }

    @Test
    void equals_sameValues() {
        SegmentEstimateDTO other = new SegmentEstimateDTO(1, 1000.5, 80, 90.0, 80.0, 40.0, true);
        assertEquals(se, other);
    }

    @Test
    void hashCode_sameForEqualObjects() {
        SegmentEstimateDTO other = new SegmentEstimateDTO(1, 1000.5, 80, 90.0, 80.0, 40.0, true);
        assertEquals(se.hashCode(), other.hashCode());
    }

    @Test
    void toString_containsSeqNo() {
        assertTrue(se.toString().contains("seqNo=1"));
    }
}

