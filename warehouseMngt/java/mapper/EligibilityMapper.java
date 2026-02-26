package mapper;

import dto.LineEligibilityDTO;
import domain.OrderLine;

import java.util.LinkedList;
import java.util.List;

/**
 * Maps allocation domain lines to UI-friendly eligibility DTOs.
 * <p>
 * Produces one {@link LineEligibilityDTO} per {@link OrderLine}, summarizing
 * requested vs. allocated quantities and the computed status.
 * </p>
 */
public class EligibilityMapper {

    /**
     * Maps a list of {@link OrderLine} to a list of {@link LineEligibilityDTO}.
     *
     * @param result non-null list of lines produced by the allocation process
     * @return a {@link LinkedList} with one DTO per input line
     * @throws IllegalArgumentException if {@code result} is {@code null} or empty
     */
    public LinkedList<LineEligibilityDTO> toEligibilityDTO(List<OrderLine> result) {
        if (result.isEmpty()) {
            throw new IllegalArgumentException("List of order lines is null or empty");
        }
        LinkedList<LineEligibilityDTO> eligibilityDTOs = new LinkedList<>();
        for (OrderLine orderLine : result) {
            eligibilityDTOs.add(toLineEligibilityDTO(orderLine));
        }
        return eligibilityDTOs;
    }

    /**
     * Maps a single {@link OrderLine} to its eligibility DTO.
     *
     * @param line non-null order line
     * @return the corresponding {@link LineEligibilityDTO}
     * @throws IllegalArgumentException if {@code line} is {@code null}
     */
    private LineEligibilityDTO toLineEligibilityDTO(OrderLine line) {
        if (line == null) {
            throw new NullPointerException("OrderLine cannot be null");
        }
        return new LineEligibilityDTO(
                line.getOrderId(),
                line.getLineNo(),
                line.getSKU(),
                line.getRequestedQty(),
                line.getAllocatedQty(),
                line.getStatus()

        );
    }
}
