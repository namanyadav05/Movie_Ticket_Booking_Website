package com.cinehub.backend.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceCalculator() {
    }

    public static Double haversine(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return null;
        }

        double latitudeDelta = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double longitudeDelta = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        double originLatitude = Math.toRadians(lat1.doubleValue());
        double destinationLatitude = Math.toRadians(lat2.doubleValue());

        double a = Math.pow(Math.sin(latitudeDelta / 2), 2)
                + Math.cos(originLatitude) * Math.cos(destinationLatitude) * Math.pow(Math.sin(longitudeDelta / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS_KM * c;

        return BigDecimal.valueOf(distance).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
