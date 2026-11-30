package ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/** Fonte pixel art 5x7 desenhada com fillRect. Acentos são pixels extras sobre a letra base. */
public final class PixelFont {

    public static final int GLYPH_WIDTH = 5;
    public static final int GLYPH_HEIGHT = 7;
    public static final int ADVANCE = GLYPH_WIDTH + 1; // largura da letra + 1 pixel de espaço

    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    private static void def(char c, String rows) {
        GLYPHS.put(c, rows.split(","));
    }

    static {
        def('A', ".###.,#...#,#...#,#####,#...#,#...#,#...#");
        def('B', "####.,#...#,#...#,####.,#...#,#...#,####.");
        def('C', ".####,#....,#....,#....,#....,#....,.####");
        def('D', "####.,#...#,#...#,#...#,#...#,#...#,####.");
        def('E', "#####,#....,#....,####.,#....,#....,#####");
        def('F', "#####,#....,#....,####.,#....,#....,#....");
        def('G', ".####,#....,#....,#..##,#...#,#...#,.###.");
        def('H', "#...#,#...#,#...#,#####,#...#,#...#,#...#");
        def('I', "#####,..#..,..#..,..#..,..#..,..#..,#####");
        def('J', "..###,...#.,...#.,...#.,...#.,#..#.,.##..");
        def('K', "#...#,#..#.,#.#..,##...,#.#..,#..#.,#...#");
        def('L', "#....,#....,#....,#....,#....,#....,#####");
        def('M', "#...#,##.##,#.#.#,#.#.#,#...#,#...#,#...#");
        def('N', "#...#,##..#,#.#.#,#..##,#...#,#...#,#...#");
        def('O', ".###.,#...#,#...#,#...#,#...#,#...#,.###.");
        def('P', "####.,#...#,#...#,####.,#....,#....,#....");
        def('Q', ".###.,#...#,#...#,#...#,#.#.#,#..#.,.##.#");
        def('R', "####.,#...#,#...#,####.,#.#..,#..#.,#...#");
        def('S', ".####,#....,#....,.###.,....#,....#,####.");
        def('T', "#####,..#..,..#..,..#..,..#..,..#..,..#..");
        def('U', "#...#,#...#,#...#,#...#,#...#,#...#,.###.");
        def('V', "#...#,#...#,#...#,#...#,#...#,.#.#.,..#..");
        def('W', "#...#,#...#,#...#,#.#.#,#.#.#,##.##,#...#");
        def('X', "#...#,#...#,.#.#.,..#..,.#.#.,#...#,#...#");
        def('Y', "#...#,#...#,.#.#.,..#..,..#..,..#..,..#..");
        def('Z', "#####,....#,...#.,..#..,.#...,#....,#####");
        def('0', ".###.,#...#,#..##,#.#.#,##..#,#...#,.###.");
        def('1', "..#..,.##..,..#..,..#..,..#..,..#..,.###.");
        def('2', ".###.,#...#,....#,...#.,..#..,.#...,#####");
        def('3', "####.,....#,....#,.###.,....#,....#,####.");
        def('4', "...#.,..##.,.#.#.,#..#.,#####,...#.,...#.");
        def('5', "#####,#....,####.,....#,....#,#...#,.###.");
        def('6', "..##.,.#...,#....,####.,#...#,#...#,.###.");
        def('7', "#####,....#,...#.,..#..,.#...,.#...,.#...");
        def('8', ".###.,#...#,#...#,.###.,#...#,#...#,.###.");
        def('9', ".###.,#...#,#...#,.####,....#,...#.,.##..");
        def(' ', ".....,.....,.....,.....,.....,.....,.....");
        def('/', "....#,....#,...#.,..#..,.#...,#....,#....");
        def(':', ".....,..#..,..#..,.....,..#..,..#..,.....");
        def('-', ".....,.....,.....,#####,.....,.....,.....");
        def('.', ".....,.....,.....,.....,.....,.##..,.##..");
        def('<', "...#.,..#..,.#...,#....,.#...,..#..,...#.");
        def('>', ".#...,..#..,...#.,....#,...#.,..#..,.#...");
    }

    private PixelFont() { }

    /** Largura em pixels de tela do texto. */
    public static int width(String text, int scale) {
        int letters = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").length();
        return letters == 0 ? 0 : letters * ADVANCE * scale - scale;
    }

    /** Desenha o texto com o canto superior esquerdo da primeira letra em (x, y). */
    public static void draw(Graphics2D g, String text, int x, int y, int scale, Color color) {
        g.setColor(color);
        String decomposed = Normalizer.normalize(text.toUpperCase(), Normalizer.Form.NFD);
        int cursor = x;
        char lastBase = ' ';
        int lastX = x;
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                drawMark(g, c, lastX, y, scale);
                continue;
            }
            lastBase = c;
            lastX = cursor;
            drawGlyph(g, GLYPHS.getOrDefault(c, GLYPHS.get('-')), cursor, y, scale);
            cursor += ADVANCE * scale;
        }
    }

    public static void drawCentered(Graphics2D g, String text, int centerX, int y, int scale, Color color) {
        draw(g, text, centerX - width(text, scale) / 2, y, scale, color);
    }

    private static void drawGlyph(Graphics2D g, String[] rows, int x, int y, int scale) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fillRect(x + col * scale, y + row * scale, scale, scale);
                }
            }
        }
    }

    private static void drawMark(Graphics2D g, char mark, int x, int y, int scale) {
        int[][] pixels = switch (mark) {
            case '́' -> new int[][] { {3, -2}, {2, -1} };          // agudo
            case '̀' -> new int[][] { {1, -2}, {2, -1} };          // grave
            case '̂' -> new int[][] { {2, -2}, {1, -1}, {3, -1} }; // circunflexo
            case '̃' -> new int[][] { {1, -1}, {2, -2}, {3, -1} }; // til
            case '̧' -> new int[][] { {2, 7}, {1, 8} };            // cedilha
            default -> new int[0][];
        };
        for (int[] p : pixels) {
            g.fillRect(x + p[0] * scale, y + p[1] * scale, scale, scale);
        }
    }
}