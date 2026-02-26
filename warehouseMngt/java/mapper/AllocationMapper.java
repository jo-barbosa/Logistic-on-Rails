package mapper;

import dto.AllocationFragmentDTO;
import domain.Box;
import domain.OrderLine;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;


/**
 * Maps allocation domain objects to UI DTOs.
 * <p>
 * Converts a list of {@link OrderLine} (after allocation) into one or more
 * {@link AllocationFragmentDTO} records per line—one DTO per planned pick
 * (i.e., per {@link Box} entry in {@link OrderLine#getPicks()}).
 * </p>
 *
 */

public class AllocationMapper {


    /**
     * Maps a list of {@link OrderLine} to a flat list of {@link AllocationFragmentDTO}.
     *
     * @param result non-null list of allocated lines
     * @return a {@link LinkedList} containing one DTO per pick across all lines
     * @throws IllegalArgumentException if {@code result} is {@code null} or empty
     */
    public LinkedList<AllocationFragmentDTO> toFragmentDTO(List<OrderLine> result) {
        if (result.isEmpty()) {
            throw new IllegalArgumentException("List of order lines is null or empty");
        }
        LinkedList<AllocationFragmentDTO> completeFragmentDTO = new LinkedList<>();
        for (OrderLine line : result) {
            LinkedList<AllocationFragmentDTO> fragmentDTO = toLineFragmentDTO(line);
            for (AllocationFragmentDTO dto : fragmentDTO) {
                completeFragmentDTO.add(dto);
            }
        }
        return completeFragmentDTO;
    }

    /**
     * Maps a single {@link OrderLine} to its per-pick {@link AllocationFragmentDTO}s.
     * <p>
     * Produces one fragment per {@code (Box, quantity)} pair in {@link OrderLine#getPicks()}.
     * </p>
     *
     * @param line non-null order line
     * @return DTO fragments for the given line (possibly empty if no picks)
     * @throws IllegalArgumentException if {@code line} is {@code null}
     */
    public LinkedList<AllocationFragmentDTO> toLineFragmentDTO(OrderLine line) {
        if (line == null) {
            throw new IllegalArgumentException("Order line is null");
        }
        String orderId = line.getOrderId();
        int lineNo = line.getLineNo();
        String sku = line.getSKU();
        Map<Box, Integer> picks = line.getPicks();
        LinkedList<AllocationFragmentDTO> lineFragmentDTOs = new LinkedList<>();
        for (Map.Entry<Box, Integer> pick : picks.entrySet()) {
            lineFragmentDTOs.add(new AllocationFragmentDTO(
                    orderId,
                    lineNo,
                    sku,
                    pick.getValue(),
                    pick.getKey().getBoxId(),
                    pick.getKey().getAisleId(),
                    pick.getKey().getBayId()
            ));
        }
        return lineFragmentDTOs;
    }

}
