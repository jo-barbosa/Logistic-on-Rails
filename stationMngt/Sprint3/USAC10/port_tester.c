
#include <stdio.h>

void print_platform(void) {
#if defined(_WIN32)
    printf("Platform: Windows\n");
#elif defined(__linux__)
    printf("Platform: Linux\n");
#elif defined(__APPLE__)
    printf("Platform: macOS\n");
#else
    printf("Platform: Unknown\n");
#endif
}





#ifdef _WIN32
#include <windows.h>

void list_com_ports(void) {
    HKEY hKey;
    if (RegOpenKeyExA(HKEY_LOCAL_MACHINE, "HARDWARE\\DEVICEMAP\\SERIALCOMM", 0, KEY_READ, &hKey) != ERROR_SUCCESS) {
        printf("Could not open registry to enumerate COM ports.\n");
        return;
    }
    char valueName[256];
    BYTE valueData[256];
    DWORD valueNameSize, valueDataSize, valueType;
    DWORD index = 0;
    printf("Available COM ports:\n");
    while (1) {
        valueNameSize = sizeof(valueName);
        valueDataSize = sizeof(valueData);
        LONG ret = RegEnumValueA(hKey, index, valueName, &valueNameSize, NULL, &valueType, valueData, &valueDataSize);
        if (ret == ERROR_NO_MORE_ITEMS) break;
        if (ret == ERROR_SUCCESS && valueType == REG_SZ) {
            printf("  %s\n", valueData);
        }
        index++;
    }
    RegCloseKey(hKey);
}
#endif




#if defined(__linux__) || defined(__APPLE__)
#include <glob.h>

void list_serial_ports(void) {
    glob_t glob_result;
    printf("Available serial ports:\n");
    if (glob("/dev/ttyS*", 0, NULL, &glob_result) == 0) {
        for (size_t i = 0; i < glob_result.gl_pathc; ++i)
            printf("  %s\n", glob_result.gl_pathv[i]);
        globfree(&glob_result);
    }
    if (glob("/dev/ttyUSB*", 0, NULL, &glob_result) == 0) {
        for (size_t i = 0; i < glob_result.gl_pathc; ++i)
            printf("  %s\n", glob_result.gl_pathv[i]);
        globfree(&glob_result);
    }
    if (glob("/dev/ttyACM*", 0, NULL, &glob_result) == 0) {
        for (size_t i = 0; i < glob_result.gl_pathc; ++i)
            printf("  %s\n", glob_result.gl_pathv[i]);
        globfree(&glob_result);
    }
}
#endif



int main(void) {
    print_platform();
#if defined(_WIN32)
    list_com_ports();
#elif defined(__linux__) || defined(__APPLE__)
    list_serial_ports();
#endif
    return 0;
}