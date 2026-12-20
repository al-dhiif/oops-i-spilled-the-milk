package com.oops.entity;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import com.oops.data.DialogScript;
import com.oops.data.Quest;
import com.oops.puzzle.Act;
import com.oops.puzzle.CodeChallenge;
import com.oops.puzzle.Curriculum;
import com.oops.scene.GameScene;
import java.util.List;
import javafx.scene.paint.Color;

/** NPC: nama, sprite, peran, dialog, dan (bila CUSTOMER) pesanan susu. */
public class Npc extends SpriteEntity {

    public enum Role {
        CUSTOMER, CUSTOMER_MECHANIC, MECHANIC, AMBIENT, FARMER
    }

    private final String name;
    /** Gambar potret di dialog box. */
    private final String asset;
    private final Role role;
    private final List<String> lines;
    private int talkIndex;

    public Npc(GameContext ctx, String name, String asset, double x, double baseY, double height, Role role,
            List<String> lines) {
        this(ctx, name, asset, null, x, baseY, height, role, lines);
    }

    public Npc(GameContext ctx, String name, String asset, String portrait, double x, double baseY, double height,
            Role role, List<String> lines) {
        super(ctx, asset, x, baseY, height, 90, Color.web("#b48ad9"), name);
        this.name = name;
        this.asset = portrait != null ? portrait : asset;
        this.role = role;
        this.lines = lines;
        if (com.oops.core.Assets.YOYO.equals(asset)) {
            // Yoyo si montir duduk di atas kotak kayu truk bengkelnya (kaki menjuntai ke
            // depan).
            sprite.setRider(com.oops.core.Assets.MECHANIC, 0.61, 0.095, 0.77, 0.47);
        } else if (com.oops.core.Assets.BENCH_FISH_OVERGROWN.equals(asset)
                && com.oops.core.Assets.FISHERMAN.equals(portrait)) {
            // Fisherman berpose duduk: didudukkan di papan bangku ikan, kaki menjuntai.
            sprite.setRider(com.oops.core.Assets.FISHERMAN, 0.38, 0.65, 0.68, 1.45);
        }
    }

    /** Penanda (▽/!/</>) digeser ke atas kepala Yoyo, bukan menimpanya. */
    @Override
    public double markerHeight() {
        return height() + sprite.riderTop();
    }

    /** Hitbox ikut mencakup penumpang (Yoyo di atas truk, Fisherman di bangku). */
    @Override
    public boolean contains(double wx, double wy) {
        return isActive()
                && wx >= x - width() / 2 && wx <= x + width() / 2
                && wy >= baseY - markerHeight() && wy <= baseY;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean isClickable() {
        return true;
    }

    @Override
    public String hoverText() {
        Quest q = isCustomer() ? ctx.state().questFor(name) : null;
        return q != null ? name + "  (ingin " + q.milkRequired() + " susu)" : name;
    }

    private boolean isCustomer() {
        return role == Role.CUSTOMER || role == Role.CUSTOMER_MECHANIC;
    }

    @Override
    public double interactX(double heroX) {
        // Hero berhenti di depan NPC besar (mis. truk Yoyo), di samping NPC kecil.
        return width() > 200 ? x : super.interactX(heroX);
    }

    @Override
    public void onClick(GameScene scene) {
        scene.getHero().moveTo(interactX(scene.getHero().getX()), () -> ctx.ui().dialog().show(buildDialog(scene)));
    }

    /**
     * Tantangan Buka Buku Sakti Java yang sedang ditawarkan NPC ini (null bila
     * tidak
     * ada).
     */
    private CodeChallenge availableChallenge() {
        GameState s = ctx.state();
        return Curriculum.nextFor(name, s.currentAct(), s.getCompletedChallenges());
    }

    @Override
    public Marker marker() {
        if (availableChallenge() != null) {
            return Marker.CODE;
        }
        if (isCustomer()) {
            Quest q = ctx.state().questFor(name);
            if (q != null && ctx.state().canDeliver(q)) {
                return Marker.ALERT;
            }
        }
        return Marker.ARROW;
    }

    private DialogScript buildDialog(GameScene scene) {
        GameState s = ctx.state();
        Hero hero = scene.getHero();
        String heroName = s.getHeroName();
        DialogScript d = new DialogScript();

        // ---- Tantangan Buka Buku Sakti Java diprioritaskan ----
        CodeChallenge challenge = availableChallenge();
        if (challenge != null) {
            appendChallengeGreeting(d, heroName, hero);
            d.line(name, asset, challenge.story(), this);
            // Susu baru bisa diserahkan setelah tantangan kode NPC ini selesai.
            Quest q = isCustomer() ? s.questFor(name) : null;
            if (q != null && s.getCarriedMilk() >= q.milkRequired()) {
                d.line(name, asset, "Aku lihat kamu juga sudah membawa susu segar di keranjangmu, " + heroName + ". "
                        + "Bantu aku membereskan program ini dulu ya, setelah itu pesanan "
                        + q.milkRequired() + " botol susunya langsung kuterima!", this);
            }
            d.line(heroName, null, "Siap, " + name + "! Coba kubuka Buku Sakti dan kususun kodenya sekarang.", hero);
            d.choice("</> Buka Buku Sakti", () -> openChallenge(challenge, scene));
            if (role == Role.CUSTOMER_MECHANIC) {
                d.choice("Lihat upgrade sepeda", () -> ctx.ui().upgradePanel().open());
            }
            d.choice("Nanti saja", null);
            return d;
        }

        switch (role) {
            case CUSTOMER, CUSTOMER_MECHANIC -> {
                Quest q = s.questFor(name);
                if (q == null) {
                    boolean served = s.getCompletedQuests().stream().anyMatch(c -> c.npcName().equals(name));
                    if (served) {
                        d.line(heroName, null, "Halo, " + name + "! Bagaimana susu segar dari Milki tadi?", hero);
                        d.line(name, asset, afterServedLine(heroName), this);
                        d.line(heroName, null, "Syukurlah kalau suka! Aku lanjut keliling lembah dulu, ya.", hero);
                    } else {
                        d.line(heroName, null, "Halo, " + name + "! Senang bisa mampir ke sini.", hero);
                        if (!lines.isEmpty()) {
                            d.line(name, asset, lines.get(0), this);
                        }
                    }
                } else if (s.canDeliver(q)) {
                    d.line(heroName, null, "Permisi, " + name + "! Aku mengantarkan pesanan "
                            + q.milkRequired() + " botol susu segar dari peternakan Milki.", hero);
                    d.line(name, asset, readyToReceiveLine(q.milkRequired(), heroName), this);
                    d.choice("Serahkan susu (" + q.milkRequired() + " botol)", () -> deliver(scene, q));
                    d.choice("Nanti saja", null);
                } else {
                    int carried = s.getCarriedMilk();
                    if (carried <= 0) {
                        d.line(heroName, null, "Halo, " + name + "! Aku mampir untuk mengecek pesanan susumu, "
                                + "tapi kebetulan stok susu di keranjang sepedaku sedang kosong.", hero);
                    } else {
                        d.line(heroName, null, "Halo, " + name + "! Di keranjang sepedaku baru ada "
                                + carried + " botol susu, sepertinya belum cukup untuk memenuhi pesananmu.", hero);
                    }
                    d.line(name, asset, waitingForMilkLine(q.milkRequired(), heroName), this);
                    d.line(heroName, null,
                            "Baik, " + name + "! Aku akan kembali lagi begitu susunya sudah siap di keranjang.", hero);
                }
                if (role == Role.CUSTOMER_MECHANIC) {
                    if (d.choices().isEmpty()) {
                        d.choice("Lihat upgrade sepeda", () -> ctx.ui().upgradePanel().open());
                        d.choice("Sampai jumpa!", null);
                    } else {
                        d.choice("Lihat upgrade sepeda", () -> ctx.ui().upgradePanel().open());
                    }
                }
            }
            case MECHANIC -> {
                d.line(heroName, null, "Halo! Boleh aku mengecek peningkatan untuk sepedaku?", hero);
                d.line(name, asset, lines.isEmpty() ? "Tentu saja, silakan lihat-lihat!" : lines.get(0), this);
                d.choice("Lihat upgrade", () -> ctx.ui().upgradePanel().open());
                d.choice("Tidak sekarang", null);
            }
            case FARMER, AMBIENT -> {
                int idx = lines.isEmpty() ? 0 : (talkIndex % lines.size());
                talkIndex++;
                appendAmbientConversation(d, heroName, hero, idx);
            }
            default -> d.line(name, asset, "...", this);
        }
        return d;
    }

    /**
     * Sapaan pembuka dua arah sebelum NPC menjelaskan masalah kode di Buka Buku
     * Sakti.
     */
    private void appendChallengeGreeting(DialogScript d, String heroName, Hero hero) {
        switch (name) {
            case Curriculum.FARMER -> {
                d.line(heroName, null, "Farmer, ada bagian di Buku Sakti peninggalan Kakek yang ingin kupelajari.",
                        hero);
                d.line(name, asset, "Wah, semangat yang bagus, " + heroName + "! Ayo kita buka halamannya bersama-sama.", this);
            }
            case GameState.GRANDMA -> {
                d.line(heroName, null, "Permisi, Grandma Yuma! Aku datang berkunjung dari Peternakan Lembah Hijau.",
                        hero);
                d.line(name, asset,
                        "Oh, cucu Grandma yang manis, " + heroName + "! Pas sekali kamu mampir ke toko roti Grandma. Kebetulan Grandma sedang butuh bantuanmu.",
                        this);
            }
            case Curriculum.BUS_DRIVER -> {
                d.line(heroName, null, "Halo, Kak! Kelihatannya lagi serius menghitung sesuatu sambil menunggu bus di halte?",
                        hero);
                d.line(name, asset,
                        "Eh, " + heroName + "! Kebetulan kamu lewat. Sambil menunggu bus datang, aku lagi menghitung pembagian muatan barang nih. Katanya kamu memegang Buku Sakti?",
                        this);
            }
            case GameState.YOYO -> {
                d.line(heroName, null, "Halo, Yoyo! Lagi sibuk mengutak-atik mesin apa di bengkel hari ini?", hero);
                d.line(name, asset,
                        "Hai, " + heroName + "! Pas banget kamu datang! Aku lagi merancang program otomatis buat bengkelku, tapi barisan kodenya masih ada yang bolong.",
                        this);
            }
            case GameState.HERMIT -> {
                d.line(heroName, null, "Permisi, Tuan Hermit. Maaf mengganggu ketenanganmu di tengah Hutan Kabut...",
                        hero);
                d.line(name, asset,
                        "Hmm... jarang ada yang berani menembus kabut sejauh ini sampai ke gubukku, " + heroName + ". Kalau kamu memang memegang Buku Sakti itu, coba bantu aku menyusun logika ini.",
                        this);
            }
            case Curriculum.BRINELLE -> {
                d.line(heroName, null, "Halo, Brinelle! Ada yang sedang kamu pikirkan di tepi Hutan Kabut ini?", hero);
                d.line(name, asset,
                        "Oh, hai " + heroName + "! Aku ingin mengatur pengiriman susu untuk deretan rumah jamur di tepi sungai supaya kamu tidak perlu bolak-balik manual.",
                        this);
            }
            case GameState.FISHERMAN -> {
                d.line(heroName, null,
                        "Selamat siang, Pak Nelayan! Bagaimana kondisi ombak di Simpang Sungai hari ini?", hero);
                d.line(name, asset,
                        "Anginnya sejuk, " + heroName + ". Tapi Bapak sering bingung menentukan jadwal melaut tiap pagi. Bisa bantu Bapak membuatkan program penentu jadwalnya?",
                        this);
            }
            case GameState.BARISTA -> {
                d.line(heroName, null, "Halo, Barista! Aroma kopi dari kafe Chowder harum sekali sampai ke jalan!",
                        hero);
                d.line(name, asset,
                        "Selamat datang di Chowder, " + heroName + "! Pesanan kafe sedang ramai-ramainya nih, aku butuh bantuanmu memprogram sistem di meja bar!",
                        this);
            }
            default -> {
                d.line(heroName, null, "Halo, " + name + "! Ada yang bisa kubantu dengan Buku Sakti?", hero);
                if (!lines.isEmpty()) {
                    d.line(name, asset, lines.get(0), this);
                }
            }
        }
    }

    /**
     * Percakapan dua arah yang nyambung untuk NPC non-pelanggan (Farmer, Bus
     * Driver, Brinelle).
     */
    private void appendAmbientConversation(DialogScript d, String heroName, Hero hero, int idx) {
        String npcLine = lines.isEmpty() ? "Hari yang cerah untuk berkeliling lembah." : lines.get(idx);
        switch (name) {
            case Curriculum.FARMER -> {
                switch (idx) {
                    case 0 -> {
                        d.line(heroName, null,
                                "Halo, Farmer! Bagaimana cara terbaik merawat Milki supaya susunya selalu segar?",
                                hero);
                        d.line(name, asset, "Halo, " + heroName + "! " + npcLine, this);
                        d.line(heroName, null, "Siap, Pak! Aku akan rajin mengelus dan memberi Milki rumput segar.",
                                hero);
                    }
                    case 1 -> {
                        d.line(heroName, null,
                                "Pak, kalau hasil perahan susu Milki makin banyak, sebaiknya disimpan di mana?", hero);
                        d.line(name, asset, "Bagus sekali pertanyaannya, " + heroName + "! " + npcLine, this);
                        d.line(heroName, null,
                                "Mengerti, Pak! Nanti kucek kapasitas kandang dan mampir ke bengkel Yoyo.", hero);
                    }
                    case 2 -> {
                        d.line(heroName, null, "Warga desa sudah mulai menunggu kiriman susu belum, Pak?", hero);
                        d.line(name, asset, "Sudah banyak yang menunggu, " + heroName + "! " + npcLine, this);
                        d.line(heroName, null,
                                "Baik, Pak! Begitu susu terisi di sepeda, aku langsung berangkat lewat papan ROAD.",
                                hero);
                    }
                    default -> {
                        d.line(heroName, null, "Buku Sakti peninggalan Kakek ini ternyata seru sekali dipelajari, Pak!",
                                hero);
                        d.line(name, asset, "Tentu saja, " + heroName + "! " + npcLine, this);
                        d.line(heroName, null,
                                "Tenang saja, Pak! Setiap warga yang butuh bantuan kode pasti akan kubantu.", hero);
                    }
                }
            }
            case Curriculum.BUS_DRIVER -> {
                if (idx == 0) {
                    d.line(heroName, null, "Permisi, Kak! Masih menunggu bus di halte ini?", hero);
                    d.line(name, asset, "Iya nih, " + heroName + "! " + npcLine, this);
                    d.line(heroName, null,
                            "Setuju, Kak! Bersepeda santai sambil mengantar susu rasanya menenangkan sekali.", hero);
                } else {
                    d.line(heroName, null,
                            "Kak, kalau aku terus bersepeda ke arah kanan jalan ini, ada tempat apa saja?", hero);
                    d.line(name, asset, "Oh begini, " + heroName + ", " + npcLine, this);
                    d.line(heroName, null, "Terima kasih infonya, Kak! Aku mampir ke tempat mereka sekarang, semoga busnya cepat datang!",
                            hero);
                }
            }
            case Curriculum.BRINELLE -> {
                if (idx == 0) {
                    d.line(heroName, null, "Halo, Brinelle! Udara di bawah pepohonan Hutan Kabut ini sejuk sekali, ya.",
                            hero);
                    d.line(name, asset, "Hai, " + heroName + "! " + npcLine, this);
                    d.line(heroName, null,
                            "Wah, pantas saja banyak jamur merah yang segar di sepanjang jalan hutan ini!", hero);
                } else {
                    d.line(heroName, null,
                            "Brinelle, bolehkah aku memetik beberapa jamur di hutan ini untuk bahan renovasi?", hero);
                    d.line(name, asset, "Tentu saja boleh, " + heroName + "! " + npcLine, this);
                    d.line(heroName, null, "Terima kasih, Brinelle! Aku akan memetiknya secukupnya saja.", hero);
                }
            }
            default -> {
                d.line(heroName, null, "Halo, " + name + "! Senang bertemu denganmu hari ini.", hero);
                d.line(name, asset, "Halo, " + heroName + "! " + npcLine, this);
            }
        }
    }

    /**
     * Respons NPC saat kurir datang membawa jumlah susu yang cukup untuk
     * diserahkan.
     */
    private String readyToReceiveLine(int req, String heroName) {
        return switch (name) {
            case GameState.GRANDMA ->
                "Wah, pucuk dicinta ulam pun tiba, " + heroName + "! Kebetulan adonan puding susu Grandma sudah siap dipanggang. "
                        + "Boleh Grandma terima " + req + " botol susunya sekarang?";
            case GameState.YOYO ->
                "Asyik, susu segar datang tepat waktu, " + heroName + "! Tenggorokanku sudah kering seharian mengelas rangka besi di bengkel. "
                        + "Jadi menyerahkan " + req + " botol susunya sekarang?";
            case GameState.FISHERMAN ->
                "Wah, pas sekali, " + heroName + "! Susu segar dari peternakanmu selalu bikin badan hangat sebelum Bapak berangkat melaut. "
                        + "Boleh Bapak ambil " + req + " botolnya sekarang?";
            case GameState.BARISTA ->
                "Penyelamatku datang, " + heroName + "! Pelanggan kafe Chowder sudah tidak sabar memesan kopi latte pagi ini. "
                        + "Boleh aku terima " + req + " botol susunya sekarang?";
            case GameState.HERMIT ->
                "Hmm... aromanya segar sekali, " + heroName + ". Jarang ada yang sudi berkunjung sampai ke pedalaman hutan berkabut ini. "
                        + "Jadi kamu membawakan " + req + " botol untukku?";
            default -> "Wah, kebetulan sekali, " + heroName + "! Boleh aku terima " + req + " botol susu segarnya sekarang?";
        };
    }

    /** Respons NPC saat kurir belum membawa cukup susu. */
    private String waitingForMilkLine(int req, String heroName) {
        return switch (name) {
            case GameState.GRANDMA -> "Tidak apa-apa, " + heroName + "! Grandma pesan " + req
                    + " botol susu untuk bahan puding roti. "
                    + "Pulanglah ke peternakan untuk memerah susu Milki dulu, Grandma tunggu sambil menyiapkan loyang, ya.";
            case GameState.YOYO -> "Santai saja, " + heroName + "! Aku butuh " + req + " botol susu buat bekal lembur di bengkel. "
                    + "Kembali saja ke peternakan dulu untuk mengisi keranjang sepedamu, bengkelku tidak ke mana-mana kok!";
            case GameState.FISHERMAN ->
                "Hahaha, tidak usah terburu-buru, " + heroName + "! Bapak pesan " + req + " botol susu untuk bekal melaut. "
                        + "Ambil saja dulu di peternakanmu, Bapak masih santai menikmati angin sungai di bangku ini.";
            case GameState.BARISTA ->
                "Tenang saja, " + heroName + "! Kafe Chowder butuh " + req + " botol susu segar untuk stok latte hari ini. "
                        + "Kalau keranjangmu sudah diisi dari peternakan, mampir ke sini lagi ya!";
            case GameState.HERMIT -> "Tidak perlu tergesa-gesa, " + heroName + ". Aku hanya memesan " + req + " botol susu hangat. "
                    + "Kembalilah saat keranjang sepedamu sudah terisi, hutan ini selalu menunggumu.";
            default ->
                "Tidak apa-apa, " + heroName + "! Aku memesan " + req + " botol susu. Kembalilah kapan saja saat susunya sudah siap, ya.";
        };
    }

    /** Respons NPC setelah pesanan susunya selesai diantar. */
    private String afterServedLine(String heroName) {
        return switch (name) {
            case GameState.GRANDMA ->
                "Oh, luar biasa, " + heroName + "! Puding susu buatan Grandma langsung habis terjual dan aromanya wangi sekali. "
                        + "Stok susu di dapur Grandma sudah cukup, terima kasih banyak ya!";
            case GameState.YOYO ->
                "Segar banget! Berkat susu dari Milki yang kamu antar, " + heroName + ", aku jadi semangat merapikan seluruh perkakas bengkel. "
                        + "Stok susuku sudah aman, tapi kalau kamu mau mengecek upgrade sepeda, bengkelku selalu buka!";
            case GameState.FISHERMAN ->
                "Mantap sekali, " + heroName + "! Badan Bapak terasa hangat dan bugar seharian di tepi sungai. "
                        + "Bekal susu Bapak sudah cukup, silakan lanjut mengantar ke warga lainnya!";
            case GameState.BARISTA -> "Para pelanggan kafe Chowder suka sekali dengan krim kopi susunya, " + heroName + "! "
                    + "Stok susu di meja bar sudah penuh untuk sekarang, terima kasih banyak atas bantuannya ya!";
            case GameState.HERMIT ->
                "Susunya hangat dan menenangkan, " + heroName + ". Sudah lama sekali aku tidak mencicipi susu sesegar itu. "
                        + "Persediaanku sudah cukup, berhati-hatilah menyusuri jalan hutan.";
            default -> "Terima kasih untuk susu segarnya tadi, " + heroName + "! Pesananku sudah lengkap dan semuanya sangat puas.";
        };
    }

    /** Ucapan terima kasih khas tiap NPC saat menerima botol susu. */
    private String deliveryThanksLine(Quest q, String heroName) {
        return switch (name) {
            case GameState.GRANDMA ->
                "Terima kasih banyak, " + heroName + "! Puding roti hari ini pasti lezat sekali. "
                        + "Ini uang susu dan sedikit oleh-oleh dari Grandma untukmu: " + q.rewardText() + ".";
            case GameState.YOYO -> "Segar banget! Tenaga langsung pulih buat lanjut merakit mesin. Terima kasih banyak ya, " + heroName + "! "
                    + "Ini bayaran dan bonus bahan dari bengkelku untukmu: " + q.rewardText() + "!";
            case GameState.FISHERMAN ->
                "Segar sekali, " + heroName + "! Terima kasih sudah jauh-jauh mengayuh sepeda ke Simpang Sungai. "
                        + "Ini imbalan hasil tangkapan Bapak untukmu: " + q.rewardText() + ".";
            case GameState.BARISTA -> "Kualitas susu Milki memang juara, busa latte-nya langsung lembut! "
                    + "Terima kasih banyak ya, " + heroName + ", ini bayaran dan kenang-kenangan dari kafe Chowder: " + q.rewardText()
                    + ".";
            case GameState.HERMIT -> "Terima kasih, " + heroName + ". Kehangatan susu ini mengusir dinginnya kabut hutan. "
                    + "Terimalah imbalan hasil hutan ini: " + q.rewardText() + ".";
            default -> "Terima kasih banyak atas susu segarnya, " + heroName + "! Ini hadiah untukmu: " + q.rewardText() + ".";
        };
    }

    private void openChallenge(CodeChallenge challenge, GameScene scene) {
        GameState s = ctx.state();
        Act before = s.currentAct();
        ctx.ui().terminal().open(challenge, name, asset, () -> {
            int coins = s.completeChallenge(challenge);
            Hero currentHero = ctx.scenes().getCurrent().getHero();
            DialogScript done = new DialogScript()
                    .line(name, asset, "Mantap sekali! Kodenya berjalan mulus tanpa kendala. Terima kasih banyak ya, "
                            + s.getHeroName() + "! Ini " + coins + " koin sebagai tanda terima kasihku.", this);
            if (s.isActComplete(before)) {
                if (before == Act.ACT_4) {
                    done.line(s.getHeroName(), null, "Syukurlah! Seluruh bab di Buku Sakti akhirnya tuntas. "
                            + "Sekarang sistem di Lembah Hijau sudah terotomasi penuh. Kakek pasti bangga melihatnya!",
                            currentHero);
                } else {
                    Act next = Act.of(before.number() + 1);
                    done.line(s.getHeroName(), null, "Asyik, seluruh materi " + before.label() + " sudah selesai! "
                            + "Sekarang bab baru di Buka Buku Sakti telah terbuka: " + next.label()
                            + " (" + next.concepts() + ").", currentHero);
                }
            } else {
                done.line(s.getHeroName(), null, "Sama-sama, " + name + "! Senang bisa membantu menyusun programnya.",
                        currentHero);
            }
            // Tantangan selesai: pesanan susu NPC ini sekarang bisa langsung diserahkan.
            Quest q = isCustomer() ? s.questFor(name) : null;
            if (q != null && s.canDeliver(q)) {
                done.line(name, asset, "Nah " + s.getHeroName() + ", karena urusan programnya sudah beres, sekarang aku siap menerima pesanan "
                        + q.milkRequired() + " botol susu segarnya!", this);
                done.choice("Serahkan susu (" + q.milkRequired() + " botol)", () -> deliver(scene, q));
                done.choice("Nanti saja", null);
            } else {
                done.onFinish(this::checkEnding);
            }
            ctx.ui().dialog().show(done);
            if (s.isActComplete(before) && before != Act.ACT_4) {
                Act next = Act.of(before.number() + 1);
                java.util.List<String> fresh = GameState.customersOf(next);
                ctx.ui().hud().toast("Wilayah baru terbuka: " + next.region() + "!"
                        + (fresh.isEmpty() ? "" : " Pesanan susu baru dari " + String.join(", ", fresh) + "."));
            }
        });
    }

    private void deliver(GameScene scene, Quest q) {
        if (!ctx.state().canDeliver(q)) {
            return;
        }
        Quest next = ctx.state().deliver(q);
        scene.getHero().showDeliveryPose();
        String heroName = ctx.state().getHeroName();
        DialogScript thanks = new DialogScript()
                .line(heroName, null, "Ini dia susunya, baru diperah pagi tadi dari Milki. Semoga suka, ya!",
                        scene.getHero())
                .line(name, asset, deliveryThanksLine(q, heroName), this)
                .line(heroName, null, "Terima kasih kembali, " + name + "! Aku pamit melanjutkan perjalanan dulu, ya.",
                        scene.getHero());
        if (next != null) {
            thanks.line(name, asset, "Kalau sempat, nanti bawakan lagi " + next.milkRequired()
                    + " botol ya, " + heroName + ". Hati-hati di jalan!", this);
        }
        thanks.onFinish(this::checkEnding);
        ctx.ui().dialog().show(thanks);
    }

    /** Arahkan ke layar tamat begitu seluruh pesanan susu dan seluruh tantangan kode selesai. */
    private void checkEnding() {
        GameState s = ctx.state();
        if (s.isGameComplete() && !s.isEndingShown()) {
            s.markEndingShown();
            ctx.ui().endingScreen().show();
        }
    }
}