package domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class OrderFactory implements Factory<Order> {
    @Override
    public Order create(String[] data) {
        if (!validate(data)) {
            throw new IllegalArgumentException("Order data must contain exactly 3 elements: orderId, dueDate, priority.");
        }

        final String orderId = data[0].trim().toUpperCase();
        final String dueDateStr = data[1].trim();
        final String priorityStr = data[2].trim();

        final LocalDateTime dueDate;
        try {
            // Expects e.g. 2025-09-29T09:00:00
            dueDate = LocalDateTime.parse(dueDateStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid dueDate format. Expected 'yyyy-MM-dd'T'HH:mm:ss'",
                    e
            );
        }

        final int priority;
        try {
            priority = Integer.parseInt(priorityStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid priority. Expected an integer, got: " + priorityStr, e);
        }

        try {
            return new Order(orderId, dueDate, priority);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error creating Order: " + e.getMessage(), e);
        }
    }


    public boolean validate(String[] data) {
        return data != null &&
                data.length == 3 &&
                data[0] != null && !data[0].trim().isEmpty() &&
                data[1] != null && !data[1].trim().isEmpty() &&
                data[2] != null && !data[2].trim().isEmpty();
    }
}
