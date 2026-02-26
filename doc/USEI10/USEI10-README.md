# USEI10 - Radius search and density summary

## Description
As an **operations planner**, I want all stations within R km of a target (lat, lon) and a summary by country and by isCity so that I can assess local coverage.

## Acceptance Criteria
Given a target coordinate and radius R
When I run radius search
Then it returns all stations within R km and a summary grouped by country and isCity.

## From Client Clarification

## Design

### Sequence Diagram

![USEI10 – Sequence Diagram](./svg/USEI10-SD.svg)

### Class Diagram

![USEI10 – Sequence Diagram](./svg/USEI10-CD.svg)

## Temporal analysis complexity

[USEI10 – Temporal analysis complexity](USEI10-tComplexityAnalysis.md)

## Output Example
**Query:**
- Latitude: `42`
- Longitude: `-8,6`
- Radius: `40 km`

**Output:**
```
--- Search Results ---
 - Valenca                                  (Dist:    4,25 km | Country: PT | IsCity: false)
 - Caldelas                                 (Dist:    6,78 km | Country: ES | IsCity: false)
 - Tui                                      (Dist:    7,22 km | Country: ES | IsCity: true)
 - Guillarei                                (Dist:    7,53 km | Country: ES | IsCity: false)
 - Paredes de Coura                         (Dist:   10,50 km | Country: PT | IsCity: true)
 - O Cerquido                               (Dist:   10,54 km | Country: ES | IsCity: true)
 - Salvaterra de Mino                       (Dist:   12,54 km | Country: ES | IsCity: false)
 - Moncao                                   (Dist:   12,99 km | Country: PT | IsCity: true)
 - Vila Nova da Cerveira                    (Dist:   13,46 km | Country: PT | IsCity: true)
 - As Neves                                 (Dist:   17,06 km | Country: ES | IsCity: false)
 - O Porrino                                (Dist:   18,34 km | Country: ES | IsCity: false)
 - Atin                                     (Dist:   18,75 km | Country: ES | IsCity: true)
 - Ponteareas                               (Dist:   21,99 km | Country: ES | IsCity: true)
 - Sela                                     (Dist:   22,59 km | Country: ES | IsCity: false)
 - Mos                                      (Dist:   22,68 km | Country: ES | IsCity: true)
 - Arcos de Valdevez                        (Dist:   22,69 km | Country: PT | IsCity: true)
 - Caminha                                  (Dist:   24,02 km | Country: PT | IsCity: true)
 - Ponte do Lima                            (Dist:   25,92 km | Country: PT | IsCity: true)
 - Louredo-Valos                            (Dist:   26,07 km | Country: ES | IsCity: false)
 - Ponte da Barca                           (Dist:   26,56 km | Country: PT | IsCity: true)
 - Os Valos                                 (Dist:   26,92 km | Country: ES | IsCity: true)
 - Arbo                                     (Dist:   27,46 km | Country: ES | IsCity: false)
 - Vigo Urzaiz                              (Dist:   27,68 km | Country: ES | IsCity: false)
 - Vigo Guixar                              (Dist:   27,69 km | Country: ES | IsCity: false)
 - Vigo                                     (Dist:   27,93 km | Country: ES | IsCity: true)
 - Vila Praia de Ancora                     (Dist:   29,64 km | Country: PT | IsCity: true)
 - Chapela                                  (Dist:   30,40 km | Country: ES | IsCity: false)
 - Melgaco                                  (Dist:   30,76 km | Country: PT | IsCity: true)
 - Redondela                                (Dist:   31,38 km | Country: ES | IsCity: true)
 - Redondela AV                             (Dist:   31,63 km | Country: ES | IsCity: false)
 - Cabanas                                  (Dist:   31,68 km | Country: ES | IsCity: true)
 - Redondela de Galicia                     (Dist:   31,86 km | Country: ES | IsCity: false)
 - Redondela-Picota                         (Dist:   31,92 km | Country: ES | IsCity: false)
 - Rande                                    (Dist:   32,10 km | Country: ES | IsCity: true)
 - Moana                                    (Dist:   33,35 km | Country: ES | IsCity: true)
 - Pousa-Crecente                           (Dist:   33,73 km | Country: ES | IsCity: false)
 - Ximeu                                    (Dist:   33,74 km | Country: ES | IsCity: true)
 - Sabaceda                                 (Dist:   34,32 km | Country: ES | IsCity: true)
 - Cesantes                                 (Dist:   34,53 km | Country: ES | IsCity: false)
 - San Lourenzo                             (Dist:   35,13 km | Country: ES | IsCity: true)
 - Cangas                                   (Dist:   35,52 km | Country: ES | IsCity: true)
 - Soutoxuste                               (Dist:   35,53 km | Country: ES | IsCity: true)
 - A Caniza                                 (Dist:   35,89 km | Country: ES | IsCity: true)
 - Broullon                                 (Dist:   36,27 km | Country: ES | IsCity: true)
 - A Fraga                                  (Dist:   36,33 km | Country: ES | IsCity: true)
 - Frieira                                  (Dist:   37,14 km | Country: ES | IsCity: false)
 - Soutomaior                               (Dist:   37,77 km | Country: ES | IsCity: true)
 - Arcade                                   (Dist:   37,87 km | Country: ES | IsCity: false)
 - Viana do Castelo                         (Dist:   38,93 km | Country: PT | IsCity: false)
 - Sabarigo                                 (Dist:   39,34 km | Country: ES | IsCity: true)
 - Paredes                                  (Dist:   39,38 km | Country: ES | IsCity: true)
 - Minan                                    (Dist:   39,45 km | Country: ES | IsCity: true)
 - Bueu-Bus                                 (Dist:   39,46 km | Country: ES | IsCity: false)

--- Density Summary ---
By Country:
 - PT        : 11 stations
 - ES        : 42 stations

By Type:
 - City      : 32 stations
 - Other     : 21 stations
```