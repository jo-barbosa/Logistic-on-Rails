#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <errno.h>
#include <ctype.h>
#include "usac11.h"
#include "asm.h"
#include "central_data.h"        // To access global pointers (users_db, tracks, etc.)
#include "mem_allocations.h"  // To allocate memory

// These functions will handle specific sections of the file
static int load_users(FILE *f);
static int load_tracks(FILE *f);
static int load_trains(FILE *f);
static int load_sensor_config(FILE *f);

/* Shared parser helpers for USAC11 sections */

#define LINE_MAX_USAC11 1024

/* Trim right whitespace (\r, \n, spaces) in-place */
static void rtrim_inplace(char *s) {
    size_t n = strlen(s);
    while (n > 0 && (s[n - 1] == '\n' || s[n - 1] == '\r' || isspace((unsigned char)s[n - 1]))) {
        s[--n] = '\0';
    }
}

/* Return pointer to first non-space char */
static char *ltrim_ptr(char *s) {
    while (*s && isspace((unsigned char)*s)) ++s;
    return s;
}

/* Read next non-empty, non-comment line ('#' starts a comment).
   Copies trimmed text to out. Returns 1 on success, 0 on EOF. */
static int next_effective_line(FILE *fp, char *out, size_t out_sz, unsigned *line_no) {
    while (fgets(out, (int)out_sz, fp)) {
        (*line_no)++;
        rtrim_inplace(out);
        char *t = ltrim_ptr(out);
        if (*t == '\0' || *t == '#') continue;          /* skip blank/comment */
        if (t != out) memmove(out, t, strlen(t) + 1);   /* left-trim into start */
        return 1;
    }
    return 0;
}

/* Parse exact "key=value" (strict key). Allocates value string to *outVal, caller frees. */
static int parse_kv_eq_strict(const char *line, const char *expectKey, char **outVal) {
    const char *eq = strchr(line, '=');
    if (!eq) return 0;
    size_t keyLen = (size_t)(eq - line);
    if (keyLen == 0) return 0;
    if (strncmp(line, expectKey, keyLen) != 0 || expectKey[keyLen] != '\0') return 0;
    const char *val = eq + 1;
    while (*val && isspace((unsigned char)*val)) ++val;
    if (!*val) return 0;
    size_t L = strlen(val);
    while (L > 0 && isspace((unsigned char)val[L - 1])) L--;
    *outVal = (char*)malloc(L + 1);
    if (!*outVal) return 0;
    memcpy(*outVal, val, L);
    (*outVal)[L] = '\0';
    return 1;
}

/* Extract a semicolon-separated field "key:value" from *cursor.
   On success, sets *outKey / *outVal to malloc’d copies and advances *cursor past ';' if present. */
static int parse_semicolon_field_colon(char **cursor, char **outKey, char **outVal) {
    char *s = *cursor;
    if (!s || !*s) return 0;

    char *end = strchr(s, ';');
    size_t segLen = end ? (size_t)(end - s) : strlen(s);

    char *tmp = (char*)malloc(segLen + 1);
    if (!tmp) return 0;
    memcpy(tmp, s, segLen);
    tmp[segLen] = '\0';

    /* trim around segment */
    char *seg = tmp;
    while (*seg && isspace((unsigned char)*seg)) ++seg;
    size_t L = strlen(seg);
    while (L > 0 && isspace((unsigned char)seg[L - 1])) seg[--L] = '\0';

    char *colon = strchr(seg, ':');
    if (!colon) { free(tmp); return 0; }
    *colon = '\0';
    char *k = seg;
    char *v = colon + 1;
    while (*k && isspace((unsigned char)*k)) ++k;
    while (*v && isspace((unsigned char)*v)) ++v;
    if (*k == '\0' || *v == '\0') { free(tmp); return 0; }

    *outKey = strdup(k);
    *outVal = strdup(v);
    free(tmp);
    if (!*outKey || !*outVal) {
        free(*outKey); free(*outVal);
        *outKey = *outVal = NULL;
        return 0;
    }

    /* advance cursor */
    *cursor = end ? (end + 1) : (s + segLen);
    return 1;
}

/* State char validity for tracks */
static int is_valid_track_state_char(char c) {
    return (c == 'F' || c == 'O' || c == 'M' || c == 'R');
}


// --- Main USAC11 Function ---
void load_data_files() {
    const char *filename = "config.txt";
    FILE *file = fopen(filename, "r");
    if (!file) {
        printf("[ERROR] DATA: Could not open file %s\n", filename);
    }

    printf("[DATA] Starting data import from %s...\n", filename);

    // TODO: Implement the main parsing loop or sequential calls.
    // Example logic:
    // 1. Check for "USERS" tag in file
    // 2. Call load_users(file)
    // 3. Check for "TRACKS" tag
    // 4. Call load_tracks(file)

    if (!load_users(file)) { fclose(file);}
    if (!load_tracks(file)) { fclose(file);}
    if (!load_trains(file)) { fclose(file);}
    if (!load_sensor_config(file)) { fclose(file);}

    fclose(file);
    printf("[DATA] Data import completed successfully.\n");
}

/* Parse the [USERS] section and populate users / num_users.
 * Expected grammar (whitespace around tokens is tolerated; contents are strict):
 *
 *   [USERS]
 *   count=K
 *   user=Alice Smith;username=alice;key=3;password=ALICE
 *   user=Admin Bob;username=bob;key=5;password=ADMIN
 *
 * Returns: 1 on success; 0 on any error (prints a descriptive message to stderr).
 */
static int load_users(FILE *f) {
    /* --- local helpers --- */
    #define LINE_MAX_USAC11 1024

    /* Parse "key=value" (strict: must contain '='); returns malloc'd value in *outVal on success. */
    auto int parse_kv_eq_strict(const char *line, const char *expectKey, char **outVal) {
        const char *eq = strchr(line, '=');
        if (!eq) return 0;
        size_t keyLen = (size_t)(eq - line);
        if (keyLen == 0) return 0;

        /* compare key (exact), ignoring surrounding spaces around value only */
        if (strncmp(line, expectKey, keyLen) != 0 || expectKey[keyLen] != '\0') return 0;

        const char *val = eq + 1;
        while (*val && isspace((unsigned char)*val)) ++val;
        if (!*val) return 0;

        size_t L = strlen(val);
        /* trim right spaces for value copy */
        while (L > 0 && isspace((unsigned char)val[L - 1])) L--;

        *outVal = (char*)malloc(L + 1);
        if (!*outVal) return 0;
        memcpy(*outVal, val, L);
        (*outVal)[L] = '\0';
        return 1;
    }

    /* Ensure a string is only A..Z (non-empty). */
    auto int is_all_upper_az(const char *s) {
        if (!s || !*s) return 0;
        for (const char *p = s; *p; ++p) {
            if (*p < 'A' || *p > 'Z') return 0;
        }
        return 1;
    }

    /* Extract a semicolon-separated field "key=value" from a cursor.
       On success, returns 1, sets *outKey / *outVal to malloc'd copies, and advances *cursor to after the parsed segment (past ';' if present).
       On failure, returns 0 (nothing allocated). */
    auto int parse_semicolon_field(char **cursor, char **outKey, char **outVal) {
        char *s = *cursor;
        if (!s || !*s) return 0;

        /* find end of segment (either ';' or end) */
        char *end = strchr(s, ';');
        size_t segLen = end ? (size_t)(end - s) : strlen(s);

        /* work on a temporary null-terminated segment copy */
        char *tmp = (char*)malloc(segLen + 1);
        if (!tmp) return 0;
        memcpy(tmp, s, segLen);
        tmp[segLen] = '\0';

        /* trim spaces around the segment */
        char *seg = tmp;
        while (*seg && isspace((unsigned char)*seg)) ++seg;
        size_t L = strlen(seg);
        while (L > 0 && isspace((unsigned char)seg[L - 1])) seg[--L] = '\0';

        /* split on '=' (strict) */
        char *eq = strchr(seg, '=');
        if (!eq) { free(tmp); return 0; }
        *eq = '\0';
        char *k = seg;
        char *v = eq + 1;

        /* trim around k and v */
        while (*k && isspace((unsigned char)*k)) ++k;
        while (*v && isspace((unsigned char)*v)) ++v;
        if (*k == '\0' || *v == '\0') { free(tmp); return 0; }

        *outKey = strdup(k);
        *outVal = strdup(v);
        free(tmp);
        if (!*outKey || !*outVal) {
            free(*outKey); free(*outVal);
            *outKey = *outVal = NULL;
            return 0;
        }

        /* advance cursor */
        *cursor = end ? (end + 1) : (s + segLen);
        return 1;
    }

    /* Check uniqueness of username among the first n entries of users_db. */
    auto int username_exists_so_far(const char *uname, int nfilled) {
        for (int i = 0; i < nfilled; ++i) {
            if (strcmp(users_db[i].username, uname) == 0) return 1;
        }
        return 0;
    }

    /* --- parser body --- */
    char line[LINE_MAX_USAC11];
    unsigned lineNo = 0;

    /* 1) Expect [USERS] header */
    if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
        fprintf(stderr, "[DATA] Line %u: expected [USERS], found EOF\n", lineNo);
        return 0;
    }
    if (strcmp(line, "[USERS]") != 0) {
        fprintf(stderr, "[DATA] Line %u: expected [USERS], found '%s'\n", lineNo, line);
        return 0;
    }

    /* 2) Expect count=K */
    if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
        fprintf(stderr, "[DATA] Line %u: expected 'count=K', found EOF\n", lineNo);
        return 0;
    }
    char *countStr = NULL;
    if (!parse_kv_eq_strict(line, "count", &countStr)) {
        fprintf(stderr, "[DATA] Line %u: expected 'count=K' under [USERS]\n", lineNo);
        free(countStr);
        return 0;
    }
    errno = 0;
    long k = strtol(countStr, NULL, 10);
    free(countStr);
    if (errno || k <= 0 || k > 99999) {
        fprintf(stderr, "[DATA] Line %u: invalid users count\n", lineNo);
        return 0;
    }
    int expected = (int)k;

    /* 3) Allocate users_db; free previous if present to avoid leaks on reload */
    if (users_db) { free(users_db); users_db = NULL; }
    num_users = expected;
    users_db = (User*)create_dynamic_array((size_t)num_users, sizeof(User));
    if (!users_db) {
        fprintf(stderr, "[DATA] users_db allocation failed\n");
        num_users = 0;
        return 0;
    }

    /* 4) Read exactly K user lines and populate */
    for (int i = 0; i < expected; ++i) {
        if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
            fprintf(stderr, "[DATA] Line %u: expected user line %d/%d, found EOF\n", lineNo, i + 1, expected);
            free(users_db); users_db = NULL; num_users = 0;
            return 0;
        }

        /* Strict prefix "user=" for full name; then ';' separated k=v fields */
        const char *prefix = "user=";
        size_t prefLen = strlen(prefix);
        if (strncmp(line, prefix, prefLen) != 0) {
            fprintf(stderr, "[DATA] Line %u: malformed user entry (missing 'user=')\n", lineNo);
            free(users_db); users_db = NULL; num_users = 0;
            return 0;
        }

        /* Extract name up to first ';' (may include spaces) */
        char *cursor = line + prefLen;
        char *semi = strchr(cursor, ';');
        if (!semi) {
            fprintf(stderr, "[DATA] Line %u: malformed user entry (missing fields after name)\n", lineNo);
            free(users_db); users_db = NULL; num_users = 0;
            return 0;
        }
        size_t nameLen = (size_t)(semi - cursor);
        while (nameLen > 0 && isspace((unsigned char)cursor[nameLen - 1])) nameLen--; /* right trim name */

        if (nameLen == 0 || nameLen >= MAX_NAME) {
            fprintf(stderr, "[DATA] Line %u: invalid user name length\n", lineNo);
            free(users_db); users_db = NULL; num_users = 0;
            return 0;
        }
        char nameBuf[MAX_NAME]; memset(nameBuf, 0, sizeof(nameBuf));
        memcpy(nameBuf, cursor, nameLen);
        /* advance past ';' to parse remaining k=v parts */
        cursor = semi + 1;

        /* We expect exactly three keys, in any order: username, key, password */
        int seen_username = 0, seen_key = 0, seen_password = 0;
        char usernameBuf[MAX_USERNAME]; memset(usernameBuf, 0, sizeof(usernameBuf));
        int keyVal = 0;
        char pwdPlain[MAX_PASS]; memset(pwdPlain, 0, sizeof(pwdPlain));

        while (*cursor) {
            /* skip leading spaces and additional semicolons (tolerate accidental extra ';') */
            while (*cursor == ';' || isspace((unsigned char)*cursor)) cursor++;
            if (*cursor == '\0') break;

            char *kstr = NULL, *vstr = NULL;
            if (!parse_semicolon_field(&cursor, &kstr, &vstr)) {
                fprintf(stderr, "[DATA] Line %u: malformed field in user entry\n", lineNo);
                free(users_db); users_db = NULL; num_users = 0;
                return 0;
            }

            if (strcmp(kstr, "username") == 0) {
                if (seen_username++) { free(kstr); free(vstr); goto dup_or_missing; }
                size_t L = strlen(vstr);
                if (L == 0 || L >= MAX_USERNAME) { free(kstr); free(vstr); goto bad_username; }
                strncpy(usernameBuf, vstr, MAX_USERNAME - 1);
            } else if (strcmp(kstr, "key") == 0) {
                if (seen_key++) { free(kstr); free(vstr); goto dup_or_missing; }
                errno = 0;
                long kk = strtol(vstr, NULL, 10);
                if (errno || kk < 1 || kk > 26) { free(kstr); free(vstr); goto bad_key; }
                keyVal = (int)kk;
            } else if (strcmp(kstr, "password") == 0) {
                if (seen_password++) { free(kstr); free(vstr); goto dup_or_missing; }
                size_t L = strlen(vstr);
                if (L == 0 || L >= MAX_PASS) { free(kstr); free(vstr); goto bad_password; }
                if (!is_all_upper_az(vstr)) { free(kstr); free(vstr); goto bad_password; }
                strncpy(pwdPlain, vstr, MAX_PASS - 1);
            } else {
                /* Unknown key */
                free(kstr); free(vstr);
                fprintf(stderr, "[DATA] Line %u: unknown key in user entry\n", lineNo);
                free(users_db); users_db = NULL; num_users = 0;
                return 0;
            }

            free(kstr); free(vstr);
        }

        /* Validate presence of all required fields */
        if (!(seen_username == 1 && seen_key == 1 && seen_password == 1)) {
dup_or_missing:
            fprintf(stderr, "[DATA] Line %u: duplicated or missing field(s) in user entry\n", lineNo);
            free(users_db); users_db = NULL; num_users = 0;
            return 0;
        }

        /* Uniqueness of username within the batch parsed so far */
        if (username_exists_so_far(usernameBuf, i)) {
            fprintf(stderr, "[DATA] Line %u: duplicated username '%s'\n", lineNo, usernameBuf);
            free(users_db); users_db = NULL; num_users = 0;
            return 0;
        }

        /* Fill struct and encrypt password (USAC01) */
        users_db[i].caesar_key = keyVal;
        snprintf(users_db[i].name, MAX_NAME, "%s", nameBuf);
        snprintf(users_db[i].username, MAX_USERNAME, "%s", usernameBuf);

        char enc[MAX_PASS]; memset(enc, 0, sizeof(enc));
        if (!encrypt_data(pwdPlain, keyVal, enc)) {
            fprintf(stderr, "[DATA] Line %u: encryption failed for user '%s'\n", lineNo, usernameBuf);
            free(users_db); users_db = NULL; num_users = 0;
            return 0;
        }
        snprintf(users_db[i].password, MAX_PASS, "%s", enc);
        continue;

        /* Labeled error exits for field validation */
bad_username:
        fprintf(stderr, "[DATA] Line %u: invalid username (empty or too long)\n", lineNo);
        free(users_db); users_db = NULL; num_users = 0;
        return 0;

bad_key:
        fprintf(stderr, "[DATA] Line %u: invalid key (must be 1..26)\n", lineNo);
        free(users_db); users_db = NULL; num_users = 0;
        return 0;

bad_password:
        fprintf(stderr, "[DATA] Line %u: invalid password (must be A-Z only and fit MAX_PASS)\n", lineNo);
        free(users_db); users_db = NULL; num_users = 0;
        return 0;
    }

    /* All good */
    return 1;

    #undef LINE_MAX_USAC11
}

/* Parse the [TRACKS] section and populate tracks / num_tracks.
 * Grammar:
 *   [TRACKS]
 *   count=K
 *   track=id:1;state:F
 *   track=id:2;state:M
 *   ...
 * Returns: 1 on success; 0 on any error.
 */
static int load_tracks(FILE *f) {
    #define LINE_MAX_USAC11 1024

    /* --- parser body --- */
    char line[LINE_MAX_USAC11];
    unsigned lineNo = 0;

    /* 1) Expect [TRACKS] header */
    if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
        fprintf(stderr, "[DATA] Line %u: expected [TRACKS], found EOF\n", lineNo);
        return 0;
    }
    if (strcmp(line, "[TRACKS]") != 0) {
        fprintf(stderr, "[DATA] Line %u: expected [TRACKS], found '%s'\n", lineNo, line);
        return 0;
    }

    /* 2) Expect count=K */
    if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
        fprintf(stderr, "[DATA] Line %u: expected 'count=K' under [TRACKS], found EOF\n", lineNo);
        return 0;
    }
    char *countStr = NULL;
    if (!parse_kv_eq_strict(line, "count", &countStr)) {
        fprintf(stderr, "[DATA] Line %u: expected 'count=K' under [TRACKS]\n", lineNo);
        free(countStr);
        return 0;
    }
    errno = 0;
    long k = strtol(countStr, NULL, 10);
    free(countStr);
    if (errno || k <= 0 || k > MAX_TRACKS) {
        fprintf(stderr, "[DATA] Line %u: invalid tracks count (1..%d)\n", lineNo, MAX_TRACKS);
        return 0;
    }
    int expected = (int)k;

    /* 3) Allocate tracks; free previous if present to avoid leaks on reload */
    if (tracks) { free(tracks); tracks = NULL; }
    num_tracks = expected;
    tracks = (Track*)create_dynamic_array((size_t)num_tracks, sizeof(Track));
    if (!tracks) {
        fprintf(stderr, "[DATA] tracks allocation failed\n");
        num_tracks = 0;
        return 0;
    }

    /* 4) Parse exactly K track lines: "track=id:<int>;state:<char>" */
    for (int i = 0; i < expected; ++i) {
        if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
            fprintf(stderr, "[DATA] Line %u: expected track line %d/%d, found EOF\n", lineNo, i + 1, expected);
            free(tracks); tracks = NULL; num_tracks = 0;
            return 0;
        }

        /* strict prefix "track=" then colon fields */
        const char *prefix = "track=";
        size_t prefLen = strlen(prefix);
        if (strncmp(line, prefix, prefLen) != 0) {
            fprintf(stderr, "[DATA] Line %u: malformed track entry (missing 'track=')\n", lineNo);
            free(tracks); tracks = NULL; num_tracks = 0;
            return 0;
        }

        char *cursor = line + prefLen;

        int seen_id = 0, seen_state = 0;
        long idVal = -1;
        char stateChar = '\0';

        while (*cursor) {
            while (*cursor == ';' || isspace((unsigned char)*cursor)) cursor++;
            if (*cursor == '\0') break;

            char *kstr = NULL, *vstr = NULL;
            if (!parse_semicolon_field_colon(&cursor, &kstr, &vstr)) {
                fprintf(stderr, "[DATA] Line %u: malformed field in track entry\n", lineNo);
                free(tracks); tracks = NULL; num_tracks = 0;
                return 0;
            }

            if (strcmp(kstr, "id") == 0) {
                if (seen_id++) { free(kstr); free(vstr); goto dup_or_missing; }
                errno = 0;
                long vv = strtol(vstr, NULL, 10);
                if (errno || vv < 1 || vv > 99) { free(kstr); free(vstr); goto bad_id; }
                idVal = vv;
            } else if (strcmp(kstr, "state") == 0) {
                if (seen_state++) { free(kstr); free(vstr); goto dup_or_missing; }
                size_t L = strlen(vstr);
                if (L != 1 || !is_valid_track_state_char(vstr[0])) { free(kstr); free(vstr); goto bad_state; }
                stateChar = vstr[0];
            } else {
                free(kstr); free(vstr);
                fprintf(stderr, "[DATA] Line %u: unknown key in track entry\n", lineNo);
                free(tracks); tracks = NULL; num_tracks = 0;
                return 0;
            }

            free(kstr); free(vstr);
        }

        if (!(seen_id == 1 && seen_state == 1)) {
dup_or_missing:
            fprintf(stderr, "[DATA] Line %u: duplicated or missing field(s) in track entry\n", lineNo);
            free(tracks); tracks = NULL; num_tracks = 0;
            return 0;
        }

        /* uniqueness: ensure no previous track has the same id */
        for (int j = 0; j < i; ++j) {
            if (tracks[j].id == (int)idVal) {
                fprintf(stderr, "[DATA] Line %u: duplicated track id %ld\n", lineNo, idVal);
                free(tracks); tracks = NULL; num_tracks = 0;
                return 0;
            }
        }

        /* fill struct */
        tracks[i].id    = (int)idVal;
        tracks[i].state = stateChar;
        tracks[i].Train = NULL;   /* no pre-assigned train in USAC11 baseline */
        continue;

bad_id:
        fprintf(stderr, "[DATA] Line %u: invalid track id (1..99)\n", lineNo);
        free(tracks); tracks = NULL; num_tracks = 0;
        return 0;

bad_state:
        fprintf(stderr, "[DATA] Line %u: invalid track state (must be F/O/M/R)\n", lineNo);
        free(tracks); tracks = NULL; num_tracks = 0;
        return 0;
    }

    /* success */
    return 1;

    #undef LINE_MAX_USAC11
}

/* Parse the [TRAINS] section and populate trains / num_trains.
 * Grammar:
 *   [TRAINS]
 *   count=K
 *   train=id:1
 *   train=id:2
 *   ...
 * Returns: 1 on success; 0 on any error (prints a descriptive message).
 */
static int load_trains(FILE *f) {
    #define LINE_MAX_USAC11 1024


    /* --- parser body --- */
    char line[LINE_MAX_USAC11];
    unsigned lineNo = 0;

    /* 1) Expect [TRAINS] header */
    if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
        fprintf(stderr, "[DATA] Line %u: expected [TRAINS], found EOF\n", lineNo);
        return 0;
    }
    if (strcmp(line, "[TRAINS]") != 0) {
        fprintf(stderr, "[DATA] Line %u: expected [TRAINS], found '%s'\n", lineNo, line);
        return 0;
    }

    /* 2) Expect count=K */
    if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
        fprintf(stderr, "[DATA] Line %u: expected 'count=K' under [TRAINS], found EOF\n", lineNo);
        return 0;
    }
    char *countStr = NULL;
    if (!parse_kv_eq_strict(line, "count", &countStr)) {
        fprintf(stderr, "[DATA] Line %u: expected 'count=K' under [TRAINS]\n", lineNo);
        free(countStr);
        return 0;
    }
    errno = 0;
    long k = strtol(countStr, NULL, 10);
    free(countStr);
    if (errno || k <= 0 || k > 99999) {
        fprintf(stderr, "[DATA] Line %u: invalid trains count\n", lineNo);
        return 0;
    }
    int expected = (int)k;

    /* 3) Allocate trains; free previous if present to avoid leaks on reload */
    if (trains) { free(trains); trains = NULL; }
    num_trains = expected;
    trains = (Train*)create_dynamic_array((size_t)num_trains, sizeof(Train));
    if (!trains) {
        fprintf(stderr, "[DATA] trains allocation failed\n");
        num_trains = 0;
        return 0;
    }

    /* 4) Parse exactly K train lines: "train=id:<int>" */
    for (int i = 0; i < expected; ++i) {
        if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
            fprintf(stderr, "[DATA] Line %u: expected train line %d/%d, found EOF\n", lineNo, i + 1, expected);
            free(trains); trains = NULL; num_trains = 0;
            return 0;
        }

        const char *prefix = "train=";
        size_t prefLen = strlen(prefix);
        if (strncmp(line, prefix, prefLen) != 0) {
            fprintf(stderr, "[DATA] Line %u: malformed train entry (missing 'train=')\n", lineNo);
            free(trains); trains = NULL; num_trains = 0;
            return 0;
        }

        char *cursor = line + prefLen;

        int seen_id = 0;
        long idVal = -1;

        while (*cursor) {
            while (*cursor == ';' || isspace((unsigned char)*cursor)) cursor++;
            if (*cursor == '\0') break;

            char *kstr = NULL, *vstr = NULL;
            if (!parse_semicolon_field_colon(&cursor, &kstr, &vstr)) {
                fprintf(stderr, "[DATA] Line %u: malformed field in train entry\n", lineNo);
                free(trains); trains = NULL; num_trains = 0;
                return 0;
            }

            if (strcmp(kstr, "id") == 0) {
                if (seen_id++) { free(kstr); free(vstr); goto dup_or_missing; }
                errno = 0;
                long vv = strtol(vstr, NULL, 10);
                if (errno || vv < 1 || vv > 999999) { free(kstr); free(vstr); goto bad_id; }
                idVal = vv;
            } else {
                free(kstr); free(vstr);
                fprintf(stderr, "[DATA] Line %u: unknown key in train entry\n", lineNo);
                free(trains); trains = NULL; num_trains = 0;
                return 0;
            }

            free(kstr); free(vstr);
        }

        if (!(seen_id == 1)) {
dup_or_missing:
            fprintf(stderr, "[DATA] Line %u: duplicated or missing 'id' field in train entry\n", lineNo);
            free(trains); trains = NULL; num_trains = 0;
            return 0;
        }

        /* uniqueness: ensure no previous train has the same id */
        for (int j = 0; j < i; ++j) {
            if (trains[j].id == (int)idVal) {
                fprintf(stderr, "[DATA] Line %u: duplicated train id %ld\n", lineNo, idVal);
                free(trains); trains = NULL; num_trains = 0;
                return 0;
            }
        }

        /* fill struct */
        trains[i].id    = (int)idVal;
        trains[i].state = 1;      /* moving by default, adjust if needed */
        trains[i].Track = NULL;   /* not assigned at import */
        continue;

bad_id:
        fprintf(stderr, "[DATA] Line %u: invalid train id (>=1)\n", lineNo);
        free(trains); trains = NULL; num_trains = 0;
        return 0;
    }

    /* success */
    return 1;

    #undef LINE_MAX_USAC11
}

/* Parse the [SENSORS] section and initialize sensor buffers.
 * Grammar (order of the 4 lines can vary; keys are strict):
 *
 *   [SENSORS]
 *   temp.buffer=10
 *   temp.window=5
 *   hum.buffer=10
 *   hum.window=5
 *
 * Returns: 1 on success; 0 on any error (prints a descriptive message).
 */
static int load_sensor_config(FILE *f) {
    #define LINE_MAX_USAC11 1024

    /* --- parser body --- */
    char line[LINE_MAX_USAC11];
    unsigned lineNo = 0;

    /* 1) Expect [SENSORS] header */
    if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
        fprintf(stderr, "[DATA] Line %u: expected [SENSORS], found EOF\n", lineNo);
        return 0;
    }
    if (strcmp(line, "[SENSORS]") != 0) {
        fprintf(stderr, "[DATA] Line %u: expected [SENSORS], found '%s'\n", lineNo, line);
        return 0;
    }

    /* 2) Read exactly the four required keys (order-insensitive, no duplicates) */
    int seen_temp_buf = 0, seen_temp_win = 0, seen_hum_buf = 0, seen_hum_win = 0;
    long temp_buf = -1, temp_win = -1, hum_buf = -1, hum_win = -1;

    for (int i = 0; i < 4; ++i) {
        if (!next_effective_line(f, line, sizeof(line), &lineNo)) {
            fprintf(stderr, "[DATA] Line %u: expected 4 sensor config lines, found EOF at %d/4\n", lineNo, i);
            return 0;
        }

        char *val = NULL;
        if (parse_kv_eq_strict(line, "temp.buffer", &val)) {
            if (seen_temp_buf++) { free(val); fprintf(stderr, "[DATA] Line %u: duplicate temp.buffer\n", lineNo); return 0; }
            errno = 0; long v = strtol(val, NULL, 10); free(val);
            if (errno || v <= 0 || v > 1000000) { fprintf(stderr, "[DATA] Line %u: invalid temp.buffer (>=1)\n", lineNo); return 0; }
            temp_buf = v;
            continue;
        }
        if (parse_kv_eq_strict(line, "temp.window", &val)) {
            if (seen_temp_win++) { free(val); fprintf(stderr, "[DATA] Line %u: duplicate temp.window\n", lineNo); return 0; }
            errno = 0; long v = strtol(val, NULL, 10); free(val);
            /* defer upper-bound check until we know temp_buf */
            if (errno || v <= 0) { fprintf(stderr, "[DATA] Line %u: invalid temp.window (>=1)\n", lineNo); return 0; }
            temp_win = v;
            continue;
        }
        if (parse_kv_eq_strict(line, "hum.buffer", &val)) {
            if (seen_hum_buf++) { free(val); fprintf(stderr, "[DATA] Line %u: duplicate hum.buffer\n", lineNo); return 0; }
            errno = 0; long v = strtol(val, NULL, 10); free(val);
            if (errno || v <= 0 || v > 1000000) { fprintf(stderr, "[DATA] Line %u: invalid hum.buffer (>=1)\n", lineNo); return 0; }
            hum_buf = v;
            continue;
        }
        if (parse_kv_eq_strict(line, "hum.window", &val)) {
            if (seen_hum_win++) { free(val); fprintf(stderr, "[DATA] Line %u: duplicate hum.window\n", lineNo); return 0; }
            errno = 0; long v = strtol(val, NULL, 10); free(val);
            if (errno || v <= 0) { fprintf(stderr, "[DATA] Line %u: invalid hum.window (>=1)\n", lineNo); return 0; }
            hum_win = v;
            continue;
        }

        /* Unknown key */
        fprintf(stderr, "[DATA] Line %u: unknown key in [SENSORS] ('%s')\n", lineNo, line);
        return 0;
    }

    /* 3) Validate presence and relational constraints */
    if (!(seen_temp_buf && seen_temp_win && seen_hum_buf && seen_hum_win)) {
        fprintf(stderr, "[DATA] Missing sensor configuration entries (temp/hum buffer/window)\n");
        return 0;
    }
    if (temp_win > temp_buf) {
        fprintf(stderr, "[DATA] temp.window (%ld) cannot exceed temp.buffer (%ld)\n", temp_win, temp_buf);
        return 0;
    }
    if (hum_win > hum_buf) {
        fprintf(stderr, "[DATA] hum.window (%ld) cannot exceed hum.buffer (%ld)\n", hum_win, hum_buf);
        return 0;
    }

    /* 4) Allocate/reallocate buffers and initialize indices/counters (int-based CircularBuffer) *//*
    *//* Temp buffer *//*
    if (temp_buffer.data) { free(temp_buffer.data); temp_buffer.data = NULL; }
    temp_buffer.data   = (int*)create_dynamic_array((size_t)temp_buf, sizeof(int));
    if (!temp_buffer.data) {
        fprintf(stderr, "[DATA] temp buffer allocation failed\n");
        return 0;
    }
    temp_buffer.length = (int)temp_buf;
    temp_buffer.nelem  = 0;
    temp_buffer.head   = 0;
    temp_buffer.tail   = 0;

    *//* Humidity buffer *//*
    if (hum_buffer.data) { free(hum_buffer.data); hum_buffer.data = NULL; }
    hum_buffer.data   = (int*)create_dynamic_array((size_t)hum_buf, sizeof(int));
    if (!hum_buffer.data) {
        fprintf(stderr, "[DATA] hum buffer allocation failed\n");
        return 0;
    }
    hum_buffer.length = (int)hum_buf;
    hum_buffer.nelem  = 0;
    hum_buffer.head   = 0;
    hum_buffer.tail   = 0;*/

    return 1;

    #undef LINE_MAX_USAC11
}
