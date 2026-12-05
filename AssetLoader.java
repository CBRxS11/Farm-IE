import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AssetLoader {

    private static final Map<String, Image> IMAGES =
            new ConcurrentHashMap<>();

    private static final Map<String, ImageIcon> ICONS =
            new ConcurrentHashMap<>();

    private static final Map<String, ImageIcon> TRIMMED =
            new ConcurrentHashMap<>();

    private AssetLoader() {}

    
private static Path findAsset(String file) {

    // First, search beside the packaged JAR or class directory.
    try {
        Path location = Paths.get(
                AssetLoader.class.getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI()
        );

        Path appDirectory = Files.isDirectory(location)
                ? location
                : location.getParent();

        if (appDirectory != null) {
            Path packagedAsset = appDirectory
                    .resolve(file)
                    .normalize();

            if (Files.isRegularFile(packagedAsset)) {
                return packagedAsset;
            }
        }

    } catch (Exception e) {
        System.err.println(
                "Could not locate application directory: "
                        + e.getMessage()
        );
    }

        // Keep the existing working-directory fallback.
        Path current = Paths.get("").toAbsolutePath().normalize();

        for (int i = 0; i < 5 && current != null; i++) {

            Path path = current.resolve(file);

            if (Files.isRegularFile(path)) {
                return path;
            }

            Path nested = current.resolve("Farm-IE-3")
                    .resolve(file);

            if (Files.isRegularFile(nested)) {
                return nested;
            }

            current = current.getParent();
        }

        System.err.println("ASSET NOT FOUND: " + file);
        return null;
    }


    private static BufferedImage read(Path path) {
        try {
            return ImageIO.read(path.toFile());
        } catch (IOException e) {
            System.err.println("IMAGE ERROR: " + path);
            return null;
        }
    }

    public static Image loadImage(String file) {
        Path path = findAsset(file);
        if (path == null) return null;

        String key = path.toAbsolutePath().toString();

        return IMAGES.computeIfAbsent(key, k -> read(path));
    }

    public static ImageIcon loadIcon(
            String file, int width, int height
    ) {
        Path path = findAsset(file);
        if (path == null) return null;

        String key = path.toAbsolutePath()
                + "|" + width + "x" + height;

        return ICONS.computeIfAbsent(key, k -> {
            BufferedImage source = read(path);
            if (source == null) return null;

            BufferedImage scaled = new BufferedImage(
                    width, height, BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g = scaled.createGraphics();
            g.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );
            g.drawImage(source, 0, 0, width, height, null);
            g.dispose();

            return new ImageIcon(scaled);
        });
    }

    public static ImageIcon loadTrimmedIcon(
            String file, int width, int height
    ) {
        Path path = findAsset(file);
        if (path == null) return null;

        String key = path.toAbsolutePath()
                + "|" + width + "x" + height;

        return TRIMMED.computeIfAbsent(key, k -> {
            BufferedImage source = read(path);
            if (source == null) return null;

            Rectangle bounds = visibleBounds(source);
            if (bounds == null) return null;

            int padding = Math.max(
                    3,
                    (int) (Math.max(bounds.width, bounds.height) * 0.03)
            );

            int x = Math.max(0, bounds.x - padding);
            int y = Math.max(0, bounds.y - padding);
            int right = Math.min(
                    source.getWidth(), bounds.x + bounds.width + padding
            );
            int bottom = Math.min(
                    source.getHeight(), bounds.y + bounds.height + padding
            );

            BufferedImage crop = source.getSubimage(
                    x, y, right - x, bottom - y
            );

            BufferedImage canvas = new BufferedImage(
                    width, height, BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g = canvas.createGraphics();
            g.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            int margin = Math.max(2, Math.min(width, height) / 16);

            double scale = Math.min(
                    (width - margin * 2.0) / crop.getWidth(),
                    (height - margin * 2.0) / crop.getHeight()
            );

            int w = Math.max(1, (int) (crop.getWidth() * scale));
            int h = Math.max(1, (int) (crop.getHeight() * scale));

            g.drawImage(
                    crop, (width - w) / 2, (height - h) / 2, w, h, null
            );
            g.dispose();

            return new ImageIcon(canvas);
        });
    }

        public static void drawCover(
                Graphics graphics,
                Component component,
                Image image,
                float verticalAnchor) {

        if (image == null) {
                return;
        }

        int imageWidth = image.getWidth(null);
        int imageHeight = image.getHeight(null);

        int panelWidth = component.getWidth();
        int panelHeight = component.getHeight();

        if (imageWidth <= 0 || imageHeight <= 0
                || panelWidth <= 0 || panelHeight <= 0) {
                return;
        }

        double scale = Math.max(
                (double) panelWidth / imageWidth,
                (double) panelHeight / imageHeight
        );

        int drawWidth = (int) Math.ceil(imageWidth * scale);
        int drawHeight = (int) Math.ceil(imageHeight * scale);

        verticalAnchor = Math.max(
                0.0f,
                Math.min(1.0f, verticalAnchor)
        );

        int x = (panelWidth - drawWidth) / 2;

        int y = Math.round(
                (panelHeight - drawHeight) * verticalAnchor
        );

        Graphics2D g2 = (Graphics2D) graphics.create();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        g2.drawImage(
                image, x, y, drawWidth, drawHeight, component
        );

        g2.dispose();
        }

    private static Rectangle visibleBounds(BufferedImage image) {
        Raster alpha = image.getAlphaRaster();

        if (alpha == null) {
            return new Rectangle(
                    0, 0, image.getWidth(), image.getHeight()
            );
        }

        int width = image.getWidth();
        int height = image.getHeight();
        int[] row = new int[width];

        int minX = width, minY = height;
        int maxX = -1, maxY = -1;

        for (int y = 0; y < height; y++) {
            alpha.getSamples(0, y, width, 1, 0, row);

            for (int x = 0; x < width; x++) {
                if (row[x] > 8) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        if (maxX < minX || maxY < minY) return null;

        return new Rectangle(
                minX, minY, maxX - minX + 1, maxY - minY + 1
        );
    }

    public static void preloadAssets() {
        loadImage("assets/bg-soil.jpg");

        loadIcon("assets/plot-soil.png", 105, 105);
        loadIcon("assets/sprout-tiny.png", 105, 105);
        loadIcon("assets/Wheat_Age_7_JE7.png", 105, 105);
        loadTrimmedIcon("assets/wood-sleep-button.png", 400, 95);
        loadImage("assets/fence-wall.png");
        loadImage("assets/wood-frame.png");
        loadImage("assets/wood-frame-2.png");

        String[] crops = {
                "banana-grown.png",
                "carrot-grown.png",
                "daisy-grown.png",
                "dragonfruit-grown.png",
                "goldenpumkin-grown.png",
                "mango-grown.png",
                "moonbloom-grown.png",
                "orchid-grown.png",
                "purpleyam-grown.png"
        };

        for (String crop : crops) {
            loadTrimmedIcon(
                    "assets/crops/" + crop, 82, 82
            );
        }
    }
}