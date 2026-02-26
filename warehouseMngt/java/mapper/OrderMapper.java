package mapper;

import dto.OrderDTO;
import domain.Order;

/**
 * Maps {@link Order} domain objects to {@link OrderDTO}s for UI/use-case layers.
 */
public class OrderMapper {

    /**
     * Converts a domain {@link Order} to an {@link OrderDTO}.
     *
     * @param order the source order (must not be {@code null})
     * @return a new {@link OrderDTO} built from the given order
     * @throws IllegalArgumentException if {@code order} is {@code null}
     */
    public OrderDTO toOrderDTO(Order order){

        if (order == null) {
            throw new IllegalArgumentException("order cannot be null");
        }
        return new OrderDTO(order.getOrderId());
    }
}
