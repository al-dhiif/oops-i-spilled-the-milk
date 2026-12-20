package com.oops.core;

import com.oops.data.Quest;
import com.oops.data.ResourceType;
import com.oops.data.Upgrade;
import com.oops.data.UpgradeType;
import com.oops.puzzle.Act;
import com.oops.puzzle.CodeChallenge;
import com.oops.puzzle.Curriculum;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Seluruh state permainan. Tidak ada kondisi kalah: susu tidak basi, koin tidak
 * bisa minus,
 * NPC menunggu selamanya.
 */
public class GameState {

    /**
     * Pilihan tokoh di awal permainan (Game Design Brief: Fay perempuan, Lay
     * laki-laki).
     */
    public enum Gender {
        FEMALE("Fay"), MALE("Lay");

        private final String heroName;

        Gender(String heroName) {
            this.heroName = heroName;
        }

        public String heroName() {
            return heroName;
        }
    }

    public static final String MILKI = "Milki";
    public static final String GRANDMA = "Grandma Yuma";
    public static final String YOYO = "Yoyo";
    public static final String FISHERMAN = "Fisherman";
    public static final String BARISTA = "Barista";
    public static final String HERMIT = "Hermit";

    private int coins;
    private int barnStock;
    private int carriedMilk;
    private int producedToday;
    private int day = 1;
    private int barnLevel = 1;
    private int bikeLevel = 1;
    private int deliveries;
    private double cowMood = 30;
    private double cowFullness = 40;
    private final Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);
    private final List<Quest> quests = new ArrayList<>();
    private final List<Quest> completedQuests = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    // ---- tokoh & progres Buka Buku Sakti Java ----
    private Gender gender = Gender.FEMALE;
    private boolean heroChosen;
    private boolean endingShown;
    private final Set<String> completedChallenges = new LinkedHashSet<>();

    // ---- statistik hari ini (untuk Day Summary) ----
    private int milkDeliveredToday;
    private int milkSalesToday;
    private int bonusToday;
    private double distanceTodayPx;
    private final Map<ResourceType, Integer> harvestedToday = new EnumMap<>(ResourceType.class);

    // ---- keakraban Milki (kosmetik/progres, tidak bisa turun) ----
    private int cowLevel = 1;
    private int cowXp;
    private int cowXpToday;

    /**
     * Jam harian kosmetik dalam menit sejak 00:00. Maju sesuai jarak tempuh, TIDAK
     * pernah mengakhiri hari.
     */
    private double minuteOfDay = 7 * 60;

    public GameState() {
        for (ResourceType t : ResourceType.values()) {
            resources.put(t, 0);
        }
        resources.put(ResourceType.GRASS, 2);
        quests.add(makeQuest(GRANDMA, 1));
        quests.add(makeQuest(YOYO, 1));
        quests.add(makeQuest(FISHERMAN, 1));
        quests.add(makeQuest(BARISTA, 1));
        quests.add(makeQuest(HERMIT, 1));
    }

    // ------------------------------------------------------------------ listeners
    public void addListener(Runnable r) {
        listeners.add(r);
    }

    private void changed() {
        listeners.forEach(Runnable::run);
    }

    // ------------------------------------------------------------------ getters
    public int getCoins() {
        return coins;
    }

    public int getBarnStock() {
        return barnStock;
    }

    public int getCarriedMilk() {
        return carriedMilk;
    }

    public int getProducedToday() {
        return producedToday;
    }

    public int getDay() {
        return day;
    }

    public int getDeliveries() {
        return deliveries;
    }

    public int getLevel(UpgradeType type) {
        return type == UpgradeType.BARN ? barnLevel : bikeLevel;
    }

    public int barnCapacity() {
        return Upgrade.barnCapacity(barnLevel);
    }

    public int bikeSlots() {
        return Upgrade.bikeSlots(bikeLevel);
    }

    public double heroSpeed() {
        return Upgrade.bikeSpeed(bikeLevel);
    }

    public boolean isCargoFull() {
        return carriedMilk >= bikeSlots();
    }

    public double getCowMood() {
        return cowMood;
    }

    public double getCowFullness() {
        return cowFullness;
    }

    public int getResource(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    public List<Quest> getQuests() {
        return Collections.unmodifiableList(quests);
    }

    public List<Quest> getCompletedQuests() {
        return Collections.unmodifiableList(completedQuests);
    }

    // ------------------------------------------------------------------ resources
    public void addResource(ResourceType type, int amount) {
        resources.merge(type, amount, Integer::sum);
        changed();
    }

    /** Resource hasil panen (dicatat ke ringkasan hari ini). */
    public void harvest(ResourceType type) {
        harvestedToday.merge(type, 1, Integer::sum);
        addResource(type, 1);
    }

    public boolean canAfford(Upgrade.Cost cost) {
        if (cost == null || coins < cost.coins()) {
            return false;
        }
        for (Map.Entry<ResourceType, Integer> e : cost.resources().entrySet()) {
            if (getResource(e.getKey()) < e.getValue()) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ cow
    /** Mood dianggap "senang" bila >= 50. */
    public boolean isCowHappy() {
        return cowMood >= 50;
    }

    public String cowMoodText() {
        if (cowMood >= 75) {
            return "Sangat senang";
        } else if (cowMood >= 50) {
            return "Senang";
        } else if (cowMood >= 25) {
            return "Biasa";
        }
        return "Ingin dimanja";
    }

    public String petCow() {
        cowMood = Math.min(100, cowMood + 35);
        gainCowXp(4);
        changed();
        return "Milki senang dielus! (Mood: " + cowMoodText() + ")";
    }

    /** @return pesan; null-safe. Beri makan memakai 1 rumput. */
    public String feedCow() {
        if (getResource(ResourceType.GRASS) <= 0) {
            return "Tidak ada rumput. Klik rumput di ladang untuk memanennya.";
        }
        if (cowFullness >= 100) {
            return "Milki sudah kenyang.";
        }
        resources.merge(ResourceType.GRASS, -1, Integer::sum);
        cowFullness = Math.min(100, cowFullness + 45);
        cowMood = Math.min(100, cowMood + 10);
        gainCowXp(6);
        changed();
        return "Nyam! Milki makan rumput.";
    }

    public boolean canMilk() {
        // Batasnya hanya isi gudang (bukan jatah per hari): selama gudang belum penuh,
        // Milki yang senang & kenyang
        // selalu bisa diperah. Dulu ada batas "N botol per hari" yang menolak walau
        // gudang dan sepeda kosong.
        return isCowHappy() && cowFullness >= 30 && barnStock < barnCapacity();
    }

    public String milkCow() {
        if (barnStock >= barnCapacity()) {
            return "Gudang susu penuh (" + barnStock + "/" + barnCapacity() + "). Klik ROAD untuk memuatnya ke sepeda, "
                    + "atau upgrade kandang.";
        }
        if (cowFullness < 30) {
            return "Milki lapar. Beri rumput dulu.";
        }
        if (!isCowHappy()) {
            return "Milki belum senang. Coba elus dulu.";
        }
        barnStock++;
        producedToday++;
        gainCowXp(5);
        cowMood = Math.max(0, cowMood - 20);
        cowFullness = Math.max(0, cowFullness - 20);
        changed();
        return "Dapat 1 botol susu! (Gudang: " + barnStock + "/" + barnCapacity() + ")";
    }

    // ------------------------------------------------------------------ trip & day
    /** Muat susu dari gudang ke sepeda sebanyak slot yang tersisa. */
    public int loadMilkForTrip() {
        int space = Math.max(0, bikeSlots() - carriedMilk);
        int load = Math.min(space, barnStock);
        barnStock -= load;
        carriedMilk += load;
        changed();
        return load;
    }

    public void startNewDay() {
        day++;
        producedToday = 0;
        milkDeliveredToday = 0;
        milkSalesToday = 0;
        bonusToday = 0;
        distanceTodayPx = 0;
        harvestedToday.clear();
        cowXpToday = 0;
        minuteOfDay = 7 * 60;
        cowMood = Math.max(cowMood, 30);
        cowFullness = Math.max(cowFullness, 30);
        changed();
    }

    // ------------------------------------------------------------------ hari,
    // jarak, keakraban
    /**
     * Piksel tempuh per 1 menit jam kosmetik. Dulu 12 (terlalu cepat), lalu 40
     * (terlalu lambat: siang
     * baru berganti senja setelah ±29.000 px). 25 px → siang ke senja ±18.000 px,
     * satu putaran ±4,5 jam.
     */
    public static final double PX_PER_MINUTE = 25.0;

    /**
     * Catat jarak tempuh hero (piksel dunia). Jam kosmetik maju 1 menit per
     * {@link #PX_PER_MINUTE} px.
     */
    public void addDistance(double px) {
        distanceTodayPx += px;
        minuteOfDay = Math.min(23 * 60 + 59, minuteOfDay + px / PX_PER_MINUTE);
    }

    /** Jarak hari ini dalam km (skala: 1000 px = 1 km). */
    public double distanceTodayKm() {
        return distanceTodayPx / 1000.0;
    }

    public double getMinuteOfDay() {
        return minuteOfDay;
    }

    /** Set jam (mis. malam saat pulang ke farm). */
    public void setMinuteOfDay(double m) {
        minuteOfDay = Math.max(0, Math.min(23 * 60 + 59, m));
        changed();
    }

    public String clockText() {
        int m = (int) minuteOfDay;
        int h24 = m / 60;
        int h12 = h24 % 12 == 0 ? 12 : h24 % 12;
        return String.format("%d:%02d", h12, m % 60);
    }

    public String amPm() {
        return minuteOfDay < 12 * 60 ? "am" : "pm";
    }

    public boolean isNight() {
        return minuteOfDay >= 19 * 60 || minuteOfDay < 5 * 60;
    }

    public int getMilkDeliveredToday() {
        return milkDeliveredToday;
    }

    public int getMilkSalesToday() {
        return milkSalesToday;
    }

    public int getBonusToday() {
        return bonusToday;
    }

    public Map<ResourceType, Integer> getHarvestedToday() {
        return harvestedToday;
    }

    /**
     * Bonus kecil akhir hari (bagian dari penjualan vending machine Yoyo), selalu
     * >= 0.
     */
    public int grantDailyBonus() {
        // Hanya selisihnya yang dibayar, supaya ringkasan yang dibuka ulang tidak
        // menggandakan bonus.
        int bonus = milkDeliveredToday * 3;
        coins += Math.max(0, bonus - bonusToday);
        bonusToday = Math.max(bonusToday, bonus);
        changed();
        return bonusToday;
    }

    public int getCowLevel() {
        return cowLevel;
    }

    public int getCowXp() {
        return cowXp;
    }

    public int getCowXpToday() {
        return cowXpToday;
    }

    public int cowXpForNextLevel() {
        return 20 + cowLevel * 10;
    }

    private void gainCowXp(int xp) {
        cowXp += xp;
        cowXpToday += xp;
        while (cowXp >= cowXpForNextLevel()) {
            cowXp -= cowXpForNextLevel();
            cowLevel++;
        }
    }

    // ------------------------------------------------------------------ tokoh
    public void chooseHero(Gender g) {
        gender = g;
        heroChosen = true;
        changed();
    }

    public Gender getGender() {
        return gender;
    }

    public String getHeroName() {
        return gender.heroName();
    }

    public boolean isHeroChosen() {
        return heroChosen;
    }

    // ------------------------------------------------------------------ Buka Buku
    // Sakti Java
    public boolean isChallengeDone(String id) {
        return completedChallenges.contains(id);
    }

    public Set<String> getCompletedChallenges() {
        return Collections.unmodifiableSet(completedChallenges);
    }

    /**
     * Tandai tantangan selesai dan beri hadiah koin (sekali saja).
     * 
     * @return koin yang didapat (0 bila sudah pernah selesai)
     */
    public int completeChallenge(CodeChallenge c) {
        if (!completedChallenges.add(c.id())) {
            return 0;
        }
        coins += c.rewardCoins();
        changed();
        return c.rewardCoins();
    }

    public boolean isActComplete(Act act) {
        for (CodeChallenge c : Curriculum.forAct(act)) {
            if (!completedChallenges.contains(c.id())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Act tertinggi yang sudah terbuka: Act berikutnya terbuka setelah semua
     * tantangan Act sebelumnya selesai.
     */
    public Act currentAct() {
        for (Act a : Act.values()) {
            if (!isActComplete(a)) {
                return a;
            }
        }
        return Act.ACT_4;
    }

    public boolean isActUnlocked(Act act) {
        return act.number() <= currentAct().number();
    }

    public boolean allActsComplete() {
        for (Act a : Act.values()) {
            if (!isActComplete(a)) {
                return false;
            }
        }
        return true;
    }

    /** Semua pesanan susu di seluruh wilayah sudah diantar DAN seluruh tantangan Buku Sakti (Act 1–4) selesai. */
    public boolean isGameComplete() {
        return quests.isEmpty() && allActsComplete();
    }

    public boolean isEndingShown() {
        return endingShown;
    }

    public void markEndingShown() {
        endingShown = true;
    }

    /** Upgrade sepeda terbuka setelah tantangan "Mesin Rakit Komponen" (Act 3). */
    public boolean isBikeUpgradeUnlocked() {
        return completedChallenges.contains(Curriculum.BIKE_UPGRADE_UNLOCK);
    }

    // ------------------------------------------------------------------ upgrades
    public String tryUpgrade(UpgradeType type) {
        int level = getLevel(type);
        if (level >= Upgrade.MAX_LEVEL) {
            return type.displayName() + " sudah level maksimal.";
        }
        if (type == UpgradeType.BIKE && !isBikeUpgradeUnlocked()) {
            return "Upgrade sepeda terbuka setelah tantangan \"Mesin Rakit Komponen\" dari Yoyo (Act 3).";
        }
        Upgrade.Cost cost = Upgrade.costFor(type, level + 1);
        if (!canAfford(cost)) {
            return "Belum cukup: butuh " + cost.describe() + ".";
        }
        coins -= cost.coins();
        cost.resources().forEach((t, a) -> resources.merge(t, -a, Integer::sum));
        if (type == UpgradeType.BARN) {
            barnLevel++;
        } else {
            bikeLevel++;
        }
        changed();
        return type.displayName() + " naik ke Lv" + getLevel(type) + "! (" + Upgrade.effect(type, getLevel(type)) + ")";
    }

    // ------------------------------------------------------------------ quests
    public Quest questFor(String npcName) {
        for (Quest q : quests) {
            if (q.npcName().equals(npcName) && !q.isCompleted()) {
                return q;
            }
        }
        return null;
    }

    /**
     * Act saat pelanggan susu mulai bisa ditemui (mengikuti wilayahnya): Grandma &
     * Yoyo di Desa Padang Rumput
     * (Act 1), Barista & Fisherman di Simpang Sungai serta Hermit di Hutan Kabut
     * (Act 2).
     */
    public static Act actOf(String npcName) {
        return switch (npcName) {
            case FISHERMAN, BARISTA, HERMIT -> Act.ACT_2;
            default -> Act.ACT_1;
        };
    }

    /** Pelanggan sudah bisa ditemui di Act yang sedang berjalan. */
    public boolean isNpcUnlocked(String npcName) {
        return isActUnlocked(actOf(npcName));
    }

    /**
     * Pelanggan yang baru bisa ditemui tepat di Act ini (untuk pemberitahuan saat
     * ganti Act).
     */
    public static List<String> customersOf(Act act) {
        List<String> list = new ArrayList<>();
        for (String n : new String[] { GRANDMA, YOYO, BARISTA, FISHERMAN, HERMIT }) {
            if (actOf(n) == act) {
                list.add(n);
            }
        }
        return list;
    }

    /**
     * Pesanan susu yang aktif DAN pelanggannya sudah ada di wilayah yang terbuka.
     */
    public List<Quest> getActiveQuests() {
        List<Quest> list = new ArrayList<>();
        for (Quest q : quests) {
            if (isNpcUnlocked(q.npcName())) {
                list.add(q);
            }
        }
        return list;
    }

    /**
     * Tantangan Buka Buku Sakti yang masih harus diselesaikan sebelum NPC ini mau
     * menerima susu (null bila tidak ada).
     */
    public CodeChallenge pendingChallengeFor(String npcName) {
        return Curriculum.nextFor(npcName, currentAct(), completedChallenges);
    }

    /** Susu cukup, tapi tantangan kode NPC itu belum selesai. */
    public boolean isBlockedByChallenge(Quest q) {
        return q != null && pendingChallengeFor(q.npcName()) != null;
    }

    /**
     * Pesanan bisa diserahkan bila: belum selesai, pelanggannya sudah terbuka,
     * tantangan kodenya sudah
     * diselesaikan dulu, dan susu yang dibawa cukup.
     */
    public boolean canDeliver(Quest q) {
        return q != null && !q.isCompleted() && isNpcUnlocked(q.npcName()) && !isBlockedByChallenge(q)
                && carriedMilk >= q.milkRequired();
    }

    /**
     * Semua pelanggan hanya memesan susu sekali (tidak berulang): Grandma Yuma,
     * Yoyo, Barista, Fisherman, dan Hermit.
     * Setelah susunya diantar, mereka tidak membuat pesanan baru lagi.
     */
    public static boolean isOneTimeCustomer(String npcName) {
        return true;
    }

    /** Jumlah pesanan untuk bar keakraban: tiap pelanggan cukup 1 pesanan. */
    public static int friendshipOrders(String npcName) {
        return isOneTimeCustomer(npcName) ? 1 : 5;
    }

    /**
     * Selesaikan quest: kurangi susu dan beri hadiah. Pesanan tidak berulang: tidak
     * ada quest baru dari NPC yang
     * sama ({@link #isOneTimeCustomer}).
     * 
     * @return pesanan berikutnya, atau null bila pesanan tidak bisa diserahkan /
     *         tidak ada pesanan lanjutan
     */
    public Quest deliver(Quest q) {
        if (!canDeliver(q)) {
            return null;
        }
        carriedMilk -= q.milkRequired();
        coins += q.rewardCoins();
        milkDeliveredToday += q.milkRequired();
        milkSalesToday += q.rewardCoins();
        if (q.rewardResource() != null) {
            resources.merge(q.rewardResource(), q.rewardAmount(), Integer::sum);
        }
        q.markCompleted();
        deliveries++;
        quests.remove(q);
        completedQuests.add(q);
        Quest next = isOneTimeCustomer(q.npcName()) ? null : makeQuest(q.npcName(), q.tier() + 1);
        if (next != null) {
            quests.add(next);
        }
        changed();
        return next;
    }

    /**
     * Judul pesanan seragam: "Susu untuk <nama>" (urutan "(ke-N)" hanya muncul bila
     * suatu saat pesanan dibuat berulang).
     */
    private static String orderTitle(String npc, int tier) {
        return "Susu untuk " + npc + (tier > 1 ? " (ke-" + tier + ")" : "");
    }

    private static Quest makeQuest(String npc, int tier) {
        int extra = Math.min(tier - 1, 4);
        return switch (npc) {
            case GRANDMA -> new Quest(GRANDMA, orderTitle(GRANDMA, tier),
                    "Grandma Yuma ingin membuat puding susu. Toko rotinya ada di Desa Padang Rumput.",
                    1 + extra / 2, 12 + 4 * extra, ResourceType.GRASS, 2, true, tier);
            case YOYO -> new Quest(YOYO, orderTitle(YOYO, tier),
                    "Yoyo si montir menunggu di truk bengkelnya di ujung Desa Padang Rumput. Ia butuh susu untuk bekal kerja.",
                    2 + extra / 2, 18 + 5 * extra, ResourceType.GRASS, 2, true, tier);
            case FISHERMAN -> new Quest(FISHERMAN, orderTitle(FISHERMAN, tier),
                    "Fisherman di Simpang Sungai ingin bekal susu hangat sebelum melaut.",
                    1, 8 + 2 * extra, ResourceType.FISH, 2, false, tier);
            case BARISTA -> new Quest(BARISTA, orderTitle(BARISTA, tier),
                    "Barista di kafe Chowder, Simpang Sungai, kehabisan susu untuk kopi.",
                    2, 15 + 3 * extra, ResourceType.SHELL, 1, false, tier);
            case HERMIT -> new Quest(HERMIT, orderTitle(HERMIT, tier),
                    "Hermit di Hutan Kabut jarang kedatangan tamu. Bawakan susu, ya.",
                    1, 6 + 2 * extra, ResourceType.MUSHROOM, 2, false, tier);
            default -> new Quest(npc, "Pesanan " + npc, "", 1, 5, null, 0, false, tier);
        };
    }
}
