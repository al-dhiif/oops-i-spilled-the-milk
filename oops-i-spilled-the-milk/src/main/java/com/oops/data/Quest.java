package com.oops.data;

/** Pesanan susu dari NPC. Tidak punya batas waktu; NPC menunggu selamanya. */
public class Quest {

    private final String npcName;
    private final String title;
    private final String description;
    private final int milkRequired;
    private final int rewardCoins;
    private final ResourceType rewardResource;
    private final int rewardAmount;
    private final boolean main;
    private final int tier;
    private boolean completed;

    public Quest(String npcName, String title, String description, int milkRequired, int rewardCoins,
                 ResourceType rewardResource, int rewardAmount, boolean main, int tier) {
        this.npcName = npcName;
        this.title = title;
        this.description = description;
        this.milkRequired = milkRequired;
        this.rewardCoins = rewardCoins;
        this.rewardResource = rewardResource;
        this.rewardAmount = rewardAmount;
        this.main = main;
        this.tier = tier;
    }

    public String npcName() {
        return npcName;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public int milkRequired() {
        return milkRequired;
    }

    public int rewardCoins() {
        return rewardCoins;
    }

    public ResourceType rewardResource() {
        return rewardResource;
    }

    public int rewardAmount() {
        return rewardAmount;
    }

    public boolean isMain() {
        return main;
    }

    public int tier() {
        return tier;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void markCompleted() {
        completed = true;
    }

    public String rewardText() {
        String s = rewardCoins + " koin";
        if (rewardResource != null && rewardAmount > 0) {
            s += " + " + rewardAmount + " " + rewardResource.displayName();
        }
        return s;
    }
}
