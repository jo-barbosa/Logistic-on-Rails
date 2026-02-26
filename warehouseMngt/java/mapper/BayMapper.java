package mapper;

import dto.BayDTO;
import domain.Bay;

/**
 * Mapper class for converting Bay domain objects to BayDTOs.
 */
public class BayMapper {

    /**
     * Converts a Bay domain object to a BayDTO.
     * @param bay the Bay entity to convert
     * @return the corresponding BayDTO, or null if bay is null
     */
    public static BayDTO toDTO(Bay bay) {
        if (bay == null) {
            return null;
        }
        return new BayDTO(
                bay.getBayId(),
                bay.getAisleId(),
                bay.getWarehouseId(),
                bay.getCapacityBoxes(),
                bay.getBoxCount()
        );
    }

}
