package com.redbus.model;

public enum BusType {
    AC('A', "AC", 3) {
        @Override
        Bus create(BusBuilder builder) {
            return new AcBus(builder);
        }
    },
    AC_SLEEPER('B', "Ac Sleeper", 4.5) {
        @Override
        Bus create(BusBuilder builder) {
            return new AcSleeper(builder);
        }
    },
    EXPRESS('C', "Express", 2) {
        @Override
        Bus create(BusBuilder builder) {
            return new ExpressBus(builder);
        }
    },
    NORMAL('D', "Normal", 1.5) {
        @Override
        Bus create(BusBuilder builder) {
            return new NormalBus(builder);
        }
    };

    private final char menuCode;
    private final String label;
    private final double defaultRatePerKm;

    BusType(char menuCode, String label, double defaultRatePerKm) {
        this.menuCode = menuCode;
        this.label = label;
        this.defaultRatePerKm = defaultRatePerKm;
    }

    // factory method
    abstract Bus create(BusBuilder builder);

    // unknown letter -> Normal (old behaviour)
    public static BusType fromMenuCode(char code) {
        for (BusType type : values()) {
            if (type.menuCode == code) {
                return type;
            }
        }
        return NORMAL;
    }

    public char getMenuCode() {
        return menuCode;
    }

    public String getLabel() {
        return label;
    }

    public double getDefaultRatePerKm() {
        return defaultRatePerKm;
    }
}
