package mapper;

import dto.BoxDTO;
import domain.Box;

import java.time.LocalDate;

public class BoxMapper {

    /**
     * Converts a Box domain object to a BoxDTO.
     *
     * @param box the Box entity to convert
     * @return the corresponding BoxDTO, or null if box is null
     */
    public static BoxDTO toDTO(Box box) {
        if (box == null) {
            return null;
        }

        LocalDate expiryDate = box.getExpiryDate().orElse(null);

        return new BoxDTO(
                box.getBoxId(),
                box.getSKU(),
                box.getQuantity(),
                expiryDate,
                box.getReceivedAt(),
                box.getWarehouseId(),
                box.getAisleId(),
                box.getBayId(),
                box.isPerishable()
        );
    }

}
