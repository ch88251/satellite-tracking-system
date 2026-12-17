package com.example.sts.common.geo;

/**
 * Spherical-Earth geometry used by both the ground segment (visibility) and the console
 * (drawing coverage circles). Good enough for a demo; real systems use an ellipsoid and SGP4.
 */
public final class GeoMath {

    public static final double EARTH_RADIUS_KM = 6371.0;
    /** Earth's gravitational parameter, km^3/s^2. */
    public static final double MU_KM3_S2 = 398_600.4418;
    /** Sidereal rotation rate, rad/s. */
    public static final double EARTH_ROTATION_RAD_S = 7.2921159e-5;

    private GeoMath() {
    }

    /** Period of a circular orbit at the given altitude. */
    public static double orbitalPeriodSeconds(double altitudeKm) {
        double a = EARTH_RADIUS_KM + altitudeKm;
        return 2 * Math.PI * Math.sqrt(a * a * a / MU_KM3_S2);
    }

    /** Great-circle angle between two points, radians (haversine formula). */
    public static double centralAngleRad(double lat1Deg, double lon1Deg, double lat2Deg, double lon2Deg) {
        double lat1 = Math.toRadians(lat1Deg);
        double lat2 = Math.toRadians(lat2Deg);
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(lon2Deg - lon1Deg);
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * Math.asin(Math.min(1.0, Math.sqrt(h)));
    }

    /** Elevation of a satellite above a ground observer's horizon, degrees (negative = below). */
    public static double elevationDeg(double stationLatDeg, double stationLonDeg,
                                      double satLatDeg, double satLonDeg, double satAltitudeKm) {
        double gamma = centralAngleRad(stationLatDeg, stationLonDeg, satLatDeg, satLonDeg);
        double ratio = EARTH_RADIUS_KM / (EARTH_RADIUS_KM + satAltitudeKm);
        return Math.toDegrees(Math.atan2(Math.cos(gamma) - ratio, Math.sin(gamma)));
    }

    /**
     * Radius, as a great-circle angle in degrees, of the area around a station inside which a
     * satellite at this altitude is seen above {@code minElevationDeg}.
     */
    public static double coverageHalfAngleDeg(double satAltitudeKm, double minElevationDeg) {
        double e = Math.toRadians(minElevationDeg);
        double ratio = EARTH_RADIUS_KM / (EARTH_RADIUS_KM + satAltitudeKm);
        return Math.toDegrees(Math.acos(ratio * Math.cos(e)) - e);
    }

    /** Wrap a longitude into [-180, 180). */
    public static double normalizeLongitude(double lonDeg) {
        double lon = (lonDeg + 180.0) % 360.0;
        if (lon < 0) {
            lon += 360.0;
        }
        return lon - 180.0;
    }

    /** Point reached from (lat, lon) after travelling {@code angleDeg} along {@code bearingDeg}. */
    public static double[] destination(double latDeg, double lonDeg, double bearingDeg, double angleDeg) {
        double lat = Math.toRadians(latDeg);
        double lon = Math.toRadians(lonDeg);
        double brg = Math.toRadians(bearingDeg);
        double d = Math.toRadians(angleDeg);
        double lat2 = Math.asin(Math.sin(lat) * Math.cos(d) + Math.cos(lat) * Math.sin(d) * Math.cos(brg));
        double lon2 = lon + Math.atan2(Math.sin(brg) * Math.sin(d) * Math.cos(lat),
                Math.cos(d) - Math.sin(lat) * Math.sin(lat2));
        return new double[]{Math.toDegrees(lat2), normalizeLongitude(Math.toDegrees(lon2))};
    }
}