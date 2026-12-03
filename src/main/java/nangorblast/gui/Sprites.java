package nangorblast.gui;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

// Memuat gambar dari folder sprites/ di classpath (salinan assets/final saat build)
// Satu file animasi berisi gambar persegi berjajar kiri ke kanan, sehingga lebar satu gambar = tinggi file
// Hanya diakses thread GUI, jadi cache tidak perlu thread-safe
final class Sprites {
    private final Map<String, BufferedImage[]> frames = new HashMap<>();
    private final Map<String, BufferedImage[]> mirrored = new HashMap<>();

    BufferedImage get(String name) {
        return frames(name)[0];
    }

    // Gambar animasi ke-i, berulang dari awal setelah gambar terakhir
    BufferedImage frame(String name, int i, boolean mirror) {
        BufferedImage[] all = mirror ? mirrored.computeIfAbsent(name, n -> flip(frames(n))) : frames(name);
        return all[Math.floorMod(i, all.length)];
    }

    int count(String name) {
        return frames(name).length;
    }

    private BufferedImage[] frames(String name) {
        return frames.computeIfAbsent(name, Sprites::load);
    }

    private static BufferedImage[] load(String name) {
        try (InputStream in = Sprites.class.getResourceAsStream("/sprites/" + name + ".png")) {
            if (in == null) {
                throw new IllegalStateException("Gambar tidak ditemukan: sprites/" + name + ".png");
            }
            BufferedImage sheet = ImageIO.read(in);
            int size = sheet.getHeight();
            if (sheet.getWidth() == size || sheet.getWidth() % size != 0) {
                return new BufferedImage[] { sheet };
            }
            BufferedImage[] result = new BufferedImage[sheet.getWidth() / size];
            for (int i = 0; i < result.length; i++) {
                result[i] = sheet.getSubimage(i * size, 0, size, size);
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Arah kiri didapat dengan mencerminkan gambar arah kanan
    private static BufferedImage[] flip(BufferedImage[] source) {
        BufferedImage[] result = new BufferedImage[source.length];
        for (int i = 0; i < source.length; i++) {
            BufferedImage img = source[i];
            AffineTransform t = new AffineTransform(-1, 0, 0, 1, img.getWidth(), 0);
            BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
            new AffineTransformOp(t, AffineTransformOp.TYPE_NEAREST_NEIGHBOR).filter(img, out);
            result[i] = out;
        }
        return result;
    }
}
