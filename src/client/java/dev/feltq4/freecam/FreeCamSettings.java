package dev.feltq4.freecam;

final class FreeCamSettings {
    enum FlightMode {
        CREATIVE_FLIGHT,
        SUPPORTIVE_BLOCKY
    }

    static FlightMode mode = FlightMode.CREATIVE_FLIGHT;
    static double speed = 0.5;

    private FreeCamSettings() {}

    static void cycleMode() {
        mode = mode == FlightMode.CREATIVE_FLIGHT
                ? FlightMode.SUPPORTIVE_BLOCKY
                : FlightMode.CREATIVE_FLIGHT;
    }

    static void changeSpeed(double amount) {
        speed = Math.max(0.1, Math.min(5.0, speed + amount));
    }

    static String modeLabel() {
        return mode == FlightMode.CREATIVE_FLIGHT ? "Creative Flight (GMC)" : "Supportive Blocky (SB)";
    }
}
