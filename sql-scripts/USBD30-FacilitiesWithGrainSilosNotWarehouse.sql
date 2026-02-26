
create or REPLACE function get_stations_with_grain_silos_not_warehouse
    return SYS_REFCURSOR
AS
    v_station_list_rc SYS_REFCURSOR;
BEGIN
    OPEN v_station_list_rc FOR
        SELECT DISTINCT 
            LN.NAME AS STATIONNAME
        FROM LINENODE LN
        JOIN FACILITY F          ON LN.NODEID = F.NODEID
        JOIN FACILITYTYPE FT     ON F.FACILITYTYPEID = FT.FACILITYTYPEID
        WHERE FT.FACILITYTYPEID = 3 --- GRAIN SILO
        AND LN.NODEID NOT IN (
            SELECT
                LN.NODEID
            FROM LINENODE LN
            JOIN FACILITY F      ON LN.NODEID = F.NODEID
            JOIN FACILITYTYPE FT ON F.FACILITYTYPEID = FT.FACILITYTYPEID
            WHERE FT.FACILITYTYPEID = 1 --- WAREHOUSE
        );
    RETURN v_station_list_rc;
END;

/

----------------------------------------------------

DECLARE 
    v_station_list_rc SYS_REFCURSOR;
    v_station_name LINENODE.NAME%TYPE;
BEGIN
    v_station_list_rc := get_stations_with_grain_silos_not_warehouse();
    IF v_station_list_rc IS NOT NULL THEN
        DBMS_OUTPUT.PUT_LINE('Stations with Grain Silos but no Warehouses:');
        LOOP
            FETCH v_station_list_rc INTO v_station_name;
            EXIT WHEN v_station_list_rc%NOTFOUND;
            DBMS_OUTPUT.PUT_LINE(v_station_name);
        END LOOP;
        CLOSE v_station_list_rc;
    ELSE
        DBMS_OUTPUT.PUT_LINE('No stations found with Grain Silos but no Warehouses.');
    END IF;
END;
/

----------------------------------