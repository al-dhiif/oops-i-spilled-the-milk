package com.oops.core;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.ImageView;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Satu-satunya pintu akses aset. Semua aset dimuat dari {@code /assets/<nama_file>}.
 * Gambar di-cache; aset yang hilang dicatat sekali dan diganti placeholder (tidak pernah crash).
 */
public final class AssetManager {

    public static final String ROOT = "/assets/";

    private static final AssetManager INSTANCE = new AssetManager();

    private final Map<String, Image> images = new HashMap<>();
    private final Set<String> missing = new HashSet<>();

    private AssetManager() {
    }

    public static AssetManager get() {
        return INSTANCE;
    }

    /**
     * @return gambar dari /assets/, atau {@code null} jika tidak ada / gagal dimuat.
     *     Bila file tidak ada tetapi punya cadangan di {@link Assets#fallbackFor(String)}, cadangan dipakai.
     */
    public Image image(String fileName) {
        Image img = load(fileName);
        if (img == null) {
            String alt = Assets.fallbackFor(fileName);
            if (alt != null && !alt.equals(fileName)) {
                return image(alt);
            }
        }
        return img;
    }

    private Image load(String fileName) {
        if (fileName == null || missing.contains(fileName)) {
            return null;
        }
        Image cached = images.get(fileName);
        if (cached != null) {
            return cached;
        }
        try (InputStream in = getClass().getResourceAsStream(ROOT + fileName)) {
            if (in == null) {
                markMissing(fileName);
                return null;
            }
            Image img = new Image(in);
            if (img.isError() || img.getWidth() <= 0) {
                markMissing(fileName);
                return null;
            }
            int[] fit = Assets.spriteFit(fileName);
            if (fit != null) {
                img = normalizeSprite(img, fit);
            }
            images.put(fileName, img);
            return img;
        } catch (IOException | RuntimeException e) {
            markMissing(fileName);
            return null;
        }
    }

    /** Potong ke isi (alpha), skalakan, taruh rata-bawah-tengah pada kanvas seragam. Lihat {@link Assets#spriteFit}. */
    private static Image normalizeSprite(Image src, int[] fit) {
        int w = (int) src.getWidth();
        int h = (int) src.getHeight();
        PixelReader r = src.getPixelReader();
        int minX = w;
        int minY = h;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((r.getArgb(x, y) >>> 24) > 24) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0) {
            return src; // kosong: biarkan apa adanya
        }
        int bw = maxX - minX + 1;
        int bh = maxY - minY + 1;
        double scale = fit[2] == 0 ? fit[3] / (double) bw : fit[3] / (double) bh;
        ImageView iv = new ImageView(src);
        iv.setViewport(new Rectangle2D(minX, minY, bw, bh));
        iv.setSmooth(true);
        iv.setFitWidth(bw * scale);
        iv.setFitHeight(bh * scale);
        iv.setLayoutX((fit[0] - bw * scale) / 2);
        iv.setLayoutY(fit[1] - bh * scale);
        Group g = new Group(iv);
        SnapshotParameters sp = new SnapshotParameters();
        sp.setFill(Color.TRANSPARENT);
        sp.setViewport(new Rectangle2D(0, 0, fit[0], fit[1]));
        return g.snapshot(sp, new WritableImage(fit[0], fit[1]));
    }

    /**
     * Gambar latar (Example*.png) dengan hero yang ikut tergambar di dalamnya dihapus:
     * area hero ditimpa salinan area lain pada baris yang sama (pagar/jalan/rumput berpola berulang).
     */
    public Image cleanedBackground(String fileName) {
        String key = "clean:" + fileName;
        Image cached = images.get(key);
        if (cached != null) {
            return cached;
        }
        Image src = image(fileName);
        if (src == null) {
            return null;
        }
        double[] patch = Assets.bakedHeroPatch(fileName);
        if (patch == null) {
            images.put(key, src);
            return src;
        }
        int w = (int) src.getWidth();
        int h = (int) src.getHeight();
        int x0 = (int) (patch[0] * w);
        int y0 = (int) (patch[1] * h);
        int x1 = (int) (patch[2] * w);
        int y1 = (int) (patch[3] * h);
        int shift = (int) (patch[4] * w);
        WritableImage out = new WritableImage(src.getPixelReader(), w, h);
        PixelReader r = src.getPixelReader();
        PixelWriter pw = out.getPixelWriter();
        for (int y = y0; y < Math.min(h, y1); y++) {
            for (int x = x0; x < Math.min(w, x1); x++) {
                int sx = x + shift;
                if (sx >= 0 && sx < w) {
                    pw.setArgb(x, y, r.getArgb(sx, y));
                }
            }
        }
        images.put(key, out);
        return out;
    }

    /**
     * Daftarkan font TTF dari /assets/ ke JavaFX (sekali saja).
     * @return nama family font, atau {@code null} bila file tidak ada / gagal dimuat (UI memakai font bawaan).
     */
    public String loadFont(String fileName) {
        if (fileName == null || missing.contains(fileName)) {
            return null;
        }
        try (InputStream in = getClass().getResourceAsStream(ROOT + fileName)) {
            if (in == null) {
                markMissing(fileName);
                return null;
            }
            Font f = Font.loadFont(in, 18);
            if (f == null) {
                markMissing(fileName);
                return null;
            }
            return f.getFamily();
        } catch (IOException | RuntimeException e) {
            markMissing(fileName);
            return null;
        }
    }

    public boolean hasImage(String fileName) {
        return image(fileName) != null;
    }

    /**
     * URL eksternal untuk {@link javafx.scene.media.Media} (Media hanya menerima URL).
     * @return URL string, atau {@code null} jika file tidak ada.
     */
    public String mediaUrl(String fileName) {
        if (fileName == null || missing.contains(fileName)) {
            return null;
        }
        URL url = getClass().getResource(ROOT + fileName);
        if (url == null) {
            markMissing(fileName);
            return null;
        }
        return url.toExternalForm();
    }

    /** Placeholder standar: kotak berwarna rounded + label. */
    public static Node placeholder(double w, double h, Color color, String label) {
        Rectangle rect = new Rectangle(w, h);
        rect.setArcWidth(Math.min(24, w / 3));
        rect.setArcHeight(Math.min(24, h / 3));
        rect.setFill(color);
        rect.setStroke(color.darker());
        rect.setStrokeWidth(2);
        Label text = new Label(label);
        text.setWrapText(true);
        text.setMaxWidth(w - 6);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setAlignment(Pos.CENTER);
        text.setFont(Font.font("System", FontWeight.BOLD, Math.max(10, Math.min(16, w / 8))));
        text.setTextFill(color.getBrightness() > 0.6 ? Color.web("#3b2a1a") : Color.WHITE);
        StackPane box = new StackPane(rect, text);
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(w, h);
        box.setMinSize(w, h);
        box.setMaxSize(w, h);
        return box;
    }

    private void markMissing(String fileName) {
        if (missing.add(fileName)) {
            System.err.println("[AssetManager] Aset tidak ditemukan, pakai placeholder: " + ROOT + fileName);
        }
    }
}
