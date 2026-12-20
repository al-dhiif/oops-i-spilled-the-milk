package com.oops.ui;

import com.oops.core.Assets;
import com.oops.core.GameContext;
import com.oops.core.GameState;
import com.oops.data.Quest;
import com.oops.data.ResourceType;
import com.oops.puzzle.CodeChallenge;
import com.oops.puzzle.Curriculum;
import com.oops.scene.GameScene;
import com.oops.scene.TravelScene;
import com.oops.world.Location;
import com.oops.world.RouteNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.BiConsumer;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;

/**
 * Peta perkamen berbentuk graf: tiap warga/tempat penting adalah satu simpul,
 * dihubungkan jalan bertipe
 * (Biasa, Tanah, Pasir, Batu). Panel info memuat cerita tempat, karakter,
 * materi Java yang diajarkan,
 * ban yang dianjurkan, dan biaya perjalanan. Mode lihat (tombol HUD) atau mode
 * pilih (di persimpangan Plains).
 * Latar peta memakai aset {@code Map_Valley_Illustrated.png}; bila aset hilang,
 * peta digambar dari kode.
 */
public class MapPanel extends StackPane {

    private static final Color INK = Color.web("#2e2418");
    private static final double MAP_W = 760;
    private static final double MAP_H = 520;
    private static final double PIN_R = 27;

    /** Jenis jalan: nama, ban yang dianjurkan, dan gaya garisnya di peta. */
    private enum Road {
        BASIC("JALAN BIASA", "Biasa", "Ban Biasa", Color.web("#5b4630")),
        DIRT("JALAN TANAH", "Tanah", "Ban Tanah", Color.web("#2f8a3e"), 12, 7),
        SAND("JALAN PASIR", "Pasir", "Ban Pasir", Color.web("#3f9bd6"), 3, 7),
        ROCK("JALAN BATU", "Batu", "Ban Anti-Selip", Color.web("#e3b02e"), 15, 6);

        final String title;
        final String legend;
        final String tire;
        final Color color;
        final double[] dash;

        Road(String title, String legend, String tire, Color color, double... dash) {
            this.title = title;
            this.legend = legend;
            this.tire = tire;
            this.color = color;
            this.dash = dash;
        }

        void style(Shape s, double width) {
            s.setStroke(color);
            s.setStrokeWidth(width);
            s.setStrokeLineCap(dash.length > 0 && dash[0] < 5 ? StrokeLineCap.ROUND : StrokeLineCap.BUTT);
            s.getStrokeDashArray().clear();
            for (double d : dash) {
                s.getStrokeDashArray().add(d);
            }
        }
    }

    /**
     * Satu simpul peta. {@code worldX} = posisi X di lokasi side-scroll (hero
     * muncul dekat sini bila memilih
     * simpul ini di persimpangan); (x, y) = posisi di kanvas peta; {@code road} =
     * jalan yang menuju simpul ini.
     */
    private record Place(String id, String tag, String name, String npc, String role, Location.Id loc,
            double worldX, double x, double y, String portrait, Road road, String blurb) {
    }

    private record Edge(String a, String b, Road road, double bend) {
    }

    /*
     * Koordinat (x, y) disesuaikan dengan aset Map_Valley_Illustrated (1090x746,
     * diskalakan 0.697 ke 760x520):
     * FARM = lumbung merah & ladang di tengah, PLAINS = padang bunga di bawah/kiri
     * bawah + jembatan,
     * SEASIDE = kafe di utara & dermaga danau di kanan atas, FOREST = hutan lebat
     * di kiri atas.
     * Total 9 karakter: Farm 2, Plains 3, Seaside 2, Forest 2.
     */
    private static final List<Place> PLACES = List.of(
            new Place("farm", "Farm", "Peternakan Lembah Hijau", Curriculum.FARMER, "Petani, pemandu Buka Buku Sakti",
                    Location.Id.FARM, 1840, 558, 174, Assets.FARMER, Road.BASIC,
                    "Rumah warisan Kakek. Rawat Milki, panen rumput, lalu mulai bersepeda mengantar susu."),
            new Place("milki", "Milki", "Padang Gembala Milki", GameState.MILKI, "Sapi perah kesayangan",
                    Location.Id.FARM, 720, 453, 307, Assets.COW_IDLE, Road.BASIC,
                    "Milki merumput di samping ladang. Elus, beri rumput, lalu perah susunya setiap pagi."),
            new Place("bus", "Halte Bus", "Halte Bus Padang Rumput", Curriculum.BUS_DRIVER, "Penumpang di halte bus",
                    Location.Id.PLAINS, 1440, 390, 404, Assets.BUS_DRIVER, Road.BASIC,
                    "Penumpang santai yang menunggu bus di halte. Dari sini ia membantumu menghitung muatan keranjang sepeda."),
            new Place("grandma", "Grandma Yuma", "Toko Roti Grandma Yuma", GameState.GRANDMA, "Pemilik toko roti",
                    Location.Id.PLAINS, 2960, 175, 400, Assets.GRANDMA, Road.BASIC,
                    "Pelanggan pertamamu. Puding susu Grandma Yuma hanya enak kalau susunya segar."),
            new Place("yoyo", "Yoyo", "Bengkel Rakit Yoyo", GameState.YOYO, "Montir bengkel",
                    Location.Id.PLAINS, 3600, 279, 330, Assets.MECHANIC, Road.DIRT,
                    "Ujung Padang Rumput, dekat jembatan. Ban Anti-Selip dan Keranjang Pendingin dirakit di bengkel Yoyo."),
            new Place("hermit", "Pertapa", "Gubuk Sang Pertapa", GameState.HERMIT, "Pertapa hutan",
                    Location.Id.FOREST, 850, 150, 160, Assets.HERMIT, Road.DIRT,
                    "Hutan Kabut jarang kedatangan tamu. Kabutnya menuntut sepeda yang bisa memilih jalur sendiri."),
            new Place("brinelle", "Brinelle", "Rumpun Jamur Brinelle", "Brinelle", "Penjaga jamur",
                    Location.Id.FOREST, 2300, 272, 72, Assets.BRINELLE, Road.ROCK,
                    "Jalur batu yang licin saat hujan. Brinelle mengajarkan mengulang pekerjaan dengan for."),
            new Place("chowder", "Chowder", "Kafe Chowder", GameState.BARISTA, "Barista",
                    Location.Id.SEASIDE, 790, 481, 80, Assets.BARISTA, Road.SAND,
                    "Kafe kecil di tepi sungai. Latte tanpa susu segar? Mustahil."),
            new Place("fisherman", "Nelayan", "Bangku Nelayan", GameState.FISHERMAN, "Nelayan",
                    Location.Id.SEASIDE, 3330, 690, 132, Assets.FISHERMAN, Road.SAND,
                    "Dermaga di tepi danau. Si nelayan duduk di bangku ikan sambil membaca ombak sebelum melaut."));

    private static final List<Edge> EDGES = List.of(
            new Edge("milki", "farm", Road.BASIC, 18),
            new Edge("farm", "bus", Road.BASIC, -22),
            new Edge("bus", "grandma", Road.BASIC, 18),
            new Edge("grandma", "yoyo", Road.DIRT, -18),
            new Edge("yoyo", "hermit", Road.DIRT, 22),
            new Edge("hermit", "brinelle", Road.ROCK, -24),
            new Edge("yoyo", "chowder", Road.SAND, 24),
            new Edge("chowder", "fisherman", Road.SAND, -22));

    private final UiRoot ui;
    private final GameContext ctx;
    private final Map<Location.Id, Location> locations = new EnumMap<>(Location.Id.class);
    private final Pane mapArea = new Pane();
    private final Group world = new Group();
    private final Pane roadLayer = new Pane();
    private final Pane nodeLayer = new Pane();
    private final VBox info = new VBox(7);
    private final Label hint = new Label();

    private String baseHint = "";
    private String selected = "farm";
    private Set<String> selectable = new HashSet<>();
    private Set<String> locked = new HashSet<>();
    private BiConsumer<RouteNode, Double> onChoose;

    public MapPanel(UiRoot ui, GameContext ctx) {
        this.ui = ui;
        this.ctx = ctx;
        locations.put(Location.Id.FARM, Location.farm());
        for (Location.Id id : new Location.Id[] { Location.Id.PLAINS, Location.Id.SEASIDE, Location.Id.FOREST }) {
            locations.put(id, ctx.routes().byId(id).location());
        }
        setPrefSize(1140, 600);
        setMaxSize(1140, 600);

        mapArea.setPrefSize(MAP_W, MAP_H);
        mapArea.setMinSize(MAP_W, MAP_H);
        mapArea.setMaxSize(MAP_W, MAP_H);
        Rectangle clip = new Rectangle(MAP_W, MAP_H);
        clip.setArcWidth(24);
        clip.setArcHeight(24);
        mapArea.setClip(clip);
        mapArea.setStyle("-fx-background-color: #c9b26a;");
        mapArea.getChildren().add(world);
        drawTerrain();
        world.getChildren().addAll(roadLayer, nodeLayer);
        addFixedOverlays();

        info.setPrefWidth(300);
        info.setMinWidth(300);
        info.setAlignment(Pos.TOP_CENTER);
        hint.setStyle(Styles.SMALL);
        hint.setWrapText(true);
        info.setMaxHeight(MAP_H);
        info.setPrefHeight(MAP_H);
        HBox content = new HBox(22, mapArea, info);
        content.setAlignment(Pos.CENTER);
        content.setMaxHeight(MAP_H);

        // tab hanya aktif di mode lihat; saat memilih jalur di persimpangan tab dikunci
        Node tabs = PanelKit.tabBar(ui, PanelKit.Tab.MAP, this::close, () -> onChoose == null);

        getChildren().addAll(PanelKit.frame(), content, tabs);
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    // ------------------------------------------------------------------ open/close
    /** Mode lihat (tombol peta di HUD): pemain juga bisa langsung menuju simpul wilayah yang sudah terbuka. */
    public void openView() {
        selectable = new HashSet<>();
        for (Place p : PLACES) {
            if (ctx.state().isActUnlocked(locations.get(p.loc()).requiredAct())) {
                selectable.add(p.id());
            }
        }
        onChoose = null;
        selected = currentPlace().id();
        baseHint = "Arahkan kursor ke tokoh untuk melihat info, lalu klik langsung tokoh yang terbuka untuk menuju ke lokasinya.";
        openInternal();
    }

    /**
     * Mode pilih jalur di persimpangan. {@code choose} menerima node rute tujuan
     * dan posisi X awal hero
     * (dekat warga yang dipilih).
     */
    public void openChoice(List<RouteNode> options, BiConsumer<RouteNode, Double> choose) {
        selectable = new HashSet<>();
        for (RouteNode n : options) {
            if (ctx.state().isActUnlocked(n.location().requiredAct())) {
                for (Place p : PLACES) {
                    if (p.loc() == n.location().id()) {
                        selectable.add(p.id());
                    }
                }
            }
        }
        onChoose = choose;
        selected = firstSelectable(options);
        baseHint = "Persimpangan! Klik langsung tokoh di wilayah yang terbuka untuk menuju ke sana.";
        openInternal();
    }

    private String firstSelectable(List<RouteNode> options) {
        for (Place p : PLACES) {
            if (selectable.contains(p.id())) {
                return p.id();
            }
        }
        for (Place p : PLACES) {
            if (p.loc() == options.get(0).location().id()) {
                return p.id();
            }
        }
        return "farm";
    }

    private void openInternal() {
        ui.closePanels();
        locked = new HashSet<>();
        for (Place p : PLACES) {
            if (!ctx.state().isActUnlocked(locations.get(p.loc()).requiredAct())) {
                locked.add(p.id());
            }
        }
        rebuildMap();
        rebuildInfo();
        setVisible(true);
        toFront();
        ui.refreshModal();
    }

    public void close() {
        setVisible(false);
        ui.refreshModal();
    }

    public boolean isOpen() {
        return isVisible();
    }

    /**
     * Pindahkan hero langsung ke lokasi tokoh yang diklik di peta, hanya jika wilayah (Act)-nya sudah terbuka.
     * Bila berangkat dari Peternakan ke luar, susu dari gudang otomatis dimuat ke keranjang sepeda.
     */
    private void travelTo(Place p) {
        Location loc = locations.get(p.loc());
        if (locked.contains(p.id()) || !selectable.contains(p.id())
                || !ctx.state().isActUnlocked(loc.requiredAct())) {
            selected = p.id();
            rebuildRoads();
            rebuildInfo();
            ctx.ui().hud().toast("Wilayah " + loc.displayName() + " masih terkunci (Act "
                    + loc.requiredAct().number() + ")! Selesaikan Act "
                    + ctx.state().currentAct().number() + " terlebih dahulu.");
            return;
        }
        RouteNode node = ctx.routes().byId(p.loc());
        BiConsumer<RouteNode, Double> c = onChoose;
        close();
        if (c != null) {
            if (node != null) {
                c.accept(node, p.worldX());
            }
            return;
        }
        if (p.loc() == Location.Id.FARM) {
            if (ctx.scenes().getCurrent() == ctx.farmScene()) {
                ctx.farmScene().teleportNear(p.worldX());
            } else {
                ctx.farmScene().setNextSpawnX(p.worldX());
                ctx.returnToFarm();
            }
            return;
        }
        if (node != null) {
            boolean fromFarm = ctx.scenes().getCurrent() == ctx.farmScene();
            int loaded = fromFarm ? ctx.state().loadMilkForTrip() : 0;
            if (fromFarm) {
                ctx.state().setMinuteOfDay(Math.max(ctx.state().getMinuteOfDay(), 7 * 60));
            }
            if (ctx.scenes().getCurrent() instanceof TravelScene ts
                    && ts.getNode() != null && ts.getNode().location().id() == p.loc()) {
                ts.teleportNear(p.worldX());
            } else {
                ctx.scenes().switchTo(ctx.travelScene(), () -> ctx.travelScene().load(node, p.worldX()));
            }
            if (loaded > 0) {
                ctx.ui().hud().toast("Memuat " + loaded + " botol susu & menuju " + p.name() + "!");
            } else {
                ctx.ui().hud().toast("Menuju " + p.name() + "...");
            }
        }
    }

    private static Place place(String id) {
        for (Place p : PLACES) {
            if (p.id().equals(id)) {
                return p;
            }
        }
        return PLACES.get(0);
    }

    /**
     * Simpul terdekat dengan posisi hero saat ini (Farm bila sedang di peternakan).
     */
    private Place currentPlace() {
        GameScene s = ctx.scenes().getCurrent();
        if (s instanceof TravelScene t && t.getNode() != null && t.getHero() != null) {
            Place best = null;
            double bestDist = Double.MAX_VALUE;
            for (Place p : PLACES) {
                if (p.loc() == t.getNode().location().id()) {
                    double d = Math.abs(t.getHero().getX() - p.worldX());
                    if (d < bestDist) {
                        bestDist = d;
                        best = p;
                    }
                }
            }
            if (best != null) {
                return best;
            }
        }
        return PLACES.get(0);
    }

    // ------------------------------------------------------------------ gambar
    // peta (sekali)
    private void drawTerrain() {
        Image art = ctx().image(Assets.MAP_ILLUSTRATED);
        if (art != null) {
            ImageView bg = new ImageView(art);
            bg.setFitWidth(MAP_W);
            bg.setFitHeight(MAP_H);
            bg.setSmooth(true);
            bg.setMouseTransparent(true);
            world.getChildren().add(bg);
        } else {
            drawFallbackTerrain();
        }

        // bingkai putus-putus + papan wilayah (Act)
        Rectangle frame = new Rectangle(8, 8, MAP_W - 16, MAP_H - 16);
        frame.setArcWidth(22);
        frame.setArcHeight(22);
        frame.setFill(null);
        frame.setStroke(Color.web("#8a6a3a"));
        frame.setStrokeWidth(2.5);
        frame.getStrokeDashArray().addAll(10.0, 7.0);
        frame.setMouseTransparent(true);
        world.getChildren().add(frame);
        world.getChildren().addAll(
                plate("HUTAN KABUT", "Act 2", 22, 22),
                plate("SIMPANG SUNGAI", "Act 2", 590, 18),
                plate("PETERNAKAN", "Act 1", 600, 236),
                plate("DESA PADANG RUMPUT", "Act 1", 300, 470));
    }

    /**
     * Peta gambar-kode lama, dipakai hanya bila aset peta tidak ditemukan (aturan:
     * jangan crash).
     */
    private void drawFallbackTerrain() {
        Rectangle paper = new Rectangle(MAP_W, MAP_H);
        paper.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#efe0b2")), new Stop(1, Color.web("#d9c28b"))));
        world.getChildren().add(paper);

        // wilayah berwarna lembut
        world.getChildren().addAll(
                region(190, 170, 205, 150, "#6f9a58", 0.42),
                region(440, 440, 300, 105, "#a9c85f", 0.42),
                region(645, 335, 110, 90, "#c3cf6e", 0.55),
                region(500, 190, 190, 125, "#efdca0", 0.75));

        // danau + sungai (melewati persimpangan Simpang Sungai)
        Ellipse lake = new Ellipse(690, 55, 120, 80);
        lake.setFill(Color.web("#86bfd0"));
        lake.setStroke(Color.web("#4f8ea3"));
        lake.setStrokeWidth(3);
        Path river = new Path(new MoveTo(660, 100),
                new CubicCurveTo(600, 200, 560, 300, 470, 335),
                new CubicCurveTo(360, 375, 290, 320, 190, 330));
        river.setFill(null);
        river.setStroke(Color.web("#86bfd0"));
        river.setStrokeWidth(15);
        river.setStrokeLineCap(StrokeLineCap.ROUND);
        Path riverEdge = new Path(river.getElements());
        riverEdge.setFill(null);
        riverEdge.setStroke(Color.web("#4f8ea3"));
        riverEdge.setStrokeWidth(19);
        riverEdge.setStrokeLineCap(StrokeLineCap.ROUND);
        world.getChildren().addAll(riverEdge, river, lake);

        // bukit di utara
        Random rnd = new Random(7);
        for (int i = 0; i < 12; i++) {
            double hx = 320 + rnd.nextDouble() * 170;
            double hy = 30 + rnd.nextDouble() * 55;
            Path hill = new Path(new MoveTo(hx - 16, hy), new QuadCurveTo(hx, hy - 20, hx + 16, hy));
            hill.setFill(null);
            hill.setStroke(Color.web("#9a8556"));
            hill.setStrokeWidth(2.5);
            world.getChildren().add(hill);
        }
        // pohon hutan
        for (int i = 0; i < 80; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double rr = Math.sqrt(rnd.nextDouble());
            double tx = 190 + Math.cos(ang) * 195 * rr;
            double ty = 170 + Math.sin(ang) * 145 * rr;
            if (nearPlace(tx, ty, 50) || tx < 12 || ty < 14) {
                continue;
            }
            Polygon tree = new Polygon(tx, ty - 13, tx - 8, ty + 4, tx + 8, ty + 4);
            tree.setFill(Color.web(rnd.nextBoolean() ? "#4d7a40" : "#5d8c4a"));
            tree.setStroke(Color.web("#2f5a2c"));
            tree.setStrokeWidth(1);
            world.getChildren().add(tree);
        }
        // semak padang rumput
        for (int i = 0; i < 40; i++) {
            double bx = 150 + rnd.nextDouble() * 580;
            double by = 395 + rnd.nextDouble() * 105;
            if (nearPlace(bx, by, 48)) {
                continue;
            }
            Circle bush = new Circle(bx, by, 4 + rnd.nextDouble() * 2, Color.web("#86ad52"));
            bush.setStroke(Color.web("#5d8338"));
            world.getChildren().add(bush);
        }
        // petak ladang dekat Farm
        for (int i = 0; i < 3; i++) {
            Rectangle field = new Rectangle(590 + i * 34, 372, 26, 42);
            field.setFill(Color.web("#b3bd5b"));
            field.setStroke(Color.web("#8d9640"));
            world.getChildren().add(field);
        }
    }

    private static Shape region(double cx, double cy, double rx, double ry, String color, double alpha) {
        Ellipse e = new Ellipse(cx, cy, rx, ry);
        e.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(color, alpha)), new Stop(0.7, Color.web(color, alpha * 0.8)),
                new Stop(1, Color.web(color, 0))));
        e.setMouseTransparent(true);
        return e;
    }

    private static boolean nearPlace(double x, double y, double r) {
        for (Place p : PLACES) {
            if (Math.hypot(p.x() - x, p.y() - y) < r) {
                return true;
            }
        }
        return false;
    }

    /**
     * Papan nama wilayah (kayu gelap, tulisan krem) dengan keterangan Act di
     * bawahnya.
     */
    private static Node plate(String name, String sub, double x, double y) {
        Label n = new Label(name);
        n.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #fff3d6;");
        Label s = new Label(sub);
        s.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e3c88a;");
        VBox box = new VBox(0, n, s);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #2e2418, #6b4423; -fx-background-insets: 0, 2;"
                + "-fx-background-radius: 10, 8; -fx-padding: 3 12 4 12; -fx-opacity: 0.92;");
        box.setLayoutX(x);
        box.setLayoutY(y);
        box.setMouseTransparent(true);
        return box;
    }

    /** Elemen tetap: kompas dan legenda jenis jalan. */
    private void addFixedOverlays() {
        Node compass = compass();
        compass.setLayoutX(MAP_W - 78);
        compass.setLayoutY(MAP_H - 80);
        compass.setMouseTransparent(true);

        VBox legend = new VBox(4);
        for (Road r : Road.values()) {
            Line l = new Line(0, 0, 34, 0);
            r.style(l, 5);
            Label t = new Label(r.legend);
            t.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
            HBox row = new HBox(8, l, t);
            row.setAlignment(Pos.CENTER_LEFT);
            legend.getChildren().add(row);
        }
        legend.setStyle("-fx-background-color: rgba(241,230,198,0.88); -fx-background-radius: 10;"
                + "-fx-border-color: #8a6a3a; -fx-border-radius: 10; -fx-padding: 6 12;");
        legend.setLayoutX(18);
        legend.setLayoutY(MAP_H - 108);
        legend.setMouseTransparent(true);
        mapArea.getChildren().addAll(compass, legend);
    }

    // ------------------------------------------------------------------ gambar
    // dinamis: jalan & simpul
    private void rebuildMap() {
        rebuildRoads();
        rebuildNodes();
    }

    private void rebuildRoads() {
        roadLayer.getChildren().clear();
        roadLayer.setMouseTransparent(true);
        for (Edge e : EDGES) {
            QuadCurve outline = curve(e);
            outline.setStroke(Color.web("#2e2418", 0.55));
            outline.setStrokeWidth(11);
            outline.setStrokeLineCap(StrokeLineCap.ROUND);
            QuadCurve line = curve(e);
            e.road().style(line, 6);
            roadLayer.getChildren().addAll(outline, line);
        }
        // rute dari posisimu sekarang ke simpul terpilih, disorot garis putih
        // putus-putus
        Set<String> onRoute = routeEdges(currentPlace().id(), selected);
        for (Edge e : EDGES) {
            if (onRoute.contains(e.a() + ">" + e.b()) || onRoute.contains(e.b() + ">" + e.a())) {
                QuadCurve glow = curve(e);
                glow.setStroke(Color.WHITE);
                glow.setStrokeWidth(3);
                glow.getStrokeDashArray().addAll(9.0, 8.0);
                roadLayer.getChildren().add(glow);
            }
        }
    }

    private static QuadCurve curve(Edge e) {
        Place a = place(e.a());
        Place b = place(e.b());
        double mx = (a.x() + b.x()) / 2;
        double my = (a.y() + b.y()) / 2;
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();
        double len = Math.max(1, Math.hypot(dx, dy));
        QuadCurve c = new QuadCurve(a.x(), a.y(), mx - dy / len * e.bend(), my + dx / len * e.bend(), b.x(), b.y());
        c.setFill(null);
        return c;
    }

    /** Sisi-sisi graf (format "a>b") pada jalur terpendek from → to. */
    private static Set<String> routeEdges(String from, String to) {
        Map<String, String> prev = new HashMap<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(from);
        prev.put(from, from);
        while (!queue.isEmpty()) {
            String cur = queue.poll();
            for (Edge e : EDGES) {
                String next = e.a().equals(cur) ? e.b() : e.b().equals(cur) ? e.a() : null;
                if (next != null && !prev.containsKey(next)) {
                    prev.put(next, cur);
                    queue.add(next);
                }
            }
        }
        Set<String> result = new HashSet<>();
        String cur = to;
        while (prev.containsKey(cur) && !cur.equals(from)) {
            result.add(prev.get(cur) + ">" + cur);
            cur = prev.get(cur);
        }
        return result;
    }

    private void rebuildNodes() {
        nodeLayer.getChildren().clear();
        Place here = currentPlace();
        for (Place p : PLACES) {
            boolean sel = p.id().equals(selected);
            boolean canGo = selectable.contains(p.id());
            boolean isLocked = locked.contains(p.id());
            Color ring = sel ? Color.web("#f2c94c")
                    : isLocked ? Color.web("#8a8f94")
                            : canGo ? Color.web("#6bb642") : Color.web("#f6eed2");

            Circle shadow = new Circle(p.x(), p.y() + 3, PIN_R + 6, Color.web("#000000", 0.25));
            shadow.setMouseTransparent(true);
            Node portrait = portraitCircle(p.portrait(), PIN_R, ring);
            portrait.setLayoutX(p.x() - (PIN_R + 4));
            portrait.setLayoutY(p.y() - (PIN_R + 4));
            portrait.setMouseTransparent(true);
            nodeLayer.getChildren().addAll(shadow, portrait);

            if (isLocked) {
                Circle dim = new Circle(p.x(), p.y(), PIN_R - 1, Color.web("#5a5f64", 0.5));
                dim.setMouseTransparent(true);
                Node lock = Icons.padlock(24);
                lock.setLayoutX(p.x() + 8);
                lock.setLayoutY(p.y() + 2);
                lock.setMouseTransparent(true);
                nodeLayer.getChildren().addAll(dim, lock);
            }
            if (sel || canGo) {
                Circle halo = new Circle(p.x(), p.y(), PIN_R + 8);
                halo.setFill(null);
                halo.setStroke(sel ? Color.web("#f2c94c", 0.55) : Color.web("#6bb642", 0.45));
                halo.setStrokeWidth(4);
                halo.setMouseTransparent(true);
                nodeLayer.getChildren().add(halo);
            }

            Label tag = new Label(p.tag());
            tag.setStyle("-fx-background-color: #2e2418; -fx-background-radius: 9; -fx-text-fill: #fff3d6;"
                    + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 1 9;");
            HBox tagBox = new HBox(tag);
            tagBox.setAlignment(Pos.CENTER);
            tagBox.setPrefWidth(120);
            tagBox.setLayoutX(p.x() - 60);
            tagBox.setLayoutY(p.y() + PIN_R + 6);
            tagBox.setMouseTransparent(true);
            nodeLayer.getChildren().add(tagBox);

            // hotspot klik transparan: hover untuk preview info, klik langsung untuk menuju lokasi (bila Act sudah terbuka)
            Circle hit = new Circle(p.x(), p.y(), PIN_R + 6, Color.TRANSPARENT);
            hit.setCursor(canGo && !isLocked ? Cursor.HAND : Cursor.DEFAULT);
            hit.setOnMouseEntered(ev -> {
                if (!p.id().equals(selected)) {
                    selected = p.id();
                    rebuildRoads();
                    rebuildInfo();
                }
            });
            hit.setOnMouseClicked(ev -> {
                ev.consume();
                travelTo(p);
            });
            nodeLayer.getChildren().add(hit);

            if (p.id().equals(here.id())) {
                Node pin = pin();
                pin.setLayoutX(p.x() + 14);
                pin.setLayoutY(p.y() - PIN_R - 38);
                pin.setMouseTransparent(true);
                nodeLayer.getChildren().add(pin);
            }
        }
    }

    /** Potret bundar dengan cincin warna. */
    static Node portraitCircle(String asset, double r, Color ring) {
        Circle bg = new Circle(r + 4, r + 4, r, Color.web("#cfe3e6"));
        Circle border = new Circle(r + 4, r + 4, r);
        border.setFill(null);
        border.setStroke(ring);
        border.setStrokeWidth(5);
        Circle outline = new Circle(r + 4, r + 4, r + 3);
        outline.setFill(null);
        outline.setStroke(INK);
        outline.setStrokeWidth(2);
        Group g = new Group(bg);
        Image img = ctx().image(asset);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            double scale = (r * 2.3) / Math.max(img.getWidth(), img.getHeight());
            iv.setFitWidth(img.getWidth() * scale);
            iv.setFitHeight(img.getHeight() * scale);
            iv.setLayoutX(r + 4 - iv.getFitWidth() / 2);
            iv.setLayoutY(r + 4 - iv.getFitHeight() * 0.42);
            iv.setClip(new Circle(r + 4 - iv.getLayoutX(), r + 4 - iv.getLayoutY(), r));
            g.getChildren().add(iv);
        }
        g.getChildren().addAll(border, outline);
        return g;
    }

    private static com.oops.core.AssetManager ctx() {
        return com.oops.core.AssetManager.get();
    }

    private Node pin() {
        Circle head = new Circle(14, 14, 14, Color.web("#d23b2e"));
        head.setStroke(INK);
        head.setStrokeWidth(2.5);
        Polygon tip = new Polygon(3, 20, 25, 20, 14, 40);
        tip.setFill(Color.web("#d23b2e"));
        tip.setStroke(INK);
        tip.setStrokeWidth(2.5);
        Circle dot = new Circle(14, 14, 5, Color.WHITE);
        return new Group(tip, head, dot);
    }

    // ------------------------------------------------------------------ panel info
    private void rebuildInfo() {
        info.getChildren().clear();
        Place p = place(selected);
        Location loc = locations.get(p.loc());
        GameState st = ctx.state();

        Label title = PanelKit.pill(p.name().toUpperCase(), 14);
        title.setWrapText(true);
        title.setGraphic(smallPin());
        title.setContentDisplay(javafx.scene.control.ContentDisplay.LEFT);
        title.setGraphicTextGap(8);

        Label blurb = new Label(p.blurb());
        blurb.setWrapText(true);
        blurb.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a4630; -fx-font-style: italic;");

        // ---- karakter ----
        Label name = new Label(p.npc());
        name.setStyle("-fx-font-size: 16px; -fx-text-fill: #3b2a1a; -fx-font-weight: bold;");
        VBox text = new VBox(2, name);
        Quest q = st.questFor(p.npc());
        boolean customer = q != null;
        if (customer) {
            long done = st.getCompletedQuests().stream().filter(c -> c.npcName().equals(p.npc())).count();
            text.getChildren().add(PanelKit.heartBar(done / (double) GameState.friendshipOrders(p.npc()), 130));
            Label need = new Label("Ingin " + q.milkRequired() + " susu" + (st.canDeliver(q) ? "  ✔" : ""));
            need.setStyle(Styles.SMALL + (st.canDeliver(q) ? "-fx-text-fill: #2f7a2f;" : ""));
            text.getChildren().add(need);
        } else {
            Label role = new Label(p.role());
            role.setStyle(Styles.SMALL);
            text.getChildren().add(role);
        }
        HBox person = new HBox(10, portraitCircle(p.portrait(), 22, Color.web("#f6eed2")), text);
        person.setAlignment(Pos.CENTER_LEFT);
        VBox personBox = section("KARAKTER", person);

        VBox specialBox = section("Buka Buku Sakti JAVA", specialInfo(p));

        // ---- item yang bisa dipanen di lokasi ----
        HBox items = new HBox(8);
        items.setAlignment(Pos.CENTER);
        Set<ResourceType> types = EnumSet.noneOf(ResourceType.class);
        for (Location.ResourceSpec r : loc.resources()) {
            types.add(r.type());
        }
        if (p.loc() == Location.Id.FARM) {
            types.add(ResourceType.GRASS);
        }
        for (ResourceType t : types) {
            items.getChildren().add(Icons.resource(t, 30));
        }
        Label itemsTitle = new Label("ITEMS");
        itemsTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        HBox itemRow = new HBox(12, itemsTitle, items);
        itemRow.setAlignment(Pos.CENTER);
        itemRow.setStyle("-fx-background-color: #d9c690; -fx-background-radius: 14; -fx-padding: 6 10;");

        Node trip = tripInfo(p, st);

        Button go = new Button("Let's go!");
        go.setStyle(Styles.BUTTON_BIG);
        boolean canGo = selectable.contains(p.id()) && !locked.contains(p.id());
        go.setDisable(!canGo);
        go.setOnAction(e -> travelTo(p));
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label status = new Label();
        status.setWrapText(true);
        if (locked.contains(p.id())) {
            com.oops.puzzle.Act cur = st.currentAct();
            long done = Curriculum.forAct(cur).stream().filter(c -> st.isChallengeDone(c.id())).count();
            status.setText("Terkunci (Act " + loc.requiredAct().number() + "). Selesaikan Buka Buku Sakti Act "
                    + cur.number() + " dulu: " + done + "/" + Curriculum.forAct(cur).size() + ".");
            status.setStyle("-fx-background-color: #f3d9a8; -fx-background-radius: 10; -fx-padding: 6;"
                    + "-fx-font-size: 12px; -fx-text-fill: #6b2f1a; -fx-font-weight: bold;");
        } else {
            status.setManaged(false);
            status.setVisible(false);
        }
        String tireNote = p.road() == Road.ROCK && !st.isBikeUpgradeUnlocked()
                ? "Saran: Ban Anti-Selip dirakit Yoyo (Act 3). Tidak wajib, jalur tetap bisa dilewati."
                : null;
        hint.setText(tireNote != null && onChoose == null ? tireNote : baseHint);
        // petunjuk umum disembunyikan bila sudah ada pesan "terkunci" agar panel tidak
        // meluap
        boolean showHint = !locked.contains(p.id());
        hint.setVisible(showHint);
        hint.setManaged(showHint);

        // teks yang membungkus baris tidak boleh dipotong "..." saat panel padat
        for (Label l : new Label[] { blurb, status, hint, title }) {
            l.setMinHeight(Region.USE_PREF_SIZE);
        }
        info.getChildren().addAll(title, blurb, personBox, specialBox, itemRow, trip, spacer, status, hint, go);
    }

    /**
     * Materi Java yang ditawarkan karakter ini: tantangan berikutnya, selesai, atau
     * terkunci.
     */
    private Node specialInfo(Place p) {
        GameState st = ctx.state();
        List<CodeChallenge> mine = new ArrayList<>();
        for (CodeChallenge c : Curriculum.all()) {
            if (c.giverNpc().equals(p.npc())) {
                mine.add(c);
            }
        }
        Label l;
        if (mine.isEmpty()) {
            l = new Label("Belum ada tantangan kode.");
            l.setStyle(Styles.SMALL);
        } else {
            long done = mine.stream().filter(c -> st.isChallengeDone(c.id())).count();
            CodeChallenge next = Curriculum.nextFor(p.npc(), st.currentAct(), st.getCompletedChallenges());
            if (next != null) {
                l = new Label("</> " + next.title() + "\n" + next.concept() + "  (" + done + "/" + mine.size() + ")");
                l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1f5a8a;");
            } else if (done == mine.size()) {
                l = new Label("✔ Semua tantangan selesai (" + done + "/" + mine.size() + ")");
                l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2f7a2f;");
            } else {
                int act = mine.stream().filter(c -> !st.isChallengeDone(c.id())).mapToInt(c -> c.act().number())
                        .min().orElse(1);
                l = new Label("Terbuka di Act " + act + "  (" + done + "/" + mine.size() + ")");
                l.setStyle(Styles.SMALL);
            }
        }
        l.setWrapText(true);
        return new VBox(l);
    }

    /**
     * Baris "REQUIRED" (ban) dan "COST" (jarak/waktu dari Farm). Ban hanya saran,
     * tidak pernah menghalangi.
     */
    private Node tripInfo(Place p, GameState st) {
        boolean ownsTire = p.road() != Road.ROCK || st.isBikeUpgradeUnlocked();
        Label badge = new Label(ownsTire ? "✔" : "!");
        badge.setStyle("-fx-background-color: " + (ownsTire ? "#6bb642" : "#e0a030")
                + "; -fx-background-radius: 20; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 0 6;");
        Label tire = chip(p.road().tire, badge);

        double distPx = switch (p.loc()) {
            case FARM -> 0;
            case PLAINS -> p.worldX();
            default -> locations.get(Location.Id.PLAINS).width() + p.worldX();
        };
        int minutes = (int) Math.round(distPx / GameState.PX_PER_MINUTE);
        Label dist = chip(String.format("%.1f km", distPx / 1000.0), null);
        Label time = chip(String.format("%d:%02d", minutes / 60, minutes % 60), null);

        Label roadChip = new Label(p.road().title);
        roadChip.setStyle("-fx-background-color: #2e2418; -fx-background-radius: 14; -fx-text-fill: #f6e7c8;"
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 3 12;");
        HBox roadRow = new HBox(8, label("ROAD"), roadChip);
        roadRow.setAlignment(Pos.CENTER_LEFT);
        HBox req = new HBox(8, label("REQUIRED"), tire);
        req.setAlignment(Pos.CENTER_LEFT);
        HBox cost = new HBox(8, label("COST"), dist, time);
        cost.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(5, roadRow, req, cost);
        box.setStyle("-fx-background-color: #d9c690; -fx-background-radius: 14; -fx-padding: 7 10;");
        return box;
    }

    private static Label label(String text) {
        Label l = new Label(text);
        l.setMinWidth(78);
        l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        return l;
    }

    private static Label chip(String text, Node graphic) {
        Label l = new Label(text);
        l.setGraphic(graphic);
        l.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        l.setGraphicTextGap(6);
        l.setStyle("-fx-background-color: #a9d36a; -fx-background-radius: 14; -fx-text-fill: #25400f;"
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 3 10;");
        return l;
    }

    private static Node smallPin() {
        Circle head = new Circle(7, 7, 6, Color.web("#d23b2e"));
        head.setStroke(Color.web("#f6e7c8"));
        head.setStrokeWidth(1.5);
        Circle dot = new Circle(7, 7, 2.2, Color.web("#f6e7c8"));
        return new Group(head, dot);
    }

    /** Kompas kecil (N/E/S/W). */
    private static Node compass() {
        double c = 32;
        Circle ring = new Circle(c, c, 22, Color.web("#f1e6c6", 0.8));
        ring.setStroke(INK);
        ring.setStrokeWidth(2);
        Polygon star = new Polygon(c, c - 20, c + 5, c - 5, c + 20, c, c + 5, c + 5, c, c + 20, c - 5, c + 5,
                c - 20, c, c - 5, c - 5);
        star.setFill(Color.web("#3b2a1a"));
        return new Group(ring, star, compassLetter("N", c - 4, 0), compassLetter("S", c - 4, 2 * c - 15),
                compassLetter("W", 0, c - 8), compassLetter("E", 2 * c - 10, c - 8));
    }

    private static Label compassLetter(String t, double x, double y) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;");
        l.setLayoutX(x);
        l.setLayoutY(y);
        return l;
    }

    private VBox section(String title, Node content) {
        VBox v = new VBox(4);
        v.setAlignment(Pos.TOP_LEFT);
        v.setStyle("-fx-background-color: #d9c690; -fx-background-radius: 14; -fx-padding: 6 10 8 10;");
        if (title != null) {
            Label t = new Label(title);
            t.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #7a5a30;");
            v.getChildren().add(t);
        }
        v.getChildren().add(content);
        return v;
    }
}
