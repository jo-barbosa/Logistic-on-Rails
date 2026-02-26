# Haversine Distance Calculation

This document explains the Haversine formula, which is used in this project (USEI10) to calculate the great-circle distance between two geographical points (latitude and longitude) on the Earth's surface. This is necessary to find all stations within a specified radius (R) of a target point.

## The Formula

The Haversine formula calculates the distance between two points on a sphere. It is particularly well-suited for this task as it accounts for the Earth's curvature and is less sensitive to numerical errors for small distances compared to other methods, like the spherical law of cosines.

The core formula to find the central angle ($c$) between two points is:

$$
a = \sin^2(\frac{\Delta\phi}{2}) + \cos(\phi_1) \cdot \cos(\phi_2) \cdot \sin^2(\frac{\Delta\lambda}{2})
$$

$$
c = 2 \cdot \operatorname{atan2}(\sqrt{a}, \sqrt{1-a})
$$

And the final distance ($d$) is:

$$
d = R \cdot c
$$

### Variables

* **$\phi_1, \phi_2$**: Latitude of point 1 and point 2, in **radians**.
* **$\lambda_1, \lambda_2$**: Longitude of point 1 and point 2, in **radians**.
* **$\Delta\phi$**: Change in latitude ($\phi_2 - \phi_1$).
* **$\Delta\lambda$**: Change in longitude ($\lambda_2 - \lambda_1$).
* **$R$**: The mean radius of the Earth. In this project, we use **$R = 6371.0$ kilometers**.
* **$a$**: The square of half the chord length between the points.
* **$c$**: The great-circle angular distance between the two points, in **radians**.
* **$d$**: The final distance between the two points, in the same units as $R$ (kilometers).

---

## Implementation Steps

The `service.Haversine.distance()` method implements this formula. The implementation follows these 4 main steps:

### Step 1: Convert Degrees to Radians

The input from the datasets (latitude and longitude) is in decimal degrees. Java's trigonometric functions (`Math.sin`, `Math.cos`) require angles in radians.

* `dLat = Math.toRadians(lat2 - lat1);`
* `dLon = Math.toRadians(lon2 - lon1);`
* `lat1Rad = Math.toRadians(lat1);`
* `lat2Rad = Math.toRadians(lat2);`

### Step 2: Calculate 'a' (Haversine Part)

This step implements the first part of the formula. It calculates the intermediate value `a` based on the deltas and the (radian) latitudes of the origin/destination.

* `double a = Math.pow(Math.sin(dLat / 2), 2) +`
  `Math.pow(Math.sin(dLon / 2), 2) *`
  `Math.cos(lat1Rad) * Math.cos(lat2Rad);`

### Step 3: Calculate 'c' (Angular Distance)

This step calculates the angular distance `c` from `a`. We use `Math.atan2(sqrt(a), sqrt(1-a))` as it is a numerically stable function for calculating the inverse tangent, avoiding issues when `a` is very close to 1.

* `double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));`

### Step 4: Calculate Final Distance 'd'

The final distance is obtained by multiplying the angular distance `c` (in radians) by the Earth's mean radius in kilometers.

* `return EARTH_RADIUS_KM * c;`