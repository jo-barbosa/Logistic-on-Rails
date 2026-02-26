package domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Factory for creating Return objects from String array data.
 */
public class ReturnFactory implements Factory<Return> {

    @Override
    public Return create(String[] data) {
        if (!validate(data)) {
            throw new IllegalArgumentException("Invalid return data provided");
        }

        try {
            String returnId = data[0];
            String itemSKU = data[1];
            int quantity = Integer.parseInt(data[2].trim());
            String reason = data[3];
            LocalDateTime timestamp = LocalDateTime.parse(data[4].trim());
            if (data.length ==5){
                return new Return(returnId, itemSKU, quantity, reason, timestamp, Optional.empty());
            }else {
                Optional<LocalDate> expiryDate = data[5].trim().isEmpty() ?
                        Optional.empty() : Optional.of(LocalDate.parse(data[5].trim()));

                return new Return(returnId, itemSKU, quantity, reason, timestamp, expiryDate);
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric format for quantity: " + e.getMessage(), e);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date/time format: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw e; // Re-throw to preserve the original message
        } catch (Exception e) {
            throw new IllegalArgumentException("Error creating return: " + e.getMessage(), e);
        }


    }

    /**
     * Validates the input data for creating a Return object.
     *
     * @param data the string array containing return data
     * @return true if the data is valid, false otherwise
     */
    private boolean validate(String[] data) {
        return  data != null &&
                data.length >= 5 &&
                data[0] != null && !data[0].trim().isEmpty() &&
                data[1] != null && !data[1].trim().isEmpty() &&
                data[2] != null && !data[2].trim().isEmpty() &&
                data[3] != null && !data[3].trim().isEmpty() &&
                data[4] != null && !data[4].trim().isEmpty();
    }
}
