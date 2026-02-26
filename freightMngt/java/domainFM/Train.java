package domainFM;

import java.util.Objects;

/**
 * Domain entity that represents a Train available in the railway system.
 *
 * <p>A {@code Train} is identified uniquely by {@code trainId} and contains basic operational
 * metadata such as a human-friendly {@code code} and a maximum allowed total consist length
 * ({@code maxLength}).</p>
 *
 * <p>The {@code isSelected} flag is a UI/workflow helper used to mark the train as selected
 * during interactive planning. It is not part of the identity of the train and should not be
 * used for equality comparisons.</p>
 */
public class Train {
    /** Unique identifier for the train (primary identity). */
    private final int trainId;

    /** Human-readable train code (e.g., "AAA", "TST_A"). */
    private final String code;

    /** Maximum total train length allowed (typically meters). */
    private final double maxLength;

    /** Helper flag for UI/planning selection state (not part of identity). */
    private boolean isSelected = false;

    /**
     * Creates a new {@code Train}.
     *
     * @param trainId unique identifier of the train
     * @param code human-readable train code
     * @param maxLength maximum allowed total consist length (typically meters)
     */
    public Train(int trainId, String code, double maxLength) {
        this.trainId = trainId;
        this.code = code;
        this.maxLength = maxLength;
    }

    /**
     * @return the unique train id
     */
    public int getTrainId() {
        return trainId;
    }

    /**
     * @return the train code
     */
    public String getCode() {
        return code;
    }

    /**
     * @return the maximum allowed total train length (typically meters)
     */
    public double getMaxLength() {
        return maxLength;
    }

    /**
     * Returns a readable representation useful for logging/debugging.
     *
     * @return string representation of the train
     */
    @Override
    public String toString() {
        return "Train [trainId=" + trainId + ", code=" + code + ", maxLength=" + maxLength + "]";
    }

    /**
     * Hash code implementation.
     *
     * <p><b>Note:</b> Your {@link #equals(Object)} method uses only {@code trainId},
     * but this {@code hashCode()} also includes {@code code} and {@code maxLength}.
     * For strict correctness with hash-based collections, both methods should use the
     * same fields (usually only {@code trainId}). Consider simplifying hashCode to use
     * only {@code trainId}.</p>
     *
     * @return hash code value for this train
     */
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 53 * hash + this.trainId;
        hash = 53 * hash + Objects.hashCode(this.code);
        hash = 53 * hash + (int) (Double.doubleToLongBits(this.maxLength));
        return hash;
    }

    /**
     * Equality based on the unique identity of the train.
     *
     * @param obj object to compare with
     * @return {@code true} if {@code obj} is a {@code Train} with the same {@code trainId}
     */
    @Override
    public boolean equals(Object obj) {
        if (obj != null && obj instanceof Train) {
            Train other = (Train) obj;
            return trainId == other.trainId;
        }
        return false;
    }

    /**
     * Marks this train as selected (typically for UI/planning workflows).
     */
    public void selectTrain() {
        isSelected = true;
    }
}
