package com.oops.scene;

import com.oops.core.Assets;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import com.oops.data.DialogScript;
import com.oops.data.ResourceType;
import com.oops.entity.Cow;
import com.oops.entity.Npc;
import com.oops.entity.Prop;
import com.oops.entity.ResourceNode;
import com.oops.entity.Signpost;
import com.oops.world.Location;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.paint.Color;

/**
 * Hub: rawat Milki, panen rumput, upgrade kandang, lalu berangkat mengantar
 * susu.
 */
public class FarmScene extends GameScene {

    private final Location location = Location.farm();
    private final List<ResourceNode> grass = new ArrayList<>();
    private Cow cow;
    private boolean firstVisit = true;
    private Double pendingSpawnX;

    public FarmScene(GameContext ctx) {
        super(ctx);
        build();
    }

    private void build() {
        buildBackdrop(location);
        for (Location.PropSpec p : location.props()) {
            addEntity(new Prop(ctx, p.asset(), p.x(), PROP_BASE, p.height(), p.placeholderWidth(), p.color(),
                    p.label(), p.clickMessage(), null));
        }
        addEntity(new Prop(ctx, Assets.OLD_BARN_WOOD, 960, PROP_BASE, 220, 640, Color.web("#8b5a2b"),
                "Kandang (Upgrade)", null, () -> ctx.ui().upgradePanel().open()));
        for (double x : new double[] { 560, 1150, 1420, 1700, 2150 }) {
            grass.add(addEntity(new ResourceNode(ctx, ResourceType.GRASS, x, RESOURCE_BASE)));
        }
        addEntity(new Npc(ctx, "Farmer", Assets.FARMER, 1840, NPC_BASE, 130, Npc.Role.FARMER, List.of(
                "Pagi! Kuncinya sederhana: pastikan Milki selalu senang dan kenyang. Elus kepalanya dan beri dia rumput segar dari ladang sebelum memerah susunya, ya.",
                "Semua susu hasil perahan disimpan di gudang kandang. Kalau gudang mulai penuh, renovasi kandang kayu di tengah ladang atau mampir ke bengkel truk Yoyo di desa untuk memperbesar keranjang sepedamu.",
                "Warga desa sudah menunggu kiriman susu segar! Kalau botol susu sudah siap, kayuh sepedamu ke papan jalan 'ROAD' di ujung kanan untuk berangkat ke Desa Padang Rumput.",
                "Hahaha, kakekmu dulu memang suka mengutak-atik alat dengan kode Java! Kalau kamu bertemu warga yang punya tanda '</>' di atas kepalanya, bantu mereka menyusun programnya, ya.")));
        cow = addEntity(new Cow(ctx, 720, NPC_BASE, 560, 1250));
        addEntity(new Signpost(ctx, "ROAD ➜", "Berangkat mengantar susu", 2280, SIGN_BASE, ctx::departFromFarm));
        addHero(980, 60, location.width() - 60);
    }

    /** Atur posisi X tujuan saat kembali ke peternakan (mis. fast-travel dari peta ke Milki/Farmer). */
    public void setNextSpawnX(double targetX) {
        pendingSpawnX = targetX;
    }

    @Override
    public void onEnter() {
        grass.forEach(ResourceNode::respawn);
        if (pendingSpawnX != null) {
            double spawn = Math.max(120, Math.min(location.width() - 120, pendingSpawnX - 180));
            pendingSpawnX = null;
            hero.teleport(spawn);
        } else {
            hero.teleport(firstVisit ? 520 : 2100);
        }
        camera.snapTo(hero.getX());
        ctx.audio().setSceneTrack(location.bgm());
        ctx.ui().hud().setScene(location.displayName(), false);
        if (firstVisit) {
            firstVisit = false;
            ctx.ui().loadingScreen().show(() -> ctx.ui().characterSelect().show(this::playIntro));
        } else {
            // Pulang dari perjalanan = hari selesai: ringkasan, lalu hari baru dimulai
            // (dulu hari tidak pernah berganti).
            ctx.ui().daySummary().show(() -> {
                GameState s = ctx.state();
                s.startNewDay();
                ctx.ui().hud().toast("Hari ke-" + s.getDay() + " dimulai!");
            });
        }
    }

    /** Intro sesuai premis brief: mewarisi peternakan & "Buku Sakti". */
    private void playIntro() {
        String name = ctx.state().getHeroName();
        ctx.ui().dialog().show(new DialogScript()
                .line(name, null, "Akhirnya kita sampai di Lembah Hijau, Milki! Mulai hari ini, peternakan susu "
                        + "peninggalan Kakek ini kita yang kelola bersama.", hero)
                .line(GameState.MILKI, null, "Moooo~ (Milki mengendus rumput segar dengan senang.)", cow)
                .line(name, null, "Kakek juga mewariskan \"Buku Sakti\" dan sepeda kurir tuanya. "
                        + "Katanya, catatan kode di buku ini bisa membantu kita mengotomasi peternakan dan pengantaran susu ke warga desa!",
                        hero)
                .line(GameState.MILKI, null, "Moo! (Milki menggoyangkan telinganya, siap menghasilkan susu segar.)",
                        cow)
                .line(name, null, "Yuk, kita sapa Farmer di sebelah kanan dulu untuk mempelajari catatan Kakek, "
                        + "lalu menyiapkan susu pertamamu untuk warga lembah!", hero)
                .onFinish(() -> ctx.ui().hud().toast(
                        "Sapa Farmer (ikon </>) untuk membuka Buka Buku Sakti, atau klik Milki untuk merawatnya.")));
    }
}
