package dto;

public class OrderDTO {
    public String orderId;

    public OrderDTO(String orderId) {
        if (orderId == null || orderId.isBlank()) throw new IllegalArgumentException("orderId required");
        this.orderId = orderId;
    }

    @Override
    public String toString() {
        return orderId;
    }
}
