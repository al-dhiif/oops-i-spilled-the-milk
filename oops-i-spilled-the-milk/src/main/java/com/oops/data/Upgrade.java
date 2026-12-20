package com.oops.data;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Tabel upgrade (GAME_SPEC §6). Level 1..3. */
public final class Upgrade {

    public static final int MAX_LEVEL = 3;

    private static final int[] BARN_CAPACITY = {2, 4, 6};
    private static final int[] BIKE_SLOTS = {3, 5, 8};
    private static final double[] BIKE_SPEED = {230, 330, 450};
    private static final String[] BIKE_SPEED_NAME = {"lambat", "sedang", "cepat"};

    private Upgrade() {
    }

    /** Biaya naik ke level tertentu. */
    public record Cost(int coins, Map<ResourceType, Integer> resources) {
        public Cost {
            resources = Collections.unmodifiableMap(new EnumMap<>(resources));
        }

        public String describe() {
            StringBuilder sb = new StringBuilder(coins + " koin");
            resources.forEach((type, amount) -> sb.append(", ").append(amount).append(' ').append(type.displayName()));
            return sb.toString();
        }
    }

    public static int barnCapacity(int level) {
        return BARN_CAPACITY[clamp(level) - 1];
    }

    public static int bikeSlots(int level) {
        return BIKE_SLOTS[clamp(level) - 1];
    }

    public static double bikeSpeed(int level) {
        return BIKE_SPEED[clamp(level) - 1];
    }

    public static String effect(UpgradeType type, int level) {
        return switch (type) {
            case BARN -> "gudang " + barnCapacity(level) + " botol";
            case BIKE -> BIKE_SPEED_NAME[clamp(level) - 1] + ", muatan " + bikeSlots(level);
        };
    }

    /** @return biaya untuk naik ke {@code targetLevel} (2 atau 3), atau null bila tidak valid. */
    public static Cost costFor(UpgradeType type, int targetLevel) {
        Map<ResourceType, Integer> res = new EnumMap<>(ResourceType.class);
        switch (type) {
            case BARN -> {
                if (targetLevel == 2) {
                    res.put(ResourceType.GRASS, 3);
                    return new Cost(20, res);
                } else if (targetLevel == 3) {
                    res.put(ResourceType.GRASS, 5);
                    res.put(ResourceType.SHELL, 2);
                    return new Cost(45, res);
                }
            }
            case BIKE -> {
                if (targetLevel == 2) {
                    res.put(ResourceType.MUSHROOM, 2);
                    return new Cost(25, res);
                } else if (targetLevel == 3) {
                    res.put(ResourceType.MUSHROOM, 3);
                    res.put(ResourceType.FISH, 2);
                    return new Cost(55, res);
                }
            }
            default -> {
                return null;
            }
        }
        return null;
    }

    private static int clamp(int level) {
        return Math.max(1, Math.min(MAX_LEVEL, level));
    }
}
