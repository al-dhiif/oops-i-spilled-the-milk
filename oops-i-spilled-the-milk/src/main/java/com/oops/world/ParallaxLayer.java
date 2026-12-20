package com.oops.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

/**
 * Lapisan latar parallax: potongan horizontal (baris srcY0..srcY1) dari gambar latar
 * yang diskalakan ke lebar layar dan di-tile bergantian normal/cermin agar sambungan tidak terlihat.
 * Bergerak dengan faktor {@code factor} dari kecepatan kamera (1.0 = sejalan dengan dunia).
 */
public class ParallaxLayer {

    private final Pane node = new Pane();
    private final double factor;

    private ParallaxLayer(double factor) {
        this.factor = factor;
        node.setMouseTransparent(true);
    }

    /** Lapisan dari potongan gambar. */
    public static ParallaxLayer fromImage(Image img, double srcY0, double srcY1, double factor,
                                          double worldWidth, double viewWidth) {
        return fromImage(img, 0, 1, srcY0, srcY1, factor, worldWidth, viewWidth);
    }

    /**
     * Seperti {@link #fromImage(Image, double, double, double, double, double)} tetapi hanya memakai
     * kolom {@code nx0..nx1} (ternormalisasi). Skala tetap mengikuti lebar penuh gambar agar posisi jalan sama.
     */
    public static ParallaxLayer fromImage(Image img, double nx0, double nx1, double srcY0, double srcY1,
                                          double factor, double worldWidth, double viewWidth) {
        ParallaxLayer layer = new ParallaxLayer(factor);
        double scale = viewWidth / img.getWidth();
        double srcX0 = nx0 * img.getWidth();
        double srcW = (nx1 - nx0) * img.getWidth();
        double tileW = srcW * scale;
        double tileH = (srcY1 - srcY0) * scale;
        double span = viewWidth + Math.max(0, worldWidth - viewWidth) * factor + 2;
        int i = 0;
        for (double x = 0; x < span; x += tileW, i++) {
            ImageView iv = new ImageView(img);
            iv.setViewport(new Rectangle2D(srcX0, srcY0, srcW, srcY1 - srcY0));
            iv.setFitWidth(tileW + 1); // +1 px menutup celah pembulatan
            iv.setFitHeight(tileH);
            iv.setSmooth(true);
            iv.setLayoutX(x);
            iv.setLayoutY(srcY0 * scale);
            if (i % 2 == 1) {
                iv.setScaleX(-1);
            }
            layer.node.getChildren().add(iv);
        }
        return layer;
    }

    /**
     * Rentang X dunia (piksel) yang ditutupi piksel tidak transparan pada {@code img} untuk baris gambar
     * {@code y0..y1}, mengikuti tata letak tile {@link #fromImage(Image, double, double, double, double, double,
     * double, double)} (termasuk tile cermin). Dipakai untuk menggeser warga/bahan agar tidak tertutup lapisan depan.
     *
     * @return rentang {awal, akhir} terurut dan sudah digabung
     */
    public static List<double[]> opaqueRanges(Image img, double nx0, double nx1, double y0, double y1,
                                              double factor, double worldWidth, double viewWidth) {
        List<double[]> result = new ArrayList<>();
        PixelReader pr = img.getPixelReader();
        if (pr == null) {
            return result;
        }
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        double scale = viewWidth / w;
        double srcX0 = nx0 * w;
        int xs = (int) Math.floor(srcX0);
        int xe = (int) Math.ceil(nx1 * w);
        int ys = Math.max(0, (int) y0);
        int ye = Math.min(h - 1, (int) y1);

        // rentang lokal (piksel layar di dalam satu tile) untuk kolom yang punya piksel tidak transparan
        List<double[]> local = new ArrayList<>();
        int start = -1;
        for (int x = xs; x <= xe; x++) {
            boolean on = false;
            for (int y = ys; x < xe && x < w && y <= ye && !on; y++) {
                on = (pr.getArgb(x, y) >>> 24) > 16;
            }
            if (on && start < 0) {
                start = x;
            } else if (!on && start >= 0) {
                local.add(new double[] {(start - srcX0) * scale, (x - srcX0) * scale});
                start = -1;
            }
        }

        double tileW = (nx1 - nx0) * w * scale;
        double span = viewWidth + Math.max(0, worldWidth - viewWidth) * factor + 2;
        int i = 0;
        for (double x = 0; x < span; x += tileW, i++) {
            for (double[] r : local) {
                boolean mirrored = i % 2 == 1;
                result.add(new double[] {mirrored ? x + tileW - r[1] : x + r[0], mirrored ? x + tileW - r[0] : x + r[1]});
            }
        }
        result.sort((a, b) -> Double.compare(a[0], b[0]));
        List<double[]> merged = new ArrayList<>();
        for (double[] r : result) {
            if (!merged.isEmpty() && r[0] <= merged.get(merged.size() - 1)[1] + 2) {
                double[] last = merged.get(merged.size() - 1);
                last[1] = Math.max(last[1], r[1]);
            } else {
                merged.add(new double[] {r[0], r[1]});
            }
        }
        return merged;
    }

    /** Bukit placeholder bila gambar latar tidak ada. */
    public static ParallaxLayer hills(double factor, double worldWidth, double viewWidth,
                                      double top, double height, Color color, long seed) {
        ParallaxLayer layer = new ParallaxLayer(factor);
        double span = viewWidth + (worldWidth - viewWidth) * factor + 200;
        Random rnd = new Random(seed);
        for (double x = -100; x < span; x += 160 + rnd.nextDouble() * 160) {
            Ellipse hill = new Ellipse(x, top + height, 140 + rnd.nextDouble() * 160,
                    height * (0.35 + rnd.nextDouble() * 0.4));
            hill.setFill(color.deriveColor(0, 1, 0.92 + rnd.nextDouble() * 0.16, 1));
            layer.node.getChildren().add(hill);
        }
        return layer;
    }

    public Pane getNode() {
        return node;
    }

    public void update(double cameraX) {
        node.setTranslateX(-cameraX * factor);
    }
}
