package com.oops.scene;

import com.oops.core.GameContext;
import com.oops.entity.Npc;
import com.oops.entity.Prop;
import com.oops.entity.ResourceNode;
import com.oops.entity.Signpost;
import com.oops.world.Location;
import com.oops.world.RouteNode;

/** Perjalanan side-scrolling: segmen rute + parallax + persimpangan. Resource respawn tiap kunjungan. */
public class TravelScene extends GameScene {

    private RouteNode node;
    private boolean cameFromBranch;

    public TravelScene(GameContext ctx) {
        super(ctx);
    }

    /** Bangun ulang dunia untuk node rute (dipanggil saat layar hitam pada transisi). */
    public void load(RouteNode target) {
        load(target, null);
    }

    /**
     * @param spawnNearX bila bukan null (pilihan simpul di peta), hero muncul sedikit di sebelah kiri X ini
     *                   (dekat warga yang dipilih) alih-alih di ujung segmen.
     */
    public void load(RouteNode target, Double spawnNearX) {
        cameFromBranch = node != null && node.parent() == target;
        node = target;
        Location loc = target.location();
        buildBackdrop(loc);

        for (Location.PropSpec p : loc.props()) {
            Prop prop = addEntity(new Prop(ctx, p.asset(), p.x(), PROP_BASE, p.height(), p.placeholderWidth(),
                    p.color(), p.label(), p.clickMessage(), null));
            // Benda kecil (mis. bangku) jangan sampai setengah tertutup batang pohon lapisan depan.
            if (prop.width() < 220) {
                avoidForeground(prop);
            }
        }
        // Bahan, warga, dan papan digeser bila jatuh di belakang pohon lapisan depan (lihat avoidForeground).
        for (Location.ResourceSpec r : loc.resources()) {
            avoidForeground(addEntity(new ResourceNode(ctx, r.type(), r.x(), RESOURCE_BASE)));
        }
        for (Location.NpcSpec n : loc.npcs()) {
            avoidForeground(addEntity(new Npc(ctx, n.name(), n.asset(), n.portrait(), n.x(), NPC_BASE, n.height(),
                    n.role(), n.lines())));
        }

        // Papan awal: kembali ke farm (Plains) atau ke node induk (cabang).
        if (target.parent() == null) {
            avoidForeground(addEntity(new Signpost(ctx, "◀ FARM", "Pulang ke Farm", 110, SIGN_BASE,
                    ctx::returnToFarm)));
        } else {
            RouteNode parent = target.parent();
            avoidForeground(addEntity(new Signpost(ctx, "◀ ROAD", "Kembali ke " + parent.location().displayName(), 110,
                    SIGN_BASE, () -> goTo(parent))));
        }
        // Papan akhir: dari Hutan Kabut lanjut ke Simpang Sungai (Laut), persimpangan peta, atau pulang.
        double endX = loc.width() - 130;
        if (loc.id() == Location.Id.FOREST) {
            RouteNode seaside = ctx.routes().byId(Location.Id.SEASIDE);
            avoidForeground(addEntity(new Signpost(ctx, "ROAD ➜",
                    "Lanjut ke " + seaside.location().displayName() + " (Barista & Fisherman)", endX, SIGN_BASE,
                    () -> goTo(seaside))));
        } else if (target.junction() != null) {
            avoidForeground(addEntity(new Signpost(ctx, "ROAD ➜", "Persimpangan: buka peta", endX, SIGN_BASE,
                    () -> ctx.ui().mapPanel().openChoice(target.junction().options(), this::goTo))));
        } else {
            avoidForeground(addEntity(new Signpost(ctx, "HOME ➜", "Pulang ke Farm", endX, SIGN_BASE,
                    ctx::returnToFarm)));
        }

        double startX = cameFromBranch ? loc.width() - 300 : 260;
        if (spawnNearX != null) {
            startX = Math.max(120, Math.min(loc.width() - 120, spawnNearX - 260));
        }
        addHero(startX, 60, loc.width() - 60);
    }

    private void goTo(RouteNode next) {
        goTo(next, null);
    }

    private void goTo(RouteNode next, Double spawnNearX) {
        ctx.scenes().switchTo(this, () -> load(next, spawnNearX));
    }

    @Override
    public void onEnter() {
        Location loc = node.location();
        ctx.audio().setSceneTrack(loc.bgm());
        ctx.ui().hud().setScene(loc.displayName(), true);
    }

    public RouteNode getNode() {
        return node;
    }
}
