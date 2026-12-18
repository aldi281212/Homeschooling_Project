package id.edu.homeschool.ui.design;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Design tokens for the whole application. Every colour, font and spacing value used by the
 * interface comes from here so the portal, the auth screen and every page stay visually consistent.
 *
 * <p>The palette follows an Apple Liquid Glass direction: a deep, cinematic canvas lit by soft
 * indigo, violet and cyan blooms, layered translucent surfaces with a bright inner rim, and a
 * restrained indigo accent. The dark palette is the default because it shows the translucency
 * best; the light palette keeps the same hierarchy for bright environments. Both palettes are
 * selected once at start-up with {@code -Dhomelearn.theme=light} and never mutate at runtime,
 * which keeps the existing static component architecture intact.</p>
 *
 * <p>Text colours stay fully opaque so readability never depends on the translucency of the
 * surface below it.</p>
 */
public final class Theme {

    /** Requested appearance; {@code dark} unless {@code -Dhomelearn.theme=light} is set. */
    private static final String MODE = System.getProperty("homelearn.theme", "dark").toLowerCase(Locale.ROOT);
    /** True when the dark palette is active. */
    public static final boolean DARK = !MODE.equals("light");

    /* ---------- canvas ---------- */

    /** Top colour of the application background gradient. */
    public static final Color CANVAS_TOP = DARK
            ? new Color(0x06, 0x09, 0x11) : new Color(0xF7, 0xF9, 0xFF);
    /** Bottom colour of the application background gradient. */
    public static final Color CANVAS_BOTTOM = DARK
            ? new Color(0x0B, 0x11, 0x20) : new Color(0xED, 0xF1, 0xFA);
    /**
     * Fully transparent canvas colour. Panels painted with it keep the gradient behind them
     * visible, which is what gives the layered glass composition its depth.
     */
    public static final Color CANVAS = new Color(0, 0, 0, 0);

    /** Primary ambient bloom of the canvas (indigo / ice blue). */
    public static final Color CANVAS_GLOW_A = DARK
            ? new Color(0x4F, 0x46, 0xE5, 74) : new Color(0x3B, 0x82, 0xF6, 46);
    /** Secondary ambient bloom of the canvas (violet / lavender). */
    public static final Color CANVAS_GLOW_B = DARK
            ? new Color(0x8B, 0x5C, 0xF6, 66) : new Color(0x8B, 0x5C, 0xF6, 40);
    /** Cool counter-light that keeps the composition from turning monochrome. */
    public static final Color CANVAS_GLOW_C = DARK
            ? new Color(0x22, 0xD3, 0xEE, 34) : new Color(0x06, 0xB6, 0xD4, 30);
    /** Vignette painted over the canvas edges to focus the centre of the window. */
    public static final Color CANVAS_VIGNETTE = DARK
            ? new Color(0x00, 0x00, 0x00, 92) : new Color(0x1E, 0x29, 0x3B, 18);

    /* ---------- glass surfaces ---------- */

    /** Standard frosted surface used for cards, sidebars and bars. */
    public static final Color GLASS = DARK
            ? new Color(255, 255, 255, 14) : new Color(255, 255, 255, 205);
    /** Slightly denser frosted surface used for the large entry surfaces. */
    public static final Color GLASS_CARD = DARK
            ? new Color(255, 255, 255, 22) : new Color(255, 255, 255, 226);
    /** Denser frosted surface used where content readability matters most. */
    public static final Color GLASS_SOLID = DARK
            ? new Color(0x0C, 0x12, 0x20, 228) : new Color(255, 255, 255, 242);
    /** Table body background; almost opaque so text never fights the gradient. */
    public static final Color GLASS_TABLE = DARK
            ? new Color(0x09, 0x0E, 0x1A, 235) : new Color(255, 255, 255, 246);
    /** Alternating table row tint. */
    public static final Color GLASS_ROW_ALT = DARK
            ? new Color(255, 255, 255, 7) : new Color(0xF4, 0xF7, 0xFD, 235);
    /** Luminous inner specular edge of a glass surface. */
    public static final Color GLASS_EDGE = DARK
            ? new Color(255, 255, 255, 54) : new Color(255, 255, 255, 235);
    /** Outer hairline that separates a glass surface from the canvas. */
    public static final Color GLASS_OUTLINE = DARK
            ? new Color(255, 255, 255, 30) : new Color(0xCB, 0xD5, 0xE8, 190);
    /** Slightly brighter surface used for the hovered state of a card. */
    public static final Color GLASS_HOVER = DARK
            ? new Color(255, 255, 255, 34) : new Color(255, 255, 255, 235);
    /** Selected or emphasised surface, for example the active navigation pill. */
    public static final Color GLASS_STRONG = DARK
            ? new Color(255, 255, 255, 46) : new Color(0xEE, 0xF2, 0xFF, 235);
    /** Soft ambient shadow cast by floating surfaces. */
    public static final Color SHADOW = DARK
            ? new Color(0x00, 0x00, 0x00, 140) : new Color(0x1E, 0x29, 0x3B, 30);
    /** Ice-blue tint used for the soft background bloom. */
    public static final Color ICE = DARK
            ? new Color(0x38, 0xBD, 0xF8, 34) : new Color(0x3B, 0x82, 0xF6, 70);
    /** Lavender tint used for the soft background bloom. */
    public static final Color LAVENDER = DARK
            ? new Color(0x8B, 0x5C, 0xF6, 40) : new Color(0x8B, 0x5C, 0xF6, 60);

    /* ---------- readable solid surfaces ---------- */

    /** Near opaque surface used behind popups and dense content. */
    public static final Color SURFACE = DARK
            ? new Color(0x0D, 0x15, 0x26) : new Color(255, 255, 255, 250);
    /** Sidebar placeholder; the sidebar paints its own glass surface. */
    public static final Color SIDEBAR = new Color(255, 255, 255, 0);

    /* ---------- fields and rows ---------- */

    /** Body of an unfocused input. */
    public static final Color FIELD = DARK
            ? new Color(255, 255, 255, 16) : new Color(255, 255, 255, 235);
    /** Body of a focused input. */
    public static final Color FIELD_FOCUS = DARK
            ? new Color(255, 255, 255, 24) : new Color(255, 255, 255, 250);
    /** Header band of a data table. */
    public static final Color TABLE_HEADER = DARK
            ? new Color(255, 255, 255, 10) : new Color(0xF1, 0xF5, 0xFB, 235);
    /** Row tint under the pointer. */
    public static final Color ROW_HOVER = DARK
            ? new Color(0x7C, 0x8C, 0xFF, 18) : new Color(0x4F, 0x6B, 0xFF, 14);
    /** Row tint of the selected record. */
    public static final Color ROW_SELECTED = DARK
            ? new Color(0x7C, 0x8C, 0xFF, 40) : new Color(0x4F, 0x6B, 0xFF, 30);
    /** White specular line painted on top of a glass shape. */
    public static final Color SHEEN = DARK
            ? new Color(255, 255, 255, 120) : new Color(255, 255, 255, 210);

    /* ---------- lines ---------- */

    /** Subtle border. */
    public static final Color BORDER = DARK
            ? new Color(0x94, 0xA3, 0xB8, 40) : new Color(0xDC, 0xE4, 0xF2);
    public static final Color BORDER_STRONG = DARK
            ? new Color(0x81, 0x8C, 0xF8, 80) : new Color(0xC7, 0xD2, 0xFE);

    /* ---------- text ---------- */

    /** Primary text, high contrast on both palettes. */
    public static final Color TEXT = DARK
            ? new Color(0xF4, 0xF7, 0xFC) : new Color(0x10, 0x1B, 0x33);
    /** Secondary text for subtitles, labels and hints. */
    public static final Color TEXT_MUTED = DARK
            ? new Color(0xA6, 0xB4, 0xC9) : new Color(0x5B, 0x6B, 0x84);
    /** Subtle text for placeholders and inactive captions. */
    public static final Color TEXT_SUBTLE = DARK
            ? new Color(0x6C, 0x7C, 0x93) : new Color(0x8B, 0x99, 0xAD);
    public static final Color TEXT_ON_ACCENT = Color.WHITE;

    /* ---------- accent ---------- */

    /** Primary indigo accent. */
    public static final Color ACCENT = DARK
            ? new Color(0x7C, 0x8C, 0xFF) : new Color(0x4F, 0x6B, 0xFF);
    /** Deep indigo paired with the primary accent in restrained gradients. */
    public static final Color ACCENT_DEEP = DARK
            ? new Color(0x4F, 0x46, 0xE5) : new Color(0x37, 0x30, 0xA3);
    /** Lavender accent for luminous highlights and blooms. */
    public static final Color ACCENT_LAVENDER = DARK
            ? new Color(0xC4, 0xB5, 0xFD) : new Color(0x8B, 0x5C, 0xF6);
    public static final Color ACCENT_HOVER = DARK
            ? new Color(0x97, 0xA3, 0xFF) : new Color(0x3D, 0x5A, 0xF0);
    public static final Color ACCENT_PRESSED = DARK
            ? new Color(0x43, 0x38, 0xCA) : new Color(0x2E, 0x46, 0xC9);
    public static final Color ACCENT_SOFT = DARK
            ? new Color(0x63, 0x66, 0xF1, 40) : new Color(0xEE, 0xF2, 0xFF);
    public static final Color ACCENT_BORDER = DARK
            ? new Color(0x81, 0x8C, 0xF8, 110) : new Color(0xC7, 0xD2, 0xFE);
    /** Top stop of the primary action gradient. */
    public static final Color ACCENT_TOP = DARK
            ? new Color(0x8B, 0x93, 0xFF) : new Color(0x6D, 0x86, 0xFF);
    /** Bottom stop of the primary action gradient. */
    public static final Color ACCENT_BOTTOM = DARK
            ? new Color(0x5B, 0x4B, 0xE0) : new Color(0x43, 0x38, 0xCA);
    /** Soft glow around a primary action or the active navigation entry. */
    public static final Color GLOW = DARK
            ? new Color(0x63, 0x66, 0xF1, 70) : new Color(0x4F, 0x6B, 0xFF, 50);

    /* ---------- status ---------- */

    public static final Color SUCCESS = DARK
            ? new Color(0x34, 0xD3, 0x99) : new Color(0x05, 0x96, 0x69);
    public static final Color SUCCESS_SOFT = DARK
            ? new Color(0x10, 0xB9, 0x81, 36) : new Color(0xEC, 0xFD, 0xF5);
    public static final Color SUCCESS_BORDER = DARK
            ? new Color(0x34, 0xD3, 0x99, 80) : new Color(0xA7, 0xF3, 0xD0);

    public static final Color WARNING = DARK
            ? new Color(0xFB, 0xBF, 0x24) : new Color(0xD9, 0x77, 0x06);
    public static final Color WARNING_SOFT = DARK
            ? new Color(0xF5, 0x9E, 0x0B, 34) : new Color(0xFF, 0xFB, 0xEB);
    public static final Color WARNING_BORDER = DARK
            ? new Color(0xFB, 0xBF, 0x24, 80) : new Color(0xFD, 0xE6, 0x8A);

    public static final Color DANGER = DARK
            ? new Color(0xFB, 0x71, 0x85) : new Color(0xE1, 0x1D, 0x48);
    public static final Color DANGER_SOFT = DARK
            ? new Color(0xF4, 0x3F, 0x5E, 36) : new Color(0xFF, 0xF1, 0xF4);
    public static final Color DANGER_BORDER = DARK
            ? new Color(0xFB, 0x71, 0x85, 85) : new Color(0xFE, 0xCD, 0xD3);

    public static final Color INFO = DARK
            ? new Color(0x60, 0xA5, 0xFA) : new Color(0x25, 0x63, 0xEB);
    public static final Color INFO_SOFT = DARK
            ? new Color(0x3B, 0x82, 0xF6, 34) : new Color(0xEF, 0xF6, 0xFF);
    public static final Color INFO_BORDER = DARK
            ? new Color(0x60, 0xA5, 0xFA, 80) : new Color(0xBF, 0xDB, 0xFE);

    /** Neutral status tone used for archived or already consumed records. */
    public static final Color NEUTRAL = DARK
            ? new Color(0x94, 0xA3, 0xB8) : new Color(0x64, 0x74, 0x8B);
    /** Soft background of the neutral pill. */
    public static final Color NEUTRAL_SOFT = DARK
            ? new Color(0x94, 0xA3, 0xB8, 24) : new Color(0xF1, 0xF5, 0xF9);
    public static final Color NEUTRAL_BORDER = DARK
            ? new Color(0x94, 0xA3, 0xB8, 50) : new Color(0xE2, 0xE8, 0xF0);

    /* ---------- accents used by the summary icons ---------- */

    public static final Color TINT_INDIGO = DARK
            ? new Color(0xA5, 0xB4, 0xFC) : new Color(0x43, 0x38, 0xCA);
    public static final Color TINT_SKY = DARK
            ? new Color(0x67, 0xE8, 0xF9) : new Color(0x02, 0x84, 0xC7);
    public static final Color TINT_TEAL = DARK
            ? new Color(0x5E, 0xEA, 0xD4) : new Color(0x0D, 0x94, 0x88);
    public static final Color TINT_VIOLET = DARK
            ? new Color(0xC4, 0xB5, 0xFD) : new Color(0x7C, 0x3A, 0xED);
    public static final Color TINT_AMBER = DARK
            ? new Color(0xFC, 0xD3, 0x4D) : new Color(0xD9, 0x77, 0x06);
    public static final Color TINT_ROSE = DARK
            ? new Color(0xFD, 0xA4, 0xAF) : new Color(0xE1, 0x1D, 0x48);

    /** Colour of the focus ring that marks the keyboard focus of a control. */
    public static final Color FOCUS = DARK
            ? new Color(0x81, 0x8C, 0xF8) : new Color(0x4F, 0x6B, 0xFF);

    /* ---------- typography ---------- */

    private static final String FAMILY = resolveFamily("Inter", "Segoe UI Variable Text", "Segoe UI", "Tahoma", "SansSerif");
    public static final Font FONT_10 = new Font(FAMILY, Font.PLAIN, 10);
    public static final Font FONT_10_BOLD = new Font(FAMILY, Font.BOLD, 10);
    public static final Font FONT_11 = new Font(FAMILY, Font.PLAIN, 11);
    public static final Font FONT_11_BOLD = new Font(FAMILY, Font.BOLD, 11);
    public static final Font FONT_12 = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font FONT_12_BOLD = new Font(FAMILY, Font.BOLD, 12);
    public static final Font FONT_13 = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font FONT_13_BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font FONT_14 = new Font(FAMILY, Font.PLAIN, 14);
    public static final Font FONT_14_SEMIBOLD = new Font(FAMILY, Font.BOLD, 14);
    public static final Font FONT_16 = new Font(FAMILY, Font.PLAIN, 16);
    public static final Font FONT_16_BOLD = new Font(FAMILY, Font.BOLD, 16);
    public static final Font FONT_20 = new Font(FAMILY, Font.BOLD, 20);
    public static final Font FONT_24 = new Font(FAMILY, Font.BOLD, 24);
    public static final Font FONT_28 = new Font(FAMILY, Font.BOLD, 28);

    /* ---------- spacing scale ---------- */

    public static final int SPACE_1 = 4;
    public static final int SPACE_2 = 8;
    public static final int SPACE_3 = 12;
    public static final int SPACE_4 = 16;
    public static final int SPACE_5 = 20;
    public static final int SPACE_6 = 24;
    public static final int SPACE_7 = 32;
    public static final int SPACE_8 = 40;
    public static final int SPACE_9 = 48;

    /* ---------- shape ---------- */

    /** Corner radius of the standard glass surface. */
    public static final int RADIUS = 18;
    /** Corner radius of compact surfaces such as inputs and pills. */
    public static final int RADIUS_SM = 12;
    /** Corner radius of large floating surfaces such as the sidebar. */
    public static final int RADIUS_LG = 26;
    public static final int CONTROL_HEIGHT = 40;
    public static final int SIDEBAR_WIDTH = 248;

    private Theme() { }

    /** True when the dark palette is active. */
    public static boolean isDark() { return DARK; }

    private static String resolveFamily(String... candidates) {
        try {
            Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidate : candidates) {
                if (available.contains(candidate)) return candidate;
            }
        } catch (RuntimeException ignored) {
            // Headless or restricted environments fall back to the logical font below.
        }
        return Font.SANS_SERIF;
    }

    /** Returns a copy of the colour with a different alpha channel. */
    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    /**
     * Flattens a translucent colour onto a solid base and returns the opaque result.
     *
     * <p>A Swing component that reports itself as opaque must paint every pixel. When such a
     * component (a table, a cell renderer, a viewport) is given a translucent background, the old
     * pixels stay visible below the new fill, so a repaint draws the text a second time on top of
     * the previous one. That is the "duplicated name" that showed up when the pointer moved over a
     * row. Painting the flattened colour removes the effect while the look stays the same.</p>
     */
    public static Color over(Color overlay, Color base) {
        float a = overlay.getAlpha() / 255f;
        int red = Math.round(overlay.getRed() * a + base.getRed() * (1 - a));
        int green = Math.round(overlay.getGreen() * a + base.getGreen() * (1 - a));
        int blue = Math.round(overlay.getBlue() * a + base.getBlue() * (1 - a));
        return new Color(red, green, blue);
    }

    /** The solid colour behind table bodies: the table surface flattened onto the canvas. */
    public static final Color TABLE_BASE = DARK ? new Color(0x09, 0x0E, 0x1A) : new Color(0xFF, 0xFF, 0xFF);

    /** Mixes the colour towards white. */
    public static Color lighten(Color color, float amount) {
        return mix(color, Color.WHITE, amount);
    }

    /** Mixes the colour towards black. */
    public static Color darken(Color color, float amount) {
        return mix(color, new Color(0, 0, 0), amount);
    }

    private static Color mix(Color base, Color target, float amount) {
        float clamped = Math.max(0f, Math.min(1f, amount));
        int red = Math.round(base.getRed() + (target.getRed() - base.getRed()) * clamped);
        int green = Math.round(base.getGreen() + (target.getGreen() - base.getGreen()) * clamped);
        int blue = Math.round(base.getBlue() + (target.getBlue() - base.getBlue()) * clamped);
        int alpha = Math.round(base.getAlpha() + (target.getAlpha() - base.getAlpha()) * clamped);
        return new Color(red, green, blue, alpha);
    }

    /** Resolves a status keyword to a readable label plus its soft accent colours. */
    public static StatusStyle statusOf(String status) {
        if (status == null) return neutral();
        String value = status.toUpperCase(Locale.ROOT);
        return switch (value) {
            case "ACTIVE", "APPROVED", "TERCAI", "SELESAI", "TERCAPAI" ->
                    new StatusStyle(SUCCESS, SUCCESS_SOFT, SUCCESS_BORDER);
            case "PENDING", "BELUM SELESAI", "DALAM PROSES", "MENUNGGU" ->
                    new StatusStyle(WARNING, WARNING_SOFT, WARNING_BORDER);
            case "REJECTED", "TERLAMBAT", "TERBATAS", "EXPIRED", "DITOLAK", "KEDALUWARSA" ->
                    new StatusStyle(DANGER, DANGER_SOFT, DANGER_BORDER);
            case "USED", "REVOKED", "ENDED", "TERDAKIR", "SUDAH DIPAKAI", "DICABUT" -> neutral();
            default -> new StatusStyle(INFO, INFO_SOFT, INFO_BORDER);
        };
    }

    /** The neutral tone used for records that are no longer active. */
    public static StatusStyle neutral() {
        return new StatusStyle(NEUTRAL, NEUTRAL_SOFT, NEUTRAL_BORDER);
    }

    public record StatusStyle(Color foreground, Color background, Color border) {
        public StatusStyle(Color foreground, Color background) {
            this(foreground, background, Theme.alpha(foreground, 50));
        }
    }
}
