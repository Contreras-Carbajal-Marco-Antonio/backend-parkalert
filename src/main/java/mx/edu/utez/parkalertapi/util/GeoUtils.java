package mx.edu.utez.parkalertapi.util;

/** Cálculos geográficos (fórmula de Haversine). */
public final class GeoUtils {

    private static final double EARTH_RADIUS_METERS = 6_371_000;

    private GeoUtils() {
    }

    /** Distancia en metros entre dos coordenadas, o null si falta la ubicación del usuario. */
    public static Double distanceMeters(Double lat1, Double lng1, double lat2, double lng2) {
        if (lat1 == null || lng1 == null) return null;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLng / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return (double) Math.round(EARTH_RADIUS_METERS * c);
    }
}
