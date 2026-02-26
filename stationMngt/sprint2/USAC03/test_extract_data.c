#include <stdio.h>
#include <string.h>
extern int extract_data(char* str, char* token, char* unit, int* value);

int main() {
    char unit[64];
    int value;
    int res;
    // Test case 1: token="TEMP" in str="TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80"
    // Expected: res=1, unit="celsius", value=20
    res = extract_data("TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80", "TEMP", unit, &value);
    printf("Test 1: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 2: token="HUM" in str="TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80"
    // Expected: res=1, unit="percentage", value=80
    res = extract_data("TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80", "HUM", unit, &value);
    printf("Test 2: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 3: token="AAA" in str="TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80"
    // Expected: res=0, unit="", value=0
    res = extract_data("TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80", "AAA", unit, &value);
    printf("Test 3: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 4: token="PRESSURE" in str="PRESSURE&unit:pascal&value:101325#TEMP&unit:celsius&value:25"
    // Expected: res=1, unit="pascal", value=101325
    res = extract_data("PRESSURE&unit:pascal&value:101325#TEMP&unit:celsius&value:25", "PRESSURE", unit, &value);
    printf("Test 4: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 5: token="TEMP" in str="WIND&unit:kmh&value:15#RAIN&unit:mm&value:5"
    // Expected: res=0, unit="", value=0
    res = extract_data("WIND&unit:kmh&value:15#RAIN&unit:mm&value:5", "TEMP", unit, &value);
    printf("Test 5: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 6: token="" in str="TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80"
    // Expected: res=0, unit="", value=0
    res = extract_data("TEMP&unit:celsius&value:20#HUM&unit:percentage&value:80", "", unit, &value);
    printf("Test 6: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 7: token="TEMP" in str="HUM&unit:percentage&value:80#TEMP&unit:celsius&value:20"
    // Expected: res=1, unit="celsius", value=20
    res = extract_data("HUM&unit:percentage&value:80#TEMP&unit:celsius&value:20", "TEMP", unit, &value);
    printf("Test 7: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 8: token="TEMP" in str="TEMP&unit:celsius&value:#HUM&unit:percentage&value:80"
    // Expected: res=1, unit="celsius", value=0
    res = extract_data("TEMP&unit:celsius&value:#HUM&unit:percentage&value:80", "TEMP", unit, &value);
    printf("Test 8: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 9: token="TEMP" in str="TEMP&unit:&value:20#HUM&unit:percentage&value:80"
    // Expected: res=1, unit="", value=20
    res = extract_data("TEMP&unit:&value:20#HUM&unit:percentage&value:80", "TEMP", unit, &value);
    printf("Test 9: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 10: token="TEMP" in str="TEMPunit:celsiusvalue:20#HUMunit:percentagevalue:80"
    // Expected: res=0, unit="", value=0
    res = extract_data("TEMPunit:celsiusvalue:20#HUMunit:percentagevalue:80", "TEMP", unit, &value);
    printf("Test 10: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 11: token="TEMP@" in str="TEMP@&unit:celsius&value:20#HUM&unit:percentage&value:80"
    // Expected: res=1, unit="celsius", value=20
    res = extract_data("TEMP@&unit:celsius&value:20#HUM&unit:percentage&value:80", "TEMP@", unit, &value);
    printf("Test 11: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 12: token="TEMP123" in str="TEMP123&unit:celsius&value:21#HUM&unit:percentage&value:81"
    // Expected: res=1, unit="celsius", value=21
    res = extract_data("TEMP123&unit:celsius&value:21#HUM&unit:percentage&value:81", "TEMP123", unit, &value);
    printf("Test 12: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 13: token="TEMP" in str="TEMPERATURE&unit:celsius&value:22#HUM&unit:percentage&value:82"
    // Expected: res=0, unit="", value=0
    res = extract_data("TEMPERATURE&unit:celsius&value:22#HUM&unit:percentage&value:82", "TEMP", unit, &value);
    printf("Test 13: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 14: token="Temp" in str="Temp&unit:celsius&value:23#HUM&unit:percentage&value:83"
    // Expected: res=1, unit="celsius", value=23
    res = extract_data("Temp&unit:celsius&value:23#HUM&unit:percentage&value:83", "Temp", unit, &value);
    printf("Test 14: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    // Test case 15: token=" TEMP " in str=" TEMP &unit:celsius&value:24#HUM&unit:percentage&value:84"
    // Expected: res=1, unit="celsius", value=24
    res = extract_data(" TEMP &unit:celsius&value:24#HUM&unit:percentage&value:84", " TEMP ", unit, &value);
    printf("Test 15: res=%d, unit=\"%s\", value=%d\n", res, unit, value);

    return 0;
}