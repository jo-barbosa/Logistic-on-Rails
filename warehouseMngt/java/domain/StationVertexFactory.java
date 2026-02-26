package domain;

/**
 * Factory responsible for creating {@link StationVertex} objects from raw input data.
 * <p>
 * This class implements the {@link Factory} interface and provides validation and parsing
 * logic for converting arrays of strings (typically obtained from CSV files or external
 * data sources) into fully constructed {@code StationVertex} instances.
 * </p>
 *
 * <p>The factory ensures that:</p>
 * <ul>
 *     <li>The input contains the required number of fields</li>
 *     <li>Numeric fields are correctly parsed</li>
 *     <li>Invalid or malformed input results in descriptive exceptions</li>
 * </ul>
 *
 * <p>This class is used during data loading from the provided csv file, where
 * station metadata must be transformed into graph vertices.</p>
 *
 * @see StationVertex
 * @see Factory
 */

public class StationVertexFactory implements Factory {


    /**
     * Creates a {@link StationVertex} instance from an array of string values.
     * <p>
     * The input array must contain exactly 6 elements, in the following order:
     * <ol>
     *     <li>Station ID (integer)</li>
     *     <li>Station name (string)</li>
     *     <li>Latitude (double)</li>
     *     <li>Longitude (double)</li>
     *     <li>X coordinate (double)</li>
     *     <li>Y coordinate (double)</li>
     * </ol>
     * </p>
     *
     * @param data an array of 6 strings containing the station's attributes
     *
     * @return a new {@link StationVertex} constructed with the parsed values
     *
     * @throws IllegalArgumentException if:
     * <ul>
     *     <li>The array does not contain exactly 6 elements</li>
     *     <li>Any numeric field cannot be parsed</li>
     *     <li>Any other unexpected error occurs during parsing</li>
     * </ul>
     *
     * @throws ArrayIndexOutOfBoundsException if fewer than 6 elements are provided
     */
    public StationVertex create(String [] data){
        if(!validate(data)){
            throw new IllegalArgumentException("StationVertex data must contain exactly 6 elements: id, name, latitude, " +
                    "longitude, coordX, coordY");
        }
        try{
            int stationId = Integer.parseInt(data[0]);
            String stationName = data[1].trim();
            double latitude = Double.parseDouble(data[2].trim());
            double longitude = Double.parseDouble(data[3].trim());
            double coordX = Double.parseDouble(data[4].trim());
            double coordY = Double.parseDouble(data[5].trim());

            return new StationVertex(stationId, stationName, latitude, longitude, coordX, coordY);
        }  catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format in station vertex data: " + e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new ArrayIndexOutOfBoundsException("Insufficient station vertex data provided.");
        } catch (IllegalArgumentException e){
            throw e;
        }catch (Exception e) {
            throw new IllegalArgumentException("Invalid data format: " + e.getMessage());
        }

    }

    /**
     * Validates that the input data meets requirements for StationVertex creation.
     * Checks that data is not null, contains exactly 6  non-empty, non-null elements.
     *
     * @param data the array of strings to validate
     * @return true if data is valid, false otherwise
     */
    private boolean validate(String[] data){
        return data != null &&
               data.length == 6 &&
               data[0] != null && !data[0].trim().isEmpty() &&
               data[1] != null && !data[1].trim().isEmpty() &&
               data[2] != null && !data[2].trim().isEmpty() &&
               data[3] != null && !data[3].trim().isEmpty() &&
               data[4] != null && !data[4].trim().isEmpty() &&
               data[5] != null && !data[5].trim().isEmpty();
    }
}
