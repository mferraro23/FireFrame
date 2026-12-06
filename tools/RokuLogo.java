import java.awt.*;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Renders a plain white "Roku" wordmark (Inter Medium) cropped tight to the
// letters, so FireFrame's tile scales it as large as the tile allows. Args: font file, output file.
public class RokuLogo {
    public static void main(String[] a) throws Exception {
        Font f = Font.createFont(Font.TRUETYPE_FONT, new File(a[0])).deriveFont(200f);
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = probe.createGraphics();
        Shape glyphs = new TextLayout("Roku", f, pg.getFontRenderContext()).getOutline(null);
        pg.dispose();
        float stroke = 10f, pad = stroke;
        Rectangle2D b = glyphs.getBounds2D();
        int w = (int) Math.ceil(b.getWidth() + 2 * pad), h = (int) Math.ceil(b.getHeight() + 2 * pad);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Shape s = AffineTransform.getTranslateInstance(pad - b.getX(), pad - b.getY()).createTransformedShape(glyphs);
        g.setColor(Color.WHITE);
        g.fill(s);
        g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // no stroke: the plain weight reads cleaner on glass
        g.dispose();
        ImageIO.write(img, "png", new File(a[1]));
    }
}
