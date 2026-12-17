package com.example.sts.common.model;

import java.io.Serializable;

/** 
 * Transfer Object describing a ground station of the network.
 */
public record GroundStationInfo(String id, String name, double latitudeDeg, 
        double longitudeDeg, double minElevationDeg) implements Serializable {
}
