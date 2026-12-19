package com.oops.scene;

import com.oops.MilkiApp;
import com.oops.core.Input;
import com.oops.core.GameContext;
import com.oops.entity.Entity;
import com.oops.entity.Hero;
import com.oops.world.Camera;
import com.oops.world.Location;
import com.oops.world.ParallaxLayer;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import com.oops.core.Assets;
import com.oops.ui.Icons;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javafx.scene.Node;
import javafx.scene.effect.BlendMode;
import javafx.scene.image.Image;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

/**
 * Basis scene side-scroll: langit, parallax, dunia, kamera, hero, daftar entity.
 * Satu pintu input mouse: {@code setOnMouseClicked}/{@code setOnMouseMoved} di root → hit-test entity → aksi.
 */
public abstract class GameScene {

    // Tata letak mengikuti latar Example*.png (2560x1440 diskalakan 0.5): jalan berada di y ~ 575..600.
    public static final double GROUND_Y = 492;
    public static final double PROP_BASE = 572;
    public static final double NPC_BASE = 590;
    public static final double HERO_BASE = 602;
    public static final double SIGN_BASE = 596;
    public static final double RESOURCE_BASE = 668;
    /** Baris (piksel gambar asli) pemisah lapisan jauh (langit) dan dekat (pagar/jalan/rumput). */
    private static final double BG_SPLIT_Y = 984;

    protected final GameContext ctx;
    protected final Pane root = new Pane();
    protected final Pane parallaxHolder = new Pane();
    protected final Pane world = new Pane();
    /** Lapisan depan (mis. batang pohon) yang digambar DI ATAS dunia/hero, tembus klik, di bawah tint malam. */
    private final Pane foreground = new Pane();
    /** Rentang X dunia yang tertutup lapisan depan pada ketinggian berdirinya hero/warga. */
    private List<double[]> foregroundBlocked = new ArrayList<>();
    private double worldWidth;
    protected final Camera camera = new Camera(MilkiApp.WIDTH);
    protected final List<Entity> entities = new ArrayList<>();
    protected final List<ParallaxLayer> parallax = new ArrayList<>();
    protected final Rectangle sky = new Rectangle(MilkiApp.WIDTH, MilkiApp.HEIGHT);
    protected Hero hero;
    private final Label hoverLabel = new Label();
    /** Penanda melayang (▽, "!", ikon keluar) di atas entity; ikut bergeser bersama dunia. */
    private final Pane markerLayer = new Pane();
    private final Map<Entity, Node> markers = new HashMap<>();
    private final Map<Entity, Entity.Marker> markerTypes = new HashMap<>();
    /** Suasana malam: tint biru (multiply) + bintang + bulan. */
    private final Pane nightLayer = new Pane();
    private final List<Node> duskNodes = new ArrayList<>();
    private final List<Node> nightNodes = new ArrayList<>();
    private boolean night;
    private double time;
    private Entity hovered;
    private double mouseX = -1;
    private double mouseY = -1;

    protected GameScene(GameContext ctx) {
        this.ctx = ctx;
        root.setPrefSize(MilkiApp.WIDTH, MilkiApp.HEIGHT);
        parallaxHolder.setMouseTransparent(true);
        hoverLabel.setMouseTransparent(true);
        hoverLabel.setVisible(false);
        hoverLabel.setStyle("-fx-background-color: rgba(59,42,26,0.85); -fx-text-fill: #fff8e7;"
                + "-fx-padding: 4 10; -fx-background-radius: 10; -fx-font-weight: bold;");
        markerLayer.setMouseTransparent(true);
        foreground.setMouseTransparent(true);
        buildNightLayer();
        root.getChildren().addAll(sky, parallaxHolder, world, foreground, nightLayer, markerLayer, hoverLabel);
        root.setOnMouseClicked(this::handleMouseClicked);
        root.setOnMouseMoved(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
            updateHover();
        });
        root.setOnMouseExited(e -> {
            mouseX = -1;
            updateHover();
        });
        com.oops.core.Settings.get().addListener(this::applyCursor);
    }

    public Pane getRoot() {
        return root;
    }

    public Hero getHero() {
        return hero;
    }

    public Camera getCamera() {
        return camera;
    }

    /** Pindahkan hero langsung ke dekat posisi X tertentu (fast-travel dari peta). */
    public void teleportNear(double targetX) {
        if (hero == null) {
            return;
        }
        double clamped = Math.max(120, Math.min(worldWidth - 120, targetX - 180));
        hero.teleport(clamped);
        hero.layout();
        camera.snapTo(hero.getX());
        world.setTranslateX(-camera.getX());
        markerLayer.setTranslateX(-camera.getX());
    }

    public abstract void onEnter();

    private void buildNightLayer() {
        nightLayer.setMouseTransparent(true);
        // senja/fajar: rona jingga (multiply) + cahaya hangat di langit atas
        Rectangle duskTint = new Rectangle(MilkiApp.WIDTH, MilkiApp.HEIGHT, Color.web("#f2a072"));
        duskTint.setBlendMode(BlendMode.MULTIPLY);
        Rectangle duskGlow = new Rectangle(MilkiApp.WIDTH, MilkiApp.HEIGHT);
        duskGlow.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(120, 60, 130, 0.35)), new Stop(0.35, Color.rgb(255, 140, 90, 0.25)),
                new Stop(0.7, Color.rgb(255, 140, 90, 0.0))));
        duskNodes.add(duskTint);
        duskNodes.add(duskGlow);

        // malam: tint biru (multiply) + bintang + bulan
        Rectangle tint = new Rectangle(MilkiApp.WIDTH, MilkiApp.HEIGHT, Color.web("#3c4fa8"));
        tint.setBlendMode(BlendMode.MULTIPLY);
        Rectangle glow = new Rectangle(MilkiApp.WIDTH, MilkiApp.HEIGHT);
        glow.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(20, 30, 90, 0.35)), new Stop(0.6, Color.rgb(20, 30, 90, 0.0))));
        nightNodes.add(tint);
        nightNodes.add(glow);
        Random rnd = new Random(11);
        for (int i = 0; i < 70; i++) {
            Circle star = new Circle(rnd.nextDouble() * MilkiApp.WIDTH, rnd.nextDouble() * 200,
                    0.8 + rnd.nextDouble() * 1.8, Color.rgb(255, 255, 240, 0.5 + rnd.nextDouble() * 0.5));
            nightNodes.add(star);
        }
        Circle moon = new Circle(470, 110, 34, Color.web("#f6f1d6"));
        Circle bite = new Circle(490, 98, 32);
        Shape crescent = Shape.subtract(moon, bite);
        crescent.setFill(Color.web("#f6f1d6"));
        crescent.setEffect(new javafx.scene.effect.GaussianBlur(1.2));
        nightNodes.add(crescent);
        // Opasitas diatur per node (bukan per Pane): Pane beropasitas < 1 dirender terpisah sehingga
        // MULTIPLY tidak lagi bercampur dengan latar di bawahnya.
        nightLayer.getChildren().addAll(duskNodes);
        nightLayer.getChildren().addAll(nightNodes);
        applySky(0, 0);
    }

    private void applySky(double nightAmount, double duskAmount) {
        for (Node n : duskNodes) {
            n.setOpacity(duskAmount);
            n.setVisible(duskAmount > 0.001);
        }
        for (Node n : nightNodes) {
            n.setOpacity(nightAmount);
            n.setVisible(nightAmount > 0.001);
        }
    }

    /**
     * Kunci warna langit per menit hari: {menit, malam, senja}. Fase mengikuti jam bundar di HUD
     * (malam &lt; 05:00 / ≥ 19:30, senja/fajar 05:00–07:30 & 17:00–19:30, siang di antaranya).
     */
    private static final double[][] SKY_KEYS = {
        {0, 1, 0}, {5 * 60, 1, 0}, {6 * 60, 0.35, 0.65}, {7.5 * 60, 0, 0},
        {17 * 60, 0, 0}, {18.5 * 60, 0.1, 1}, {19.5 * 60, 1, 0}, {24 * 60, 1, 0}
    };

    /** Langit mengikuti jam: transisi halus siang → senja → malam → fajar. */
    private void updateSky() {
        double m = ctx.state().getMinuteOfDay();
        for (int i = 1; i < SKY_KEYS.length; i++) {
            double[] a = SKY_KEYS[i - 1];
            double[] b = SKY_KEYS[i];
            if (m <= b[0]) {
                double t = b[0] == a[0] ? 1 : (m - a[0]) / (b[0] - a[0]);
                applySky(a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t);
                return;
            }
        }
    }

    /** Tandai suasana malam (dipakai alur pulang ke farm). Tampilan langit sendiri mengikuti jam. */
    public void setNight(boolean night) {
        this.night = night;
        updateSky();
    }

    public boolean isNight() {
        return night;
    }

    public void onExit() {
        setHovered(null);
        ctx.ui().closeAll();
    }

    // ------------------------------------------------------------------ world building
    /** Bersihkan dunia dan bangun langit, parallax, tanah, dan jalan untuk lokasi. */
    protected void buildBackdrop(Location loc) {
        entities.clear();
        world.getChildren().clear();
        parallaxHolder.getChildren().clear();
        parallax.clear();
        foreground.getChildren().clear();
        foregroundBlocked = new ArrayList<>();
        markerLayer.getChildren().clear();
        markers.clear();
        markerTypes.clear();
        hovered = null;

        double w = loc.width();
        worldWidth = w;
        camera.setWorldWidth(w);
        sky.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, loc.skyTop()), new Stop(1, loc.skyBottom())));

        Image farImg = loc.farBackground() == null ? null : ctx.assets().cleanedBackground(loc.farBackground());
        Image nearImg = loc.nearBackground() == null ? null : ctx.assets().cleanedBackground(loc.nearBackground());
        if (farImg != null && loc.nearBackground() == null) {
            double[] range = Assets.tileRange(loc.farBackground());
            ParallaxLayer whole = ParallaxLayer.fromImage(farImg, range[0], range[1], 0, farImg.getHeight(), 1.0, w,
                    MilkiApp.WIDTH);
            parallax.add(whole);
            parallaxHolder.getChildren().add(whole.getNode());
            addForegroundOverlay(loc, range, w);
            return;
        }
        if (farImg != null && nearImg != null) {
            ParallaxLayer far = ParallaxLayer.fromImage(farImg, 0, BG_SPLIT_Y, 0.3, w, MilkiApp.WIDTH);
            ParallaxLayer near = ParallaxLayer.fromImage(nearImg, BG_SPLIT_Y, nearImg.getHeight(), 1.0, w,
                    MilkiApp.WIDTH);
            parallax.add(far);
            parallax.add(near);
            parallaxHolder.getChildren().addAll(far.getNode(), near.getNode());
            return;
        }
        // Cadangan bila gambar latar tidak ada: bukit, tanah, dan jalan dari Shape.
        ParallaxLayer far = ParallaxLayer.hills(0.2, w, MilkiApp.WIDTH, 180, 340,
                loc.hills().deriveColor(0, 0.6, 1.15, 1), loc.id().ordinal() * 31L + 1);
        ParallaxLayer near = ParallaxLayer.hills(0.5, w, MilkiApp.WIDTH, 300, 200,
                loc.hills(), loc.id().ordinal() * 31L + 2);
        parallax.add(far);
        parallax.add(near);
        parallaxHolder.getChildren().addAll(far.getNode(), near.getNode());

        Rectangle ground = new Rectangle(0, GROUND_Y, w, MilkiApp.HEIGHT - GROUND_Y);
        ground.setFill(loc.grass());
        Rectangle road = new Rectangle(0, 574, w, 28);
        road.setFill(Color.web("#cdc07b"));
        world.getChildren().addAll(ground, road);
    }

    /**
     * Lapisan depan (mis. batang pohon hutan) di atas hero, dengan tata letak parallax yang sama persis dengan latar.
     * Sekaligus menghitung rentang X dunia yang tertutup, supaya warga/bahan/papan bisa digeser dari sana.
     */
    private void addForegroundOverlay(Location loc, double[] range, double w) {
        String front = Assets.foregroundOverlay(loc.farBackground());
        Image frontImg = front == null ? null : ctx.assets().image(front);
        if (frontImg == null) {
            return;
        }
        ParallaxLayer fg = ParallaxLayer.fromImage(frontImg, range[0], range[1], 0, frontImg.getHeight(), 1.0, w,
                MilkiApp.WIDTH);
        parallax.add(fg);
        foreground.getChildren().add(fg.getNode());
        double scale = MilkiApp.WIDTH / frontImg.getWidth();
        // baris gambar yang ditempati sosok berdiri (kepala warga tertinggi sampai dasar sepeda)
        foregroundBlocked = ParallaxLayer.opaqueRanges(frontImg, range[0], range[1], (NPC_BASE - 170) / scale,
                HERO_BASE / scale, 1.0, w, MilkiApp.WIDTH);
    }

    /**
     * Geser entity ke tempat terdekat yang tidak tertutup lapisan depan (pohon). Tidak berbuat apa-apa bila lokasi
     * ini tidak punya lapisan depan.
     */
    protected void avoidForeground(Entity e) {
        if (foregroundBlocked.isEmpty()) {
            return;
        }
        double half = e.width() / 2 + 12;
        for (double d = 0; d <= 800; d += 4) {
            for (int sign : new int[] {1, -1}) {
                double x = e.getX() + sign * d;
                if (x < 70 || x > worldWidth - 70) {
                    continue;
                }
                boolean clear = true;
                for (double[] r : foregroundBlocked) {
                    if (x + half > r[0] && x - half < r[1]) {
                        clear = false;
                        break;
                    }
                }
                if (clear) {
                    e.setX(x);
                    e.layout();
                    return;
                }
            }
        }
    }

    protected <T extends Entity> T addEntity(T e) {
        entities.add(e);
        world.getChildren().add(e.getView());
        e.layout();
        return e;
    }

    protected void addHero(double x, double minX, double maxX) {
        hero = new Hero(ctx, x, HERO_BASE);
        hero.setBounds(minX, maxX);
        world.getChildren().add(hero.getView());
        hero.layout();
        camera.snapTo(x);
    }

    // ------------------------------------------------------------------ loop
    public void update(double dt) {
        for (Entity e : entities) {
            e.update(dt);
            e.layout();
        }
        if (hero != null) {
            // Panah ←/→ atau A/D; diabaikan saat dialog/panel terbuka (mis. sedang mengetik kode).
            boolean blocked = ctx.ui() == null || ctx.ui().isModalOpen() || ctx.scenes().isTransitioning();
            int dir = blocked ? 0 : Input.horizontal();
            if (dir != 0) {
                ctx.ui().actionMenu().hide();
            }
            hero.setInputDir(dir);
            hero.update(dt);
            hero.layout();
            camera.follow(hero.getX(), dt);
        }
        world.setTranslateX(-camera.getX());
        markerLayer.setTranslateX(-camera.getX());
        updateSky();
        time += dt;
        updateMarkers();
        for (ParallaxLayer p : parallax) {
            p.update(camera.getX());
        }
        updateHover();
        updateAutoClick(dt);
    }

    /** Aksesibilitas "Auto click on animals": kursor diam di atas hewan selama AUTO_CLICK_DELAY detik = klik. */
    private static final double AUTO_CLICK_DELAY = 0.8;
    private double dwell;
    private boolean dwellFired;

    private void updateAutoClick(double dt) {
        if (!com.oops.core.Settings.get().isAutoClickAnimals() || !(hovered instanceof com.oops.entity.Cow)
                || hero == null || ctx.ui().isModalOpen() || ctx.scenes().isTransitioning()) {
            dwell = 0;
            return;
        }
        dwell += dt;
        if (!dwellFired && dwell >= AUTO_CLICK_DELAY) {
            dwellFired = true;
            ctx.ui().actionMenu().hide();
            hovered.onClick(this);
        }
    }

    // ------------------------------------------------------------------ markers
    private void updateMarkers() {
        boolean hide = ctx.ui() != null && ctx.ui().isModalOpen();
        for (Entity e : entities) {
            Entity.Marker type = e.isActive() && !hide ? e.marker() : Entity.Marker.NONE;
            if (type != markerTypes.get(e)) {
                Node old = markers.remove(e);
                if (old != null) {
                    markerLayer.getChildren().remove(old);
                }
                markerTypes.put(e, type);
                Node n = switch (type) {
                    case ARROW -> Icons.markerArrow();
                    case ALERT -> Icons.markerAlert();
                    case EXIT -> Icons.markerExit();
                    case CODE -> Icons.markerCode();
                    case NONE -> null;
                };
                if (n != null) {
                    markers.put(e, n);
                    markerLayer.getChildren().add(n);
                }
            }
            Node n = markers.get(e);
            if (n != null) {
                double bob = Math.sin(time * 3 + e.getX() * 0.01) * 4;
                double w = n.getLayoutBounds().getWidth();
                double h = n.getLayoutBounds().getHeight();
                n.setLayoutX(e.getX() - w / 2);
                n.setLayoutY(e.getBaseY() - e.markerHeight() - h - 10 + bob);
            }
        }
    }

    // ------------------------------------------------------------------ input
    private void handleMouseClicked(MouseEvent e) {
        if (e.getButton() != MouseButton.PRIMARY || hero == null) {
            return;
        }
        if (ctx.scenes().isTransitioning() || ctx.ui().isModalOpen()) {
            return;
        }
        ctx.ui().actionMenu().hide();
        handleClick(e.getX(), e.getY());
    }

    /** Hit-test entity (yang paling depan dulu); jika tidak kena, hero bergerak ke X yang diklik. */
    protected void handleClick(double screenX, double screenY) {
        double wx = camera.toWorldX(screenX);
        Entity hit = hitTest(wx, screenY);
        if (hit != null) {
            hit.onClick(this);
        } else {
            hero.moveTo(wx, null);
        }
    }

    protected Entity hitTest(double wx, double wy) {
        for (int i = entities.size() - 1; i >= 0; i--) {
            Entity e = entities.get(i);
            if (e.isClickable() && e.contains(wx, wy)) {
                return e;
            }
        }
        return null;
    }

    private void updateHover() {
        if (mouseX < 0 || ctx.ui() == null || ctx.ui().isModalOpen() || ctx.scenes().isTransitioning()) {
            setHovered(null);
            return;
        }
        setHovered(hitTest(camera.toWorldX(mouseX), mouseY));
        if (hovered != null) {
            hoverLabel.setLayoutX(Math.min(mouseX + 16, MilkiApp.WIDTH - 260));
            hoverLabel.setLayoutY(Math.max(mouseY - 30, 70));
        }
    }

    private void setHovered(Entity e) {
        if (e == hovered) {
            if (e != null) {
                hoverLabel.setText(e.hoverText());
            }
            return;
        }
        if (hovered != null) {
            hovered.setHighlighted(false);
        }
        hovered = e;
        if (e != null) {
            e.setHighlighted(true);
            String t = e.hoverText();
            hoverLabel.setText(t);
            hoverLabel.setVisible(t != null);
        } else {
            hoverLabel.setVisible(false);
        }
        dwell = 0;
        dwellFired = false;
        applyCursor();
    }

    /** Kursor tangan saat di atas entity; dengan "Bigger cursor" kursor sistem disembunyikan (lihat CursorOverlay). */
    private void applyCursor() {
        boolean hand = hovered != null;
        root.getProperties().put(com.oops.ui.CursorOverlay.WANTS_HAND, hand);
        if (com.oops.core.Settings.get().isBiggerCursor()) {
            root.setCursor(Cursor.NONE);
        } else {
            root.setCursor(hand ? Cursor.HAND : Cursor.DEFAULT);
        }
    }
}
