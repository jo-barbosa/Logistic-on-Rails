package domain;

/**
 * Factory class for creating Station objects from string array data.
 *
 * Implements the Factory pattern to construct Station instances from raw data,
 * handling validation and type conversion. Expects data in a specific format:
 * {name, country, timeZone, timeZoneGroup, latitude, longitude, isCity, isMainStation, isAirport}
 */
public class StationFactory implements Factory{

    /**
     * Creates a Station object from an array of string data.
     *
     * @param data an array of exactly 9 strings containing station information
     *             in order: name, country, timeZone, timeZoneGroup, latitude,
     *             longitude, isCity, isMainStation, isAirport
     * @return a new Station object with the parsed data
     * @throws IllegalArgumentException if data is null, doesn't contain 9 elements,
     *                                  contains empty/null values, invalid number format,
     *                                  or violates Station constraints
     * @throws ArrayIndexOutOfBoundsException if insufficient station data is provided
     */
    public Station create(String [] data){
        if(!validate(data)){
            throw new IllegalArgumentException("Station data must contain exactly 9 elements: name, country, timeZone, timeZoneGroup, latitude, longitude, isCity, isMainStation, isAirport");
        }
        try{
            String country = data[0].trim();
            String timeZone = data[1].trim();
            String timeZoneGroup = data[2].trim();
            String name = data[3].trim();
            double latitude = Double.parseDouble(data[4].trim());
            double longitude = Double.parseDouble(data[5].trim());
            boolean isCity = Boolean.parseBoolean(data[6].trim());
            boolean isMainStation = Boolean.parseBoolean(data[7].trim());
            boolean isAirport = Boolean.parseBoolean(data[8].trim());

            return new Station(name, country, timeZone, timeZoneGroup, latitude, longitude, isCity, isMainStation, isAirport);
        }  catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format in station data: " + e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new ArrayIndexOutOfBoundsException("Insufficient station data provided.");
        } catch (IllegalArgumentException e){
            //preserve and rethrow
            throw e;
        }catch (Exception e) {
            throw new IllegalArgumentException("Invalid data format: " + e.getMessage());
        }

    }

    /**
     * Validates that the input data meets requirements for Station creation.
     *
     * Checks that data is not null, contains exactly 9 non-empty, non-null elements.
     *
     * @param data the array of strings to validate
     * @return true if data is valid, false otherwise
     */
    private boolean validate(String[] data){
        return data != null &&
               data.length == 9 &&
               data[0] != null && !data[0].trim().isEmpty() &&
               data[1] != null && !data[1].trim().isEmpty() &&
               data[2] != null && !data[2].trim().isEmpty() &&
               data[3] != null && !data[3].trim().isEmpty() &&
               data[4] != null && !data[4].trim().isEmpty() &&
               data[5] != null && !data[5].trim().isEmpty() &&
               data[6] != null && !data[6].trim().isEmpty() &&
               data[7] != null && !data[7].trim().isEmpty() &&
               data[8] != null && !data[8].trim().isEmpty();
    }
}
