
// Ui.java
// One design system for every screen: colours, fonts, the app shell (sidebar +
// header), cards, stat cards, buttons, fields, badges and tables.
// The look is a dark neon fitness dashboard: deep violet-black background,
// magenta -> violet gradients, tinted glass cards and gym photos.
// The screens only describe their content, so the look stays the same everywhere.
//
// Photos are read with ImageIO from a folder you can change:
//   java -Dfitcoach.images=images ...
// If a photo is missing the panel simply paints its gradient, so the app never
// breaks when the images folder is not there.

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public final class Ui {

    // ---------------- palette ----------------

    public static final Color BG = new Color(0x0B0710);            // page top
    public static final Color BG_2 = new Color(0x150A18);          // page bottom
    public static final Color SIDEBAR = new Color(0x120A18);       // sidebar top
    public static final Color SIDEBAR_2 = new Color(0x0C0611);     // sidebar bottom
    public static final Color CARD = new Color(0x170E1C);          // card surface
    public static final Color CARD_2 = new Color(0x1E1224);        // fields, chips
    public static final Color CARD_3 = new Color(0x2A1A32);        // tracks, borders
    public static final Color BORDER = new Color(255, 46, 136, 90);   // rgba(255,46,136,.35)
    public static final Color BORDER_SOFT = new Color(255, 46, 136, 40);
    public static final Color BORDER_ROW = new Color(255, 46, 136, 26);
    public static final Color ACCENT = new Color(0xFF2E88);        // magenta, primary
    public static final Color ACCENT_2 = new Color(0xA32BFF);      // violet, gradient end
    public static final Color ACCENT_HOVER = new Color(0xFF57A0);
    public static final Color ACCENT_DARK = new Color(0xC21F6C);
    public static final Color ACCENT_TEXT = new Color(0xFF8ABE);   // accent text on dark
    public static final Color ACCENT_SOFT = new Color(255, 46, 136, 46);
    public static final Color TEXT = new Color(0xFFFFFF);
    public static final Color BODY_TEXT = new Color(0xE6D9EC);
    public static final Color MUTED = new Color(0xB9A6C4);
    public static final Color GOOD = new Color(0x3DDC84);
    public static final Color BAD = new Color(0xFF6B6B);

    // ---------------- geometry ----------------

    public static final int ARC = 14;            // buttons
    public static final int CARD_ARC = 18;       // cards
    public static final int FIELD_ARC = 12;
    public static final int SIDEBAR_WIDTH = 230;

    // ---------------- navigation keys ----------------

    public static final String NAV_DASHBOARD = "dashboard";
    public static final String NAV_ASSESSMENT = "assessment";
    public static final String NAV_RECOMMENDATIONS = "recommendations";
    public static final String NAV_PLANS = "plans";
    public static final String NAV_SESSION = "session";
    public static final String NAV_LOG = "log";
    public static final String NAV_WEIGHT = "weight";
    public static final String NAV_COACH = "coach";
    public static final String NAV_ADMIN = "admin";
    public static final String NAV_LOGOUT = "logout";

    // ---------------- icon set ----------------
    // Every icon has a Unicode emoji and a drawn fallback: the emoji is used when
    // this machine has an emoji font, otherwise the vector shape is painted, so
    // the badges look the same size either way.

    public static final int ICON_DASHBOARD = 0;
    public static final int ICON_ASSESSMENT = 1;
    public static final int ICON_STAR = 2;
    public static final int ICON_PLANS = 3;
    public static final int ICON_PLAY = 4;
    public static final int ICON_CHECK = 5;
    public static final int ICON_BARS = 6;
    public static final int ICON_ADMIN = 7;
    public static final int ICON_BACK = 8;
    public static final int ICON_CHAT = 9;
    public static final int ICON_FLAME = 10;
    public static final int ICON_BOLT = 11;
    public static final int ICON_PLATE = 12;
    public static final int ICON_MEAT = 13;
    public static final int ICON_TREND = 14;
    public static final int ICON_BELL = 15;
    public static final int ICON_DUMBBELL = 16;
    public static final int ICON_ARROW = 17;
    public static final int ICON_LOCK = 18;
    public static final int ICON_USER = 19;

    public static final String GLYPH_DASHBOARD = "\uD83D\uDCCA";   // bar chart
    public static final String GLYPH_ASSESSMENT = "\uD83C\uDFAF";  // target
    public static final String GLYPH_STAR = "\u2B50";              // star
    public static final String GLYPH_PLANS = "\uD83D\uDCCB";       // clipboard
    public static final String GLYPH_PLAY = "\uD83C\uDFCB";        // weight lifter
    public static final String GLYPH_CHECK = "\u2705";             // check
    public static final String GLYPH_BARS = "\u2696";              // scales
    public static final String GLYPH_ADMIN = "\u2699";             // gear
    public static final String GLYPH_BACK = "\u2B05";              // back arrow
    public static final String GLYPH_CHAT = "\uD83D\uDCAC";        // speech bubble
    public static final String GLYPH_FLAME = "\uD83D\uDD25";       // fire
    public static final String GLYPH_BOLT = "\u26A1";              // bolt
    public static final String GLYPH_PLATE = "\uD83C\uDF7D";       // plate
    public static final String GLYPH_MEAT = "\uD83E\uDD69";        // meat
    public static final String GLYPH_TREND = "\uD83D\uDCC8";       // up trend
    public static final String GLYPH_BELL = "\uD83D\uDD14";        // bell
    public static final String GLYPH_DUMBBELL = "\uD83C\uDFCB";    // lifter
    public static final String GLYPH_ARROW = "\u2192";             // arrow
    public static final String GLYPH_LOCK = "\uD83D\uDD12";       // padlock
    public static final String GLYPH_USER = "\uD83D\uDC64";       // person

    // ---------------- fonts ----------------

    public static final String FAMILY = pickFamily();
    public static final String ARABIC_FAMILY = pickArabicFamily();
    public static final String EMOJI_FAMILY = pickEmojiFamily();
    public static final boolean EMOJI = EMOJI_FAMILY != null;

    public static final Font TINY = new Font(FAMILY, Font.BOLD, 10);
    public static final Font SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font BASE = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SUBTITLE = new Font(FAMILY, Font.PLAIN, 15);
    public static final Font TITLE = new Font(FAMILY, Font.BOLD, 20);
    public static final Font HERO = new Font(FAMILY, Font.BOLD, 28);
    public static final Font NUMBER = new Font(FAMILY, Font.BOLD, 28);
    public static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private static Session session;

    private Ui() {
    }

    /** Font for text that may contain Arabic. */
    public static Font arabic(int style, int size) {
        return new Font(ARABIC_FAMILY, style, size);
    }

    private static String pickFamily() {
        String[] wanted = {"Segoe UI", "Cairo", "Noto Sans", "DejaVu Sans", "SansSerif"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String want : wanted) {
            for (String have : available) {
                if (have.equalsIgnoreCase(want)) {
                    return have;
                }
            }
        }
        return "SansSerif";
    }

    /** A family that can draw the Arabic answers of the coach as well as Latin letters. */
    private static String pickArabicFamily() {
        String[] wanted = {"Segoe UI", "Cairo", "DejaVu Sans", "Noto Sans Arabic",
                "Arial", "Tahoma", "Noto Naskh Arabic"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String want : wanted) {
            for (String have : available) {
                if (have.equalsIgnoreCase(want) && canDisplayArabic(have)) {
                    return have;
                }
            }
        }
        for (String have : available) {
            if (canDisplayArabic(have)) {
                return have;
            }
        }
        return "SansSerif";
    }

    /** True when the family has the Arabic letters (probed with the word marhaba). */
    private static boolean canDisplayArabic(String family) {
        return new Font(family, Font.PLAIN, 12).canDisplayUpTo("\u0645\u0631\u062d\u0628\u0627") == -1;
    }

    /**
     * The family that can draw the emoji icons: Segoe UI Emoji on Windows,
     * Apple Color Emoji on a Mac, Noto Emoji on Linux. Returns null when the
     * machine has none, and then the icons are painted as vector shapes.
     */
    private static String pickEmojiFamily() {
        String[] wanted = {"Segoe UI Emoji", "Segoe UI Symbol", "Apple Color Emoji",
                "Noto Color Emoji", "Noto Emoji", "Twemoji", "EmojiOne Color",
                "JoyPixels", "Noto Sans Symbols2", "Noto Sans Symbols 2"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String want : wanted) {
            for (String have : available) {
                if (have.equalsIgnoreCase(want) && canDisplayEmoji(have)) {
                    return have;
                }
            }
        }
        return null;
    }

    private static boolean canDisplayEmoji(String family) {
        return new Font(family, Font.PLAIN, 12).canDisplayUpTo(GLYPH_FLAME) == -1;
    }

    // ---------------- photos ----------------

    private static final Map<String, BufferedImage> PHOTOS = new HashMap<String, BufferedImage>();

    /** Folder the photos are read from; change it with -Dfitcoach.images=... */
    public static String imageBase() {
        return System.getProperty("fitcoach.images", "images");
    }

    /** Loads images/gym1.jpg once and keeps it; null when the file is missing. */
    public static BufferedImage photo(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        if (PHOTOS.containsKey(name)) {
            return PHOTOS.get(name);
        }
        BufferedImage loaded = null;
        try {
            File file = new File(imageBase(), name);
            if (file.isFile()) {
                loaded = ImageIO.read(file);
            }
        } catch (Throwable ignored) {
            loaded = null; // a broken or missing photo must never stop the app
        }
        PHOTOS.put(name, loaded);
        return loaded;
    }

    /** Draws the photo filling the whole area, cropped in the middle (cover). */
    public static void paintPhotoCover(Graphics2D g2, BufferedImage image, int width, int height,
                                       float opacity) {
        paintPhotoCover(g2, image, 0, 0, width, height, opacity);
    }

    /** Draws the photo inside the given box, cropped in the middle (cover). */
    public static void paintPhotoCover(Graphics2D g2, BufferedImage image, int x, int y,
                                       int width, int height, float opacity) {
        if (image == null || width <= 0 || height <= 0 || opacity <= 0f) {
            return;
        }
        Composite savedComposite = g2.getComposite();
        Shape savedClip = g2.getClip();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, opacity)));
        g2.clipRect(x, y, width, height);
        double scale = Math.max(width / (double) image.getWidth(), height / (double) image.getHeight());
        int drawWidth = (int) Math.ceil(image.getWidth() * scale);
        int drawHeight = (int) Math.ceil(image.getHeight() * scale);
        g2.drawImage(image, x + (width - drawWidth) / 2, y + (height - drawHeight) / 2,
                drawWidth, drawHeight, null);
        g2.setComposite(savedComposite);
        g2.setClip(savedClip);
    }

    /** Horizontal dark wash over a photo so text on top stays readable. */
    public static void paintWash(Graphics2D g2, int width, int height, int leftAlpha, int rightAlpha) {
        if (width <= 0 || height <= 0) {
            return;
        }
        g2.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(width, 0),
                new float[]{0f, 1f}, new Color[]{alpha(BG, leftAlpha), alpha(BG, rightAlpha)}));
        g2.fillRect(0, 0, width, height);
    }

    /** Vertical dark wash, used behind text that sits on a photo. */
    public static void paintWashDown(Graphics2D g2, int width, int height, int topAlpha, int bottomAlpha) {
        if (width <= 0 || height <= 0) {
            return;
        }
        g2.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(0, height),
                new float[]{0f, 1f}, new Color[]{alpha(BG, topAlpha), alpha(BG, bottomAlpha)}));
        g2.fillRect(0, 0, width, height);
    }

    /** The same colour with a new alpha (0-255). */
    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, alpha)));
    }

    /** Magenta -> violet, left to right across the given width. */
    public static Paint gradient(int width) {
        return new GradientPaint(0, 0, ACCENT, Math.max(1, width), 0, ACCENT_2);
    }

    /** Magenta -> violet, top to bottom across the given height. */
    public static Paint gradientDown(int height) {
        return new GradientPaint(0, 0, ACCENT, 0, Math.max(1, height), ACCENT_2);
    }

    // ---------------- theme ----------------

    /** Installs FlatLaf Dark when the jar is present and sets the shared defaults. */
    public static void installLookAndFeel() {
        try {
            Class.forName("com.formdev.flatlaf.FlatDarkLaf").getMethod("setup").invoke(null);
        } catch (Throwable ignored) {
            // FlatLaf is optional: the custom painting still gives the dark look.
        }
        UIManager.put("Component.arc", ARC);
        UIManager.put("Button.arc", ARC);
        UIManager.put("TextComponent.arc", FIELD_ARC);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);
        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("Component.borderColor", CARD_3);
        UIManager.put("Component.focusedBorderColor", ACCENT);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 10);
        UIManager.put("ScrollBar.thumb", CARD_3);
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.rowHeight", 34);
        UIManager.put("defaultFont", BASE);
        UIManager.put("TextField.placeholderForeground", MUTED);
        UIManager.put("ComboBox.background", CARD_2);
        UIManager.put("ComboBox.foreground", TEXT);
    }

    /** Installs the theme only when no FlatLaf look and feel is active yet. */
    public static void ensureLookAndFeel() {
        try {
            if (UIManager.getLookAndFeel() == null
                    || !UIManager.getLookAndFeel().getName().toLowerCase().contains("flat")) {
                installLookAndFeel();
            }
        } catch (Throwable ignored) {
            // never let the theme stop the program
        }
    }

    // ---------------- the logged in session ----------------

    /** Remembers who is logged in, so the sidebar can open the other screens. */
    public static void setSession(Session loggedIn) {
        session = loggedIn;
    }

    public static Session session() {
        return session;
    }

    /** The one photo a screen shows, or null for the screens without a band. */
    private static String photoFor(String title) {
        String key = title == null ? "" : title.toLowerCase();
        if (key.startsWith("plan management") || key.startsWith("admin")) {
            return "admin.jpg";
        }
        if (key.startsWith("plan details") || key.startsWith("my plan")) {
            return "plans.jpg";
        }
        if (key.startsWith("body assessment") || key.startsWith("assessment")) {
            return "assessment.jpg";
        }
        if (key.startsWith("recommend")) {
            return "recommendations.jpg";
        }
        if (key.startsWith("coach")) {
            return "coach.jpg";
        }
        if (key.startsWith("workout session")) {
            return "session.jpg";
        }
        if (key.startsWith("workout log")) {
            return "workoutlog.jpg";
        }
        if (key.startsWith("weight")) {
            return "progress.jpg";
        }
        // Dashboard shows its photo inside the Overview card, Register has none.
        return null;
    }

    // ---------------- app shell: sidebar + header ----------------

    /** The frame content of every screen after login: sidebar, header, body. */
    public static class Shell extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JPanel body = new JPanel(new BorderLayout(0, 14));
        private final JLabel userCaption = new JLabel("athlete");

        public Shell(String title, String subtitle, String activeNav) {
            super(new BorderLayout());
            setBackground(BG);
            add(sidebar(activeNav), BorderLayout.WEST);

            String photo = photoFor(title);
            JPanel page = new Background();
            // with a photo band the title lives on the band, so the top bar keeps
            // only the bell and the user cluster
            page.add(topBar(photo == null ? title : null, subtitle, userCaption), BorderLayout.NORTH);

            body.setOpaque(false);
            body.setBorder(new EmptyBorder(photo == null ? 18 : 10, 26, 18, 26));
            if (photo != null) {
                body.add(heroBand(photo, title, subtitle), BorderLayout.NORTH);
            }
            page.add(body, BorderLayout.CENTER);
            add(page, BorderLayout.CENTER);
        }

        /** Where the screen puts its cards and its status line. */
        public JPanel body() {
            return body;
        }

        /** The small line under the user name in the header, e.g. the goal. */
        public void setUserCaption(String text) {
            userCaption.setText(text == null || text.trim().isEmpty() ? "athlete" : text);
        }
    }

    public static Shell shell(String title, String subtitle, String activeNav) {
        return new Shell(title, subtitle, activeNav);
    }

    /** Shell for a screen that already knows its session (all screens after login). */
    public static Shell shell(String title, String subtitle, String activeNav, Session loggedIn) {
        setSession(loggedIn);
        return new Shell(title, subtitle, activeNav);
    }

    /** Sidebar: brand, the navigation, the promo card and logout at the bottom. */
    private static JPanel sidebar(String activeNav) {
        JPanel bar = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, SIDEBAR, 0, getHeight(), SIDEBAR_2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // a soft magenta glow on the top edge
                g2.setPaint(new RadialGradientPaint(new Point2D.Float(getWidth() * 0.1f, 0),
                        Math.max(160, getWidth()), new float[]{0f, 1f},
                        new Color[]{alpha(ACCENT, 26), alpha(ACCENT, 0)}));
                g2.fillRect(0, 0, getWidth(), getHeight() / 2);
                g2.setColor(BORDER_SOFT);
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        bar.add(brand(), BorderLayout.NORTH);

        boolean admin = session != null && session.isAdmin();
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(2, 14, 10, 14));
        nav.add(navItem(NAV_DASHBOARD, ICON_DASHBOARD, GLYPH_DASHBOARD, "Dashboard", activeNav));
        if (admin) {
            nav.add(navGap());
            nav.add(navItem(NAV_ADMIN, ICON_ADMIN, GLYPH_ADMIN, "Admin", activeNav));
        } else {
            nav.add(navGap());
            nav.add(navItem(NAV_ASSESSMENT, ICON_ASSESSMENT, GLYPH_ASSESSMENT, "Assessment", activeNav));
            nav.add(navGap());
            nav.add(navItem(NAV_RECOMMENDATIONS, ICON_STAR, GLYPH_STAR, "Recommendations", activeNav));
            nav.add(navGap());
            nav.add(navItem(NAV_COACH, ICON_CHAT, GLYPH_CHAT, "Coach", activeNav));
            nav.add(navGap());
            nav.add(navItem(NAV_PLANS, ICON_PLANS, GLYPH_PLANS, "My plans", activeNav));
            nav.add(navGap());
            nav.add(navItem(NAV_SESSION, ICON_PLAY, GLYPH_PLAY, "Workout session", activeNav));
            nav.add(navGap());
            nav.add(navItem(NAV_LOG, ICON_CHECK, GLYPH_CHECK, "Workout log", activeNav));
            nav.add(navGap());
            nav.add(navItem(NAV_WEIGHT, ICON_BARS, GLYPH_BARS, "Weight progress", activeNav));
        }

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(nav, BorderLayout.NORTH);
        bar.add(holder, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new EmptyBorder(0, 14, 16, 14));
        bottom.add(promo(admin));
        bottom.add(navGap());
        bottom.add(navGap());
        bottom.add(navItem(NAV_LOGOUT, ICON_BACK, GLYPH_BACK, "Logout", activeNav));
        bar.add(bottom, BorderLayout.SOUTH);
        return bar;
    }

    /** Brand row: a dumbbell badge, then the wordmark with a gradient second half. */
    private static JPanel brand() {
        JPanel panel = new JPanel(new BorderLayout(11, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(16, 16, 14, 16));
        panel.add(new Glyph(ICON_DUMBBELL, GLYPH_DUMBBELL, 38, true), BorderLayout.WEST);
        panel.add(wordmark(18), BorderLayout.CENTER);
        return panel;
    }

    /** "FitCoach": Fit in white, Coach in the magenta -> violet gradient. */
    public static JComponent wordmark(int size) {
        return new Wordmark(size);
    }

    private static class Wordmark extends JComponent {
        private static final long serialVersionUID = 1L;

        private final int size;

        Wordmark(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size * 7, size + 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Font font = new Font(FAMILY, Font.BOLD, size);
            g2.setFont(font);
            FontMetrics metrics = g2.getFontMetrics();
            int y = size + 1;
            g2.setColor(TEXT);
            g2.drawString("Fit", 0, y);
            int fitWidth = metrics.stringWidth("Fit");
            g2.setPaint(gradient(metrics.stringWidth("Coach")));
            g2.drawString("Coach", fitWidth, y);

            g2.setFont(new Font(FAMILY, Font.BOLD, Math.max(8, size / 2)));
            g2.setColor(MUTED);
            spaced(g2, "ONLINE COACHING", 0, y + Math.max(10, size / 2 + 3), 1);
            g2.dispose();
        }
    }

    /** Draws text with extra space between the letters. */
    private static void spaced(Graphics2D g2, String text, int x, int y, int extra) {
        if (text == null) {
            return;
        }
        FontMetrics metrics = g2.getFontMetrics();
        int cursor = x;
        for (int i = 0; i < text.length(); i++) {
            String character = text.substring(i, i + 1);
            g2.drawString(character, cursor, y);
            cursor += metrics.stringWidth(character) + extra;
        }
    }

    /**
     * The sidebar promo panel: a gym photo behind a magenta wash, the gym1 shot
     * at low opacity and the gym4 shot cropped to the top right corner.
     */
    private static JPanel promo(boolean admin) {
        JPanel card = new JPanel(new BorderLayout(8, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 16, 16);
                Shape savedClip = g2.getClip();
                g2.clip(shape);

                // base: dark card + the gym1 rack at low opacity
                g2.setColor(CARD);
                g2.fill(shape);
                // gradient only: the promo card carries no photo
                g2.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(w, h),
                        new float[]{0f, 1f},
                        new Color[]{alpha(ACCENT, 132), alpha(ACCENT_2, 112)}));
                g2.fill(shape);
                glow(g2, w * 0.9f, h * 0.05f, w * 0.9f, ACCENT, 0.20f);
                glow(g2, w * 0.05f, h * 1.0f, w * 0.7f, ACCENT_2, 0.18f);
                g2.setClip(savedClip);

                // gradient border
                g2.setPaint(gradient(w));
                g2.setStroke(new BasicStroke(1.4f));
                g2.draw(shape);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 12, 12, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        card.setPreferredSize(new Dimension(SIDEBAR_WIDTH - 28, 104));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Train Smarter");
        title.setFont(new Font(FAMILY, Font.BOLD, 12));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Get Stronger");
        sub.setFont(new Font(FAMILY, Font.PLAIN, 11));
        sub.setForeground(new Color(0xFFE3F1));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(title);
        text.add(sub);

        JButton arrow = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(gradient(getWidth()));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(Color.WHITE);
                paintIcon(g2, ICON_ARROW, 7, 7, getWidth() - 14, Color.WHITE);
                g2.dispose();
            }
        };
        arrow.setFont(new Font(FAMILY, Font.BOLD, 13));
        arrow.setForeground(Color.WHITE);
        arrow.setFocusPainted(false);
        arrow.setContentAreaFilled(false);
        arrow.setBorderPainted(false);
        arrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        arrow.setPreferredSize(new Dimension(28, 28));
        arrow.setToolTipText(admin ? "Open Admin" : "See your recommendations");
        arrow.addActionListener(e -> navigate(admin ? NAV_ADMIN : NAV_RECOMMENDATIONS,
                SwingUtilities.getWindowAncestor(arrow)));

        JPanel right = new JPanel(new java.awt.GridBagLayout());
        right.setOpaque(false);
        java.awt.GridBagConstraints arrowAt = new java.awt.GridBagConstraints();
        arrowAt.anchor = java.awt.GridBagConstraints.SOUTHEAST;
        arrowAt.weightx = 1;
        arrowAt.weighty = 1;
        right.add(arrow, arrowAt);

        card.add(new Glyph(ICON_DUMBBELL, GLYPH_DUMBBELL, 30), BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private static Component navGap() {
        JPanel gap = new JPanel();
        gap.setOpaque(false);
        gap.setPreferredSize(new Dimension(0, 3));
        gap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 3));
        return gap;
    }

    private static JButton navItem(String key, int icon, String glyph, String text, String activeNav) {
        NavItem item = new NavItem(text, icon, glyph, key.equals(activeNav));
        item.setToolTipText(text);
        item.addActionListener(e -> navigate(key, SwingUtilities.getWindowAncestor(item)));
        return item;
    }

    /** Sidebar row: icon badge + label, full width gradient pill when active. */
    private static class NavItem extends JButton {
        private static final long serialVersionUID = 1L;

        private final boolean active;
        private final int icon;
        private final String glyph;

        NavItem(String text, int icon, String glyph, boolean active) {
            super(text);
            this.active = active;
            this.icon = icon;
            this.glyph = glyph;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font(FAMILY, active ? Font.BOLD : Font.PLAIN, 12));
            setForeground(active ? Color.WHITE : MUTED);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 48, 0, 10));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(SIDEBAR_WIDTH - 28, 40));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!NavItem.this.active) {
                        setForeground(BODY_TEXT);
                    }
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setForeground(NavItem.this.active ? Color.WHITE : MUTED);
                    repaint();
                }
            });
            getModel().addChangeListener(e -> repaint());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            if (active) {
                g2.setPaint(gradient(w));
                g2.fillRoundRect(0, 3, w, h - 6, 14, 14);
                g2.setColor(alpha(Color.WHITE, 40));
                g2.drawRoundRect(0, 3, w - 1, h - 7, 14, 14);
            } else if (hover) {
                g2.setColor(alpha(ACCENT, 30));
                g2.fillRoundRect(0, 3, w, h - 6, 14, 14);
            }
            Glyph.paintBadge(g2, icon, glyph, 12, (h - 26) / 2, 26, active);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Header bar: icon badge + title, then bell, avatar, name and a chevron. */
    private static JPanel topBar(String title, String subtitle, JLabel userCaption) {
        JPanel bar = new JPanel(new BorderLayout(16, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, alpha(SIDEBAR, 150), 0, getHeight(),
                        alpha(BG, 0)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDER_ROW);
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(16, 26, 15, 26));

        if (title != null) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(TITLE);
            titleLabel.setForeground(TEXT);
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(SMALL);
            subtitleLabel.setForeground(MUTED);

            JPanel text = new JPanel(new BorderLayout(0, 2));
            text.setOpaque(false);
            text.add(titleLabel, BorderLayout.NORTH);
            text.add(subtitleLabel, BorderLayout.CENTER);

            JPanel head = new JPanel(new BorderLayout(12, 0));
            head.setOpaque(false);
            head.add(Glyph.of(title), BorderLayout.WEST);
            head.add(text, BorderLayout.CENTER);
            bar.add(head, BorderLayout.CENTER);
        }

        String name = session == null ? "Guest" : session.getDisplayName();
        if (session != null && session.isAdmin() && "athlete".equals(userCaption.getText())) {
            userCaption.setText("administrator");
        }
        userCaption.setFont(new Font(FAMILY, Font.PLAIN, 11));
        userCaption.setForeground(MUTED);
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(BOLD);
        nameLabel.setForeground(TEXT);

        JPanel userText = new JPanel(new BorderLayout(0, 1));
        userText.setOpaque(false);
        userText.add(nameLabel, BorderLayout.NORTH);
        userText.add(userCaption, BorderLayout.SOUTH);

        JComponent chevron = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(MUTED);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                g2.dispose();
            }
        };
        chevron.setPreferredSize(new Dimension(14, 20));

        JPanel user = new JPanel(new BorderLayout(10, 0));
        user.setOpaque(false);
        user.add(new Mark(initials(name), 40, true), BorderLayout.WEST);
        user.add(userText, BorderLayout.CENTER);
        user.add(chevron, BorderLayout.EAST);

        JPanel right = new JPanel(new BorderLayout(16, 0));
        right.setOpaque(false);
        right.add(new Glyph(ICON_BELL, GLYPH_BELL, 34, false, true), BorderLayout.WEST);
        right.add(user, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** First letters of the first and last word of a name. */
    public static String initials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    /** Gradient circle with two letters: the avatar in the header. */
    public static class Mark extends JComponent {
        private static final long serialVersionUID = 1L;

        private final String text;
        private final boolean circle;

        public Mark(String text, int size) {
            this(text, size, false);
        }

        public Mark(String text, int size, boolean circle) {
            this.text = text;
            this.circle = circle;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, ACCENT, w, h, ACCENT_2));
            if (circle) {
                g2.fillOval(0, 0, w - 1, h - 1);
            } else {
                g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            }
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(FAMILY, Font.BOLD, Math.max(11, h / 3)));
            FontMetrics metrics = g2.getFontMetrics();
            int x = (w - metrics.stringWidth(text)) / 2;
            int y = (h - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(text, x, y);
            g2.dispose();
        }
    }

    /**
     * An icon in a tinted circle. Draws the Unicode emoji when this machine has
     * an emoji font, otherwise paints the matching vector shape.
     */
    public static class Glyph extends JComponent {
        private static final long serialVersionUID = 1L;

        private final int icon;
        private final String emoji;
        private final boolean badge;
        private boolean dot;

        public Glyph(int icon, String emoji, int size) {
            this(icon, emoji, size, false, false);
        }

        public Glyph(int icon, String emoji, int size, boolean badge) {
            this(icon, emoji, size, badge, false);
        }

        public Glyph(int icon, String emoji, int size, boolean badge, boolean dot) {
            this.icon = icon;
            this.emoji = emoji;
            this.badge = badge;
            this.dot = dot;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        public void setDot(boolean visible) {
            dot = visible;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (badge) {
                paintBadge(g2, icon, emoji, 0, 0, Math.min(getWidth(), getHeight()), false);
            } else {
                paintShape(g2, icon, emoji, 0, 0, Math.min(getWidth(), getHeight()), ACCENT_TEXT);
            }
            if (dot) {
                int d = 9;
                int x = getWidth() - d - 3;
                g2.setColor(BG);
                g2.fillOval(x - 2, 1, d + 4, d + 4);
                g2.setColor(ACCENT);
                g2.fillOval(x, 3, d, d);
            }
            g2.dispose();
        }

        /** The icon the header shows for a screen title. */
        static Glyph of(String title) {
            String key = title == null ? "" : title.toLowerCase();
            if (key.startsWith("assess")) {
                return new Glyph(ICON_ASSESSMENT, GLYPH_ASSESSMENT, 36, true);
            }
            if (key.startsWith("recommend")) {
                return new Glyph(ICON_STAR, GLYPH_STAR, 36, true);
            }
            if (key.startsWith("coach")) {
                return new Glyph(ICON_CHAT, GLYPH_CHAT, 36, true);
            }
            if (key.startsWith("my plan")) {
                return new Glyph(ICON_PLANS, GLYPH_PLANS, 36, true);
            }
            if (key.startsWith("workout session")) {
                return new Glyph(ICON_PLAY, GLYPH_PLAY, 36, true);
            }
            if (key.startsWith("workout log")) {
                return new Glyph(ICON_CHECK, GLYPH_CHECK, 36, true);
            }
            if (key.startsWith("weight")) {
                return new Glyph(ICON_BARS, GLYPH_BARS, 36, true);
            }
            if (key.startsWith("admin")) {
                return new Glyph(ICON_ADMIN, GLYPH_ADMIN, 36, true);
            }
            return new Glyph(ICON_DASHBOARD, GLYPH_DASHBOARD, 36, true);
        }

        /** Circle + icon, used by the sidebar rows and the header. */
        static void paintBadge(Graphics2D g2, int icon, String emoji, int x, int y, int size,
                               boolean filled) {
            if (filled) {
                g2.setPaint(new GradientPaint(x, y, alpha(Color.WHITE, 70), x + size, y + size,
                        alpha(Color.WHITE, 25)));
                g2.fillOval(x, y, size, size);
            } else {
                g2.setColor(alpha(ACCENT, 34));
                g2.fillOval(x, y, size, size);
                g2.setColor(alpha(ACCENT, 70));
                g2.setStroke(new BasicStroke(1f));
                g2.drawOval(x, y, size - 1, size - 1);
            }
            paintShape(g2, icon, emoji, x, y, size, filled ? Color.WHITE : ACCENT_TEXT);
        }

        /** The emoji when a font can draw it, otherwise the vector shape. */
        static void paintShape(Graphics2D g2, int icon, String emoji, int x, int y, int size,
                               Color color) {
            if (EMOJI && emoji != null) {
                Font font = new Font(EMOJI_FAMILY, Font.PLAIN, Math.max(9, Math.round(size * 0.56f)));
                g2.setFont(font);
                FontMetrics metrics = g2.getFontMetrics();
                int textWidth = metrics.stringWidth(emoji);
                int textX = x + (size - textWidth) / 2;
                int textY = y + (size - metrics.getHeight()) / 2 + metrics.getAscent();
                g2.setColor(Color.WHITE);
                g2.drawString(emoji, textX, textY);
            } else {
                int inner = Math.max(10, Math.round(size * 0.58f));
                paintIcon(g2, icon, x + (size - inner) / 2, y + (size - inner) / 2, inner, color);
            }
        }
    }

    /** The drawn icon set, so the app still has icons without an emoji font. */
    public static void paintIcon(Graphics2D g2, int icon, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.translate(x, y);
        double scale = size / 14.0;
        g.scale(scale, scale);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (icon) {
            case ICON_DASHBOARD:
                g.fillRoundRect(0, 0, 5, 5, 2, 2);
                g.fillRoundRect(9, 0, 5, 5, 2, 2);
                g.fillRoundRect(0, 9, 5, 5, 2, 2);
                g.fillRoundRect(9, 9, 5, 5, 2, 2);
                break;
            case ICON_ASSESSMENT:
                g.drawOval(1, 1, 12, 12);
                g.drawOval(4, 4, 6, 6);
                g.fillOval(6, 6, 2, 2);
                break;
            case ICON_STAR: {
                int[] xs = new int[10];
                int[] ys = new int[10];
                for (int i = 0; i < 10; i++) {
                    double angle = -Math.PI / 2 + i * Math.PI / 5;
                    double radius = i % 2 == 0 ? 7 : 3;
                    xs[i] = 7 + (int) Math.round(Math.cos(angle) * radius);
                    ys[i] = 7 + (int) Math.round(Math.sin(angle) * radius);
                }
                g.fillPolygon(xs, ys, 10);
                break;
            }
            case ICON_PLANS:
                g.drawRoundRect(1, 1, 12, 12, 3, 3);
                g.drawLine(4, 5, 10, 5);
                g.drawLine(4, 8, 10, 8);
                g.drawLine(4, 11, 8, 11);
                break;
            case ICON_PLAY: {
                int[] xs = {3, 12, 3};
                int[] ys = {1, 7, 13};
                g.fillPolygon(xs, ys, 3);
                break;
            }
            case ICON_CHECK:
                g.drawLine(2, 7, 6, 11);
                g.drawLine(6, 11, 12, 3);
                break;
            case ICON_BARS:
                g.fillRoundRect(1, 8, 3, 5, 1, 1);
                g.fillRoundRect(6, 4, 3, 9, 1, 1);
                g.fillRoundRect(11, 1, 3, 12, 1, 1);
                break;
            case ICON_ADMIN:
                g.drawLine(0, 4, 13, 4);
                g.drawLine(0, 10, 13, 10);
                g.fillOval(3, 2, 4, 4);
                g.fillOval(7, 8, 4, 4);
                break;
            case ICON_BACK:
                g.drawLine(12, 7, 2, 7);
                g.drawLine(2, 7, 6, 3);
                g.drawLine(2, 7, 6, 11);
                break;
            case ICON_CHAT:
                g.drawRoundRect(0, 1, 13, 10, 4, 4);
                g.drawLine(4, 11, 4, 13);
                g.drawLine(4, 13, 7, 11);
                g.fillOval(3, 5, 2, 2);
                g.fillOval(6, 5, 2, 2);
                g.fillOval(9, 5, 2, 2);
                break;
            case ICON_FLAME: {
                java.awt.geom.Path2D.Double flame = new java.awt.geom.Path2D.Double();
                flame.moveTo(7, 0);
                flame.curveTo(11, 4, 12, 6, 12, 9);
                flame.curveTo(12, 12, 10, 14, 7, 14);
                flame.curveTo(4, 14, 2, 12, 2, 9);
                flame.curveTo(2, 6, 4, 5, 5, 3);
                flame.curveTo(5.5, 5, 6.5, 6, 7, 6);
                flame.closePath();
                g.fill(flame);
                break;
            }
            case ICON_BOLT: {
                int[] xs = {8, 2, 7, 6, 12, 7};
                int[] ys = {0, 8, 8, 14, 6, 6};
                g.fillPolygon(xs, ys, 6);
                break;
            }
            case ICON_PLATE:
                g.drawOval(0, 0, 14, 14);
                g.drawOval(4, 4, 6, 6);
                break;
            case ICON_MEAT:
                g.drawRoundRect(1, 3, 9, 8, 4, 4);
                g.drawLine(10, 7, 13, 7);
                break;
            case ICON_TREND:
                g.drawLine(1, 11, 5, 7);
                g.drawLine(5, 7, 8, 9);
                g.drawLine(8, 9, 13, 3);
                g.drawLine(13, 3, 9, 3);
                g.drawLine(13, 3, 13, 7);
                break;
            case ICON_BELL:
                g.drawArc(3, 1, 8, 8, 0, 180);
                g.drawLine(3, 5, 3, 10);
                g.drawLine(11, 5, 11, 10);
                g.drawLine(2, 10, 12, 10);
                g.drawLine(6, 12, 8, 12);
                break;
            case ICON_DUMBBELL:
                g.drawLine(3, 7, 11, 7);
                g.fillRoundRect(0, 3, 3, 8, 2, 2);
                g.fillRoundRect(11, 3, 3, 8, 2, 2);
                break;
            case ICON_LOCK:
                g.drawArc(3, 1, 8, 9, 0, 180);
                g.drawLine(3, 6, 3, 8);
                g.drawLine(11, 6, 11, 8);
                g.fillRoundRect(2, 7, 10, 7, 3, 3);
                break;
            case ICON_USER:
                g.drawOval(4, 1, 6, 6);
                g.drawArc(1, 8, 12, 10, 0, 180);
                break;
            case ICON_ARROW:
                g.drawLine(2, 7, 12, 7);
                g.drawLine(12, 7, 8, 3);
                g.drawLine(12, 7, 8, 11);
                break;
            default:
                g.drawLine(2, 7, 12, 7);
                break;
        }
        g.dispose();
    }

    // ---------------- navigation ----------------

    private static void navigate(String key, Window current) {
        if (NAV_LOGOUT.equals(key)) {
            setSession(null);
            open(new LoginFrame(), current);
            return;
        }
        Session loggedIn = session;
        if (loggedIn == null) {
            return;
        }
        if (NAV_PLANS.equals(key)) {
            openActivePlans(loggedIn, current);
            return;
        }
        JFrame next = null;
        if (NAV_DASHBOARD.equals(key)) {
            next = new DashboardFrame(loggedIn);
        } else if (NAV_ASSESSMENT.equals(key)) {
            next = new AssessmentFrame(loggedIn);
        } else if (NAV_RECOMMENDATIONS.equals(key)) {
            next = new RecommendationsFrame(loggedIn);
        } else if (NAV_SESSION.equals(key)) {
            next = new WorkoutSessionFrame(loggedIn);
        } else if (NAV_LOG.equals(key)) {
            next = new WorkoutLogFrame(loggedIn);
        } else if (NAV_WEIGHT.equals(key)) {
            next = new WeightProgressFrame(loggedIn);
        } else if (NAV_COACH.equals(key)) {
            next = new ChatFrame(loggedIn);
        } else if (NAV_ADMIN.equals(key)) {
            next = new AdminFrame(loggedIn);
        }
        if (next != null) {
            open(next, current);
        }
    }

    /** Opens the details of the active workout and nutrition plan. */
    public static void openActivePlans(Session loggedIn) {
        openActivePlans(loggedIn, null);
    }

    private static void openActivePlans(Session loggedIn, Window current) {
        try {
            AssignmentDAO assignmentDAO = new AssignmentDAO();
            Integer workout = assignmentDAO.findActivePlanId(loggedIn.getUserId(), "WORKOUT");
            Integer nutrition = assignmentDAO.findActivePlanId(loggedIn.getUserId(), "NUTRITION");
            if (workout == null && nutrition == null) {
                JOptionPane.showMessageDialog(null,
                        "No active plan yet. Open Recommendations and assign one first.",
                        "My plans", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            List<JFrame> frames = new ArrayList<>();
            if (workout != null) {
                frames.add(new PlanDetailFrame(workout));
            }
            if (nutrition != null) {
                frames.add(new PlanDetailFrame(nutrition));
            }
            for (int i = 0; i < frames.size(); i++) {
                open(frames.get(i), i == 0 ? current : null);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Could not read the active plans:\n" + ex.getMessage(),
                    "My plans", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Shows the next window, closes the old one, and exits when the last one closes. */
    private static void open(JFrame next, Window current) {
        next.setVisible(true);
        if (current != null) {
            current.dispose();
        }
        next.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                for (Window window : Window.getWindows()) {
                    if (window.isDisplayable() && window.isVisible()) {
                        return;
                    }
                }
                System.exit(0);
            }
        });
    }

    // ---------------- drawn background ----------------

    /**
     * Page background: the dark violet gradient plus a magenta glow in the top
     * right and a violet glow in the bottom left. Painted once into an image, so
     * scrolling the cards on top never repaints it.
     */
    public static class Background extends JPanel {
        private static final long serialVersionUID = 1L;

        private transient BufferedImage layer;
        private int layerWidth = -1;
        private int layerHeight = -1;

        public Background() {
            super(new BorderLayout());
            setOpaque(true);
            setBackground(BG);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (layer == null || layerWidth != getWidth() || layerHeight != getHeight()) {
                layer = paintLayer(getWidth(), getHeight());
                layerWidth = getWidth();
                layerHeight = getHeight();
            }
            g.drawImage(layer, 0, 0, null);
        }

        private static BufferedImage paintLayer(int width, int height) {
            BufferedImage image = new BufferedImage(Math.max(1, width), Math.max(1, height),
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = image.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, BG, 0, height, BG_2));
            g2.fillRect(0, 0, width, height);

            float size = Math.max(width, height);
            glow(g2, width * 0.92f, height * 0.02f, size * 0.62f, ACCENT, 0.13f);
            glow(g2, width * 0.04f, height * 0.98f, size * 0.55f, ACCENT_2, 0.13f);
            g2.dispose();
            return image;
        }
    }

    /** One soft radial glow: colour in the middle, transparent at the edge. */
    private static void glow(Graphics2D g2, float centerX, float centerY, float radius, Color color,
                             float alpha) {
        if (radius < 1) {
            return;
        }
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(centerX, centerY), radius,
                new float[]{0f, 1f},
                new Color[]{alpha(color, Math.round(alpha * 255)), alpha(color, 0)}));
        g2.fill(new Ellipse2D.Float(centerX - radius, centerY - radius, radius * 2f, radius * 2f));
    }

    /**
     * Left half of the login screen: the gym4 photo as the background, a dark
     * gradient over it (so the text stays readable) and diagonal magenta and
     * violet light streaks. Painted once into an image like the page background.
     */
    private static class BrandPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        private transient BufferedImage layer;
        private int layerWidth = -1;
        private int layerHeight = -1;

        BrandPanel() {
            super(new BorderLayout());
            setOpaque(true);
            setPreferredSize(new Dimension(430, 0));
            setBorder(new EmptyBorder(42, 38, 34, 38));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (layer == null || layerWidth != getWidth() || layerHeight != getHeight()) {
                layer = paintBrand(getWidth(), getHeight());
                layerWidth = getWidth();
                layerHeight = getHeight();
            }
            g.drawImage(layer, 0, 0, null);
        }

        private static BufferedImage paintBrand(int width, int height) {
            BufferedImage image = new BufferedImage(Math.max(1, width), Math.max(1, height),
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = image.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // fallback gradient, then the photo on top of it
            g2.setPaint(new GradientPaint(0, 0, new Color(0x2B0A2E), 0, height, new Color(0x12030F)));
            g2.fillRect(0, 0, width, height);
            paintPhotoCover(g2, photo("login.jpg"), width, height, 0.75f);

            // dark overlay: 92% at the left edge, 55% at the right edge
            g2.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(width, 0),
                    new float[]{0f, 1f},
                    new Color[]{alpha(BG, 217), alpha(BG, 115)}));
            g2.fillRect(0, 0, width, height);

            // magenta and violet light streaks
            AffineTransform saved = g2.getTransform();
            g2.rotate(Math.toRadians(-18), width / 2.0, height / 2.0);
            g2.setColor(alpha(ACCENT, 26));
            for (int i = -3; i < 7; i++) {
                g2.fillRect((int) (width / 2.0 - width + i * 96), -height, 26, height * 3);
            }
            g2.setColor(alpha(ACCENT_2, 24));
            for (int i = -3; i < 7; i++) {
                g2.fillRect((int) (width / 2.0 - width + i * 96) + 44, -height, 12, height * 3);
            }
            g2.setTransform(saved);

            glow(g2, width * 0.85f, height * 0.12f, width * 0.9f, ACCENT, 0.16f);
            glow(g2, width * 0.1f, height * 0.95f, width * 0.8f, ACCENT_2, 0.16f);
            g2.dispose();
            return image;
        }
    }

    // ---------------- building blocks ----------------

    private static void paintCard(Graphics2D g2, int width, int height, boolean hover) {
        Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, width - 1f, height - 1f, CARD_ARC, CARD_ARC);
        g2.setColor(CARD);
        g2.fill(shape);
        if (hover) {
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(width * 0.5f, 0f),
                    Math.max(width, height) * 0.9f, new float[]{0f, 1f},
                    new Color[]{alpha(ACCENT, 30), alpha(ACCENT, 0)}));
            g2.fill(shape);
        }
        g2.setColor(hover ? alpha(ACCENT, 130) : BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(shape);
    }

    /** A rounded dark card with a magenta hairline border and a hover glow. */
    public static JPanel card() {
        return card(new BorderLayout(10, 10));
    }

    public static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            private static final long serialVersionUID = 1L;

            private boolean hover;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                paintCard(g2, getWidth(), getHeight(), hover);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            public void addNotify() {
                super.addNotify();
                if (getMouseListeners().length == 0) {
                    addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            hover = true;
                            repaint();
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            hover = false;
                            repaint();
                        }
                    });
                }
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        return panel;
    }

    /** A card with a gym photo behind it and a dark wash so the text stays readable. */
    public static JPanel photoCard(String photoName, float photoOpacity, LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, CARD_ARC, CARD_ARC);
                Shape savedClip = g2.getClip();
                g2.clip(shape);
                g2.setColor(CARD);
                g2.fill(shape);
                paintPhotoCover(g2, photo(photoName), w, h, photoOpacity);
                // dark scrim behind the label column, clearing to the right so the
                // photo stays visible behind the values but the text still reads
                paintWash(g2, w, h, 217, 95);
                paintWashDown(g2, w, h, 0, 120);
                g2.setClip(savedClip);
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        return panel;
    }

    /**
     * Header band: the screen photo cover-cropped with rounded corners, a dark
     * scrim over it, and the screen title and subtitle drawn on top.
     */
    public static JPanel heroBand(String photoName, String title, String subtitle) {
        JPanel band = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, CARD_ARC, CARD_ARC);
                Shape savedClip = g2.getClip();
                g2.clip(shape);
                g2.setColor(CARD);
                g2.fill(shape);
                paintPhotoCover(g2, photo(photoName), w, h, 0.58f);
                g2.setColor(alpha(BG, 110));
                g2.fillRect(0, 0, w, h);
                g2.setPaint(new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(w * 0.7f, 0),
                        new float[]{0f, 1f}, new Color[]{alpha(BG, 120), alpha(BG, 0)}));
                g2.fillRect(0, 0, w, h);
                g2.setClip(savedClip);
                g2.setColor(alpha(ACCENT, 80));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        band.setOpaque(false);
        band.setPreferredSize(new Dimension(0, 90));
        band.setMinimumSize(new Dimension(0, 90));
        band.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE);
        titleLabel.setForeground(Color.WHITE);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(SMALL);
        subtitleLabel.setForeground(new Color(0xEFDCEA));

        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);
        text.add(titleLabel, BorderLayout.NORTH);
        text.add(subtitleLabel, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout(12, 0));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 22, 0, 22));
        wrap.add(Glyph.of(title), BorderLayout.WEST);
        wrap.add(text, BorderLayout.CENTER);
        band.add(wrap, BorderLayout.WEST);
        return band;
    }

    /** A thin rounded photo band with a 65% dark scrim, used as a hero strip. */
    public static JPanel photoBand(String photoName, int height) {
        JPanel band = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, CARD_ARC, CARD_ARC);
                Shape savedClip = g2.getClip();
                g2.clip(shape);
                g2.setColor(CARD);
                g2.fill(shape);
                paintPhotoCover(g2, photo(photoName), w, h, 1f);
                g2.setColor(alpha(BG, 166));
                g2.fillRect(0, 0, w, h);
                g2.setClip(savedClip);
                g2.setColor(alpha(ACCENT, 70));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        band.setOpaque(false);
        band.setPreferredSize(new Dimension(0, height));
        band.setMinimumSize(new Dimension(0, height));
        band.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return band;
    }

    /** A translucent card, used over the login photo so the image shows through. */
    public static JPanel glassCard(LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 22, 22);
                g2.setColor(alpha(CARD, 228));
                g2.fill(shape);
                g2.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.5f, 0f), Math.max(w, h),
                        new float[]{0f, 1f}, new Color[]{alpha(ACCENT, 22), alpha(ACCENT, 0)}));
                g2.fill(shape);
                g2.setColor(alpha(ACCENT, 90));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(26, 28, 24, 28));
        return panel;
    }

    /** Gradient bar + title + subtitle, used at the top of the simple screens. */
    public static JPanel header(String title, String subtitle) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE);
        titleLabel.setForeground(TEXT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(SMALL);
        subtitleLabel.setForeground(MUTED);

        JPanel text = new JPanel(new BorderLayout(0, 3));
        text.setOpaque(false);
        text.add(titleLabel, BorderLayout.NORTH);
        text.add(subtitleLabel, BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(Glyph.of(title), BorderLayout.WEST);
        header.add(text, BorderLayout.CENTER);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        return header;
    }

    /** Root panel of a screen without the sidebar (register): header + content. */
    public static JPanel root(String title, String subtitle) {
        Background root = new Background();
        root.setBorder(new EmptyBorder(22, 26, 20, 26));
        root.add(header(title, subtitle), BorderLayout.NORTH);
        return root;
    }

    // ---------------- buttons ----------------

    public static final int KIND_PRIMARY = 0;
    public static final int KIND_SECONDARY = 1;
    public static final int KIND_GHOST = 2;

    public static JButton primary(String text) {
        return new Button(text, KIND_PRIMARY);
    }

    public static JButton secondary(String text) {
        return new Button(text, KIND_SECONDARY);
    }

    public static JButton ghost(String text) {
        return new Button(text, KIND_GHOST);
    }

    /** Pill button: primary filled with the gradient, secondary outlined, ghost flat. */
    public static class Button extends JButton {
        private static final long serialVersionUID = 1L;

        private final int kind;

        public Button(String text, int kind) {
            super(text);
            this.kind = kind;
            setFont(kind == KIND_GHOST ? BASE : BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            int top = kind == KIND_GHOST ? 8 : 11;
            int left = kind == KIND_GHOST ? 14 : 22;
            setBorder(new EmptyBorder(top, left, top, left));
            updateForeground(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    updateForeground(true);
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    updateForeground(false);
                    repaint();
                }
            });
            getModel().addChangeListener(e -> repaint());
        }

        private void updateForeground(boolean hover) {
            if (kind == KIND_PRIMARY) {
                setForeground(Color.WHITE);
            } else if (kind == KIND_SECONDARY) {
                setForeground(hover ? Color.WHITE : ACCENT_TEXT);
            } else {
                setForeground(hover ? ACCENT_TEXT : MUTED);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean pressed = getModel().isPressed();
            boolean hover = getModel().isRollover() && isEnabled();
            if (kind == KIND_PRIMARY) {
                // soft outer glow
                for (int i = 3; i >= 1; i--) {
                    g2.setColor(alpha(ACCENT, pressed ? 0 : 26 / i));
                    g2.fillRoundRect(-i, -i + 1, w + i * 2, h + i * 2, ARC + i * 2, ARC + i * 2);
                }
                if (!isEnabled()) {
                    g2.setColor(CARD_3);
                    g2.fillRoundRect(0, 0, w, h, ARC, ARC);
                } else {
                    g2.setPaint(new GradientPaint(0, 0, pressed ? ACCENT_DARK : ACCENT,
                            w, h, pressed ? ACCENT_2 : (hover ? new Color(0xC24BFF) : ACCENT_2)));
                    g2.fillRoundRect(0, 0, w, h, ARC, ARC);
                }
                g2.setColor(alpha(Color.WHITE, 60));
                g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
            } else if (kind == KIND_SECONDARY) {
                g2.setColor(hover ? alpha(ACCENT, 40) : alpha(ACCENT, 14));
                g2.fillRoundRect(0, 0, w, h, ARC, ARC);
                g2.setColor(hover ? ACCENT : alpha(ACCENT, 140));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
            } else if (hover) {
                g2.setColor(alpha(ACCENT, 26));
                g2.fillRoundRect(0, 0, w, h, ARC, ARC);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------------- labels and fields ----------------

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BASE);
        label.setForeground(BODY_TEXT);
        return label;
    }

    public static JLabel small(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL);
        label.setForeground(MUTED);
        return label;
    }

    /** Small uppercase caption with the letters spaced out. */
    public static JLabel caption(String text) {
        Spaced label = new Spaced(text == null ? "" : text.toUpperCase(), 1);
        label.setFont(TINY);
        label.setForeground(MUTED);
        return label;
    }

    private static class Spaced extends JLabel {
        private static final long serialVersionUID = 1L;

        private final int extra;

        Spaced(String text, int extra) {
            super(text);
            this.extra = extra;
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            String text = getText();
            if (text != null && text.length() > 1) {
                size.width += (text.length() - 1) * extra;
            }
            return size;
        }

        @Override
        protected void paintComponent(Graphics g) {
            String text = getText();
            if (text == null || text.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics metrics = g2.getFontMetrics();
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            int x = 0;
            for (int i = 0; i < text.length(); i++) {
                String character = text.substring(i, i + 1);
                g2.drawString(character, x, y);
                x += metrics.stringWidth(character) + extra;
            }
            g2.dispose();
        }
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel bigNumber(String text) {
        JLabel label = new JLabel(text);
        label.setFont(NUMBER);
        label.setForeground(TEXT);
        return label;
    }

    /** Rounded dark field that draws its own magenta border, brighter on focus. */
    public static JTextField field(String placeholder) {
        JTextField field = new JTextField() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                if (Boolean.TRUE.equals(getClientProperty("Ui.inRow"))) {
                    super.paintComponent(g);
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), FIELD_ARC, FIELD_ARC);
                g2.setColor(hasFocus() ? alpha(ACCENT, 190) : BORDER_SOFT);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, FIELD_ARC, FIELD_ARC);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleField(field, placeholder);
        return field;
    }

    public static JPasswordField passwordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                if (Boolean.TRUE.equals(getClientProperty("Ui.inRow"))) {
                    super.paintComponent(g);
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), FIELD_ARC, FIELD_ARC);
                g2.setColor(hasFocus() ? alpha(ACCENT, 190) : BORDER_SOFT);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, FIELD_ARC, FIELD_ARC);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleField(field, placeholder);
        return field;
    }

    private static void styleField(JTextField field, String placeholder) {
        field.setOpaque(false);
        field.setFont(BASE);
        field.setForeground(TEXT);
        field.setCaretColor(ACCENT);
        field.setBorder(new EmptyBorder(10, 14, 10, 14));
        if (placeholder != null && !placeholder.isEmpty()) {
            field.putClientProperty("JTextField.placeholderText", placeholder);
        }
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
    }

    /**
     * Puts a field inside a rounded row with an icon on the left, the way the
     * login form looks: [ icon ] [ field ].
     */
    public static JPanel fieldRow(int icon, String glyph, JTextField field) {
        field.putClientProperty("Ui.inRow", Boolean.TRUE);
        field.setBorder(new EmptyBorder(0, 0, 0, 12));

        JPanel row = new JPanel(new BorderLayout(10, 0)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), FIELD_ARC, FIELD_ARC);
                g2.setColor(field.hasFocus() ? alpha(ACCENT, 190) : BORDER_SOFT);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, FIELD_ARC, FIELD_ARC);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(0, 12, 0, 4));
        row.add(new Glyph(icon, glyph, 22), BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                row.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                row.repaint();
            }
        });
        return row;
    }

    /** A round icon with a gradient ring around it (the lock on the login card). */
    public static JComponent ringIcon(int icon, String glyph, int size) {
        JComponent component = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(alpha(ACCENT, 30));
                g2.fillOval(0, 0, w - 1, h - 1);
                g2.setPaint(new GradientPaint(0, 0, ACCENT, w, h, ACCENT_2));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawOval(1, 1, w - 3, h - 3);
                Glyph.paintShape(g2, icon, glyph, 0, 0, Math.min(w, h), Color.WHITE);
                g2.dispose();
            }
        };
        component.setPreferredSize(new Dimension(size, size));
        component.setMinimumSize(new Dimension(size, size));
        component.setMaximumSize(new Dimension(size, size));
        return component;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(BASE);
        box.setForeground(TEXT);
        box.setBackground(CARD_2);
        box.setBorder(new EmptyBorder(4, 6, 4, 6));
        return box;
    }

    public static JTextArea textArea(int rows, int columns) {
        JTextArea area = new JTextArea(rows, columns);
        area.setEditable(false);
        area.setFont(MONO);
        area.setForeground(BODY_TEXT);
        area.setBackground(CARD);
        area.setCaretColor(ACCENT);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        return area;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(CARD);
        pane.setOpaque(false);
        return pane;
    }

    /** Scroll pane over a stack of cards: the page background shows through. */
    public static JScrollPane scrollList(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setBackground(BG);
        return pane;
    }

    /** Status line for the bottom of a screen (green ok, red error). */
    public static JLabel statusLine() {
        JLabel label = new JLabel(" ");
        label.setFont(SMALL);
        label.setForeground(MUTED);
        return label;
    }

    public static void setStatus(JLabel label, String message, boolean error) {
        label.setText(message == null || message.isEmpty() ? " " : message);
        label.setForeground(error ? BAD : GOOD);
    }

    /** Small rounded pill, used for scores and counts. */
    public static JLabel badge(String text, Color color) {
        final boolean gradient = color != null && color.getRGB() == ACCENT.getRGB();
        JLabel badge = new JLabel(text) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (gradient) {
                    g2.setPaint(gradient(getWidth()));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                } else {
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setBackground(color == null ? CARD_3 : color);
        badge.setForeground(Color.WHITE);
        badge.setFont(TINY);
        badge.setBorder(new EmptyBorder(5, 12, 5, 12));
        return badge;
    }

    // ---------------- stat card ----------------

    /** Card with an icon badge, a caption, a big value and a gradient progress bar. */
    public static class StatCard extends JPanel {
        private static final long serialVersionUID = 1L;

        private final JLabel valueLabel = new JLabel("-");
        private double progress = -1;

        public StatCard(String captionText, String unit) {
            this(captionText, unit, ICON_BARS, GLYPH_BARS);
        }

        public StatCard(String captionText, String unit, int icon, String glyph) {
            super(new BorderLayout(0, 10));
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 26, 18));

            JPanel top = new JPanel();
            top.setOpaque(false);
            top.setLayout(new BoxLayout(top, BoxLayout.X_AXIS));
            Glyph badge = new Glyph(icon, glyph, 32, true);
            badge.setAlignmentY(Component.CENTER_ALIGNMENT);
            JLabel captionLabel = caption(captionText);
            captionLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
            top.add(badge);
            top.add(javax.swing.Box.createHorizontalStrut(10));
            top.add(captionLabel);
            top.add(javax.swing.Box.createHorizontalGlue());

            valueLabel.setFont(NUMBER);
            valueLabel.setForeground(TEXT);

            JLabel unitLabel = new JLabel(unit == null ? "" : unit);
            unitLabel.setFont(new Font(FAMILY, Font.PLAIN, 11));
            unitLabel.setForeground(MUTED);
            unitLabel.setVerticalAlignment(SwingConstants.BOTTOM);
            unitLabel.setBorder(new EmptyBorder(0, 8, 6, 0));

            JPanel valueRow = new JPanel(new BorderLayout());
            valueRow.setOpaque(false);
            valueRow.add(valueLabel, BorderLayout.WEST);
            valueRow.add(unitLabel, BorderLayout.CENTER);

            add(top, BorderLayout.NORTH);
            add(valueRow, BorderLayout.CENTER);
        }

        public void setValue(String value) {
            valueLabel.setText(value);
        }

        /** 0..1 fills the bar; anything below 0 hides it. */
        public void setProgress(double fraction) {
            progress = fraction;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintCard(g2, getWidth(), getHeight(), false);

            int barX = 18;
            int barWidth = getWidth() - barX - 18;
            int barY = getHeight() - 16;
            if (progress >= 0 && barWidth > 0) {
                g2.setColor(CARD_3);
                g2.fillRoundRect(barX, barY, barWidth, 4, 4, 4);
                int filled = (int) Math.round(barWidth * Math.max(0, Math.min(1, progress)));
                if (filled > 0) {
                    g2.setPaint(new GradientPaint(barX, 0, ACCENT, barX + barWidth, 0, ACCENT_2));
                    g2.fillRoundRect(barX, barY, Math.max(4, filled), 4, 4, 4);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Thin gradient progress bar, used under a caption when a screen has a count. */
    public static class Progress extends JComponent {
        private static final long serialVersionUID = 1L;

        private double value = 0;

        public Progress() {
            setPreferredSize(new Dimension(0, 6));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            setMinimumSize(new Dimension(0, 6));
        }

        public void setValue(double fraction) {
            value = Math.max(0, Math.min(1, fraction));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD_3);
            g2.fillRoundRect(0, 1, getWidth(), 4, 4, 4);
            int filled = (int) Math.round(getWidth() * value);
            if (filled > 0) {
                g2.setPaint(gradient(getWidth()));
                g2.fillRoundRect(0, 1, Math.max(4, filled), 4, 4, 4);
            }
            g2.dispose();
        }
    }

    /** Simple card: caption, value, hint. */
    public static JPanel statCard(String captionText, String value, String hint) {
        JPanel card = card(new BorderLayout(2, 2));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.add(caption(captionText), BorderLayout.NORTH);
        card.add(bigNumber(value), BorderLayout.CENTER);
        card.add(small(hint), BorderLayout.SOUTH);
        return card;
    }

    // ---------------- tables ----------------

    public static JTable table(DefaultTableModel model) {
        final JTable table = new JTable(model);
        final int[] hoverRow = {-1};
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(BASE);
        table.setForeground(BODY_TEXT);
        table.setBackground(CARD);
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(TINY);
        table.getTableHeader().setBackground(CARD_2);
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        source, value, selected, focused, row, column);
                label.setText(value == null ? "" : value.toString().toUpperCase());
                label.setBackground(CARD_2);
                label.setForeground(MUTED);
                label.setFont(TINY);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, alpha(ACCENT, 90)),
                        new EmptyBorder(0, 14, 0, 14)));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        source, value, selected, focused, row, column);
                if (selected) {
                    label.setBackground(ACCENT_SOFT);
                    label.setForeground(TEXT);
                } else {
                    label.setBackground(row == hoverRow[0] ? new Color(0x25132B) : CARD);
                    label.setForeground(BODY_TEXT);
                }
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_ROW),
                        new EmptyBorder(0, 14, 0, 14)));
                return label;
            }
        });
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row != hoverRow[0]) {
                    hoverRow[0] = row;
                    table.repaint();
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow[0] = -1;
                table.repaint();
            }
        });
        return table;
    }

    // ---------------- small helpers ----------------

    /** Vertical stack that keeps the width of the viewport (no horizontal scrolling). */
    public static class Column extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;

        public Column() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 140;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    public static JPanel spacer(int height) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, height));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return panel;
    }

    /** Wraps a card so a vertical stack keeps it at its natural height. */
    public static JPanel stacked(JPanel card) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        Dimension preferred = wrapper.getPreferredSize();
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
        return wrapper;
    }

    /** Caption above a field. */
    public static JPanel labelled(String captionText, Component field) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        if (captionText != null && !captionText.trim().isEmpty()) {
            panel.add(caption(captionText), BorderLayout.NORTH);
        }
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    /** A bullet line for the login panel. */
    public static JPanel bullet(String text) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        JLabel dot = new JLabel("\u2022");
        dot.setFont(new Font(FAMILY, Font.BOLD, 16));
        dot.setForeground(ACCENT);
        dot.setVerticalAlignment(SwingConstants.TOP);
        row.add(dot, BorderLayout.WEST);
        JLabel label = new JLabel(text);
        label.setFont(BASE);
        label.setForeground(BODY_TEXT);
        row.add(label, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    /** A feature row for the login panel: icon badge, a title and one line of text. */
    public static JPanel feature(int icon, String glyph, String title, String text) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.add(new Glyph(icon, glyph, 34, true), BorderLayout.WEST);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(FAMILY, Font.BOLD, 13));
        titleLabel.setForeground(Color.WHITE);
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font(FAMILY, Font.PLAIN, 11));
        textLabel.setForeground(new Color(0xE0C6D6));

        JPanel stack = new JPanel(new BorderLayout(0, 2));
        stack.setOpaque(false);
        stack.add(titleLabel, BorderLayout.NORTH);
        stack.add(textLabel, BorderLayout.CENTER);
        row.add(stack, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    /** Left half of the login screen: the gym photo with a dark gradient over it. */
    public static JPanel brandPanel() {
        return new BrandPanel();
    }

    /** Segmented User / Admin toggle used by the login screen. */
    public static JToggleButton segmented(String text, boolean selected) {
        return new Segment(text, selected);
    }

    private static class Segment extends JToggleButton {
        private static final long serialVersionUID = 1L;

        Segment(String text, boolean selected) {
            super(text, selected);
            setFont(BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 16));
            setForeground(selected ? Color.WHITE : MUTED);
            getModel().addChangeListener(e -> {
                setForeground(isSelected() ? Color.WHITE : MUTED);
                repaint();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setPaint(gradient(getWidth()));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            } else {
                g2.setColor(alpha(ACCENT, 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
