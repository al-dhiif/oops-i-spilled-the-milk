package com.oops.entity;

import com.oops.core.AssetManager;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/** Node sprite dengan tinggi tetap. Menampilkan gambar dari AssetManager atau placeholder bila tidak ada. */
public class SpriteView extends StackPane {

    private final ImageView imageView = new ImageView();
    private final double height;
    private final double placeholderWidth;
    private final Color placeholderColor;
    private final String label;
    private Node placeholder;
    private double width;
    private String currentAsset;
    /** Gambar tambahan yang menumpang di atas sprite (mis. Yoyo duduk di atap truknya). */
    private ImageView rider;
    private double riderTop;

    public SpriteView(String asset, double height, double placeholderWidth, Color placeholderColor, String label) {
        this.height = height;
        this.placeholderWidth = placeholderWidth;
        this.placeholderColor = placeholderColor;
        this.label = label;
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setFitHeight(height);
        setSprite(asset);
    }

    /** Ganti frame/gambar. Tidak melakukan apa-apa bila sama dengan yang sekarang. */
    public final void setSprite(String asset) {
        if (asset != null && asset.equals(currentAsset)) {
            return;
        }
        currentAsset = asset;
        Image img = AssetManager.get().image(asset);
        if (img != null) {
            imageView.setImage(img);
            width = img.getWidth() * height / img.getHeight();
            getChildren().setAll(imageView);
            if (rider != null) {
                getChildren().add(rider);
            }
        } else {
            if (placeholder == null) {
                placeholder = AssetManager.placeholder(placeholderWidth, height, placeholderColor, label);
            }
            width = placeholderWidth;
            getChildren().setAll(placeholder);
        }
        setMinSize(width, height);
        setPrefSize(width, height);
        setMaxSize(width, height);
    }

    /**
     * Menaruh gambar lain di atas sprite ini. Posisi dinyatakan sebagai pecahan ukuran sprite agar tetap pas
     * bila tinggi sprite diubah.
     *
     * @param asset    gambar penumpang
     * @param centerX  posisi tengah penumpang, 0..1 dari lebar sprite
     * @param seatY    garis duduk pada sprite, 0..1 dari tinggi sprite (0 = tepi atas)
     * @param seatFrac garis duduk pada gambar penumpang, 0..1 dari tingginya
     * @param heightFrac tinggi gambar penumpang, relatif terhadap tinggi sprite
     */
    public void setRider(String asset, double centerX, double seatY, double seatFrac, double heightFrac) {
        Image img = AssetManager.get().image(asset);
        if (img == null || imageView.getImage() == null) {
            return; // aset hilang atau sprite masih placeholder: lewati saja, jangan crash
        }
        double h = height * heightFrac;
        double w = img.getWidth() * h / img.getHeight();
        rider = new ImageView(img);
        rider.setPreserveRatio(true);
        rider.setSmooth(true);
        rider.setFitHeight(h);
        rider.setManaged(false); // StackPane tidak ikut menata; posisi manual
        rider.setLayoutX(width * centerX - w / 2);
        rider.setLayoutY(height * seatY - h * seatFrac);
        riderTop = Math.max(0, -rider.getLayoutY());
        getChildren().add(rider);
    }

    /** Seberapa jauh penumpang menjulang di atas tepi atas sprite (0 bila tidak ada). */
    public double riderTop() {
        return riderTop;
    }

    /** Membalik gambar secara horizontal (placeholder tidak dibalik agar label tetap terbaca). */
    public void setFlipped(boolean flipped) {
        imageView.setScaleX(flipped ? -1 : 1);
    }

    public double displayWidth() {
        return width;
    }

    public double displayHeight() {
        return height;
    }
}
