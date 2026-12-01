package ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/**
 * Fonte pixel art usada para desenhar os textos da interface do Tetris.
 *
 * <p>Cada caractere é representado por uma matriz de {@value #GLYPH_WIDTH} colunas por
 * {@value #GLYPH_HEIGHT} linhas. Os pixels ativos são desenhados com {@link Graphics2D#fillRect(int, int, int, int)};
 * o parâmetro de escala amplia cada pixel sem alterar o desenho original.
 *
 * <p>O texto é convertido para maiúsculas e normalizado em Unicode. Assim, letras acentuadas são
 * desenhadas usando a letra base e os pixels adicionais do respectivo acento. Caracteres sem um
 * desenho cadastrado utilizam o glifo de hífen como substituto.
 *
 * <p>A classe é utilitária: não possui estado por instância e oferece somente métodos estáticos.
 */
public final class PixelFont {

    /** Largura, em pixels, do desenho-base de cada caractere. */
    public static final int GLYPH_WIDTH = 5;
    /** Altura, em pixels, do desenho-base de cada caractere. */
    public static final int GLYPH_HEIGHT = 7;
    /** Avanço horizontal entre caracteres, em pixels da fonte, incluindo um espaço. */
    public static final int ADVANCE = GLYPH_WIDTH + 1; // largura da letra + 1 pixel de espaço

    /**
     * Mapa dos caracteres suportados para suas matrizes de linhas.
     * Cada linha usa {@code '#'} para um pixel preenchido e {@code '.'} para um pixel vazio.
     */
    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    /**
     * Registra no mapa o desenho de um caractere a partir de suas sete linhas separadas por vírgula.
     *
     * @param c caractere associado ao desenho
     * @param rows representação das linhas do glifo, separadas por vírgulas
     */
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

    /** Impede a instanciação desta classe utilitária. */
    private PixelFont() { }

    /**
     * Calcula a largura total que um texto ocupará na tela.
     *
     * <p>Marcas de acentuação combinantes não contam como caracteres adicionais, pois são
     * desenhadas sobre a letra base. O espaço final entre letras não é incluído no resultado.
     *
     * @param text texto cuja largura será calculada
     * @param scale tamanho, em pixels da tela, de cada pixel da fonte
     * @return largura total do texto em pixels de tela; zero para texto vazio
     */
    public static int width(String text, int scale) {
        int letters = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").length();
        return letters == 0 ? 0 : letters * ADVANCE * scale - scale;
    }

    /**
     * Desenha um texto com o canto superior esquerdo da primeira letra na posição informada.
     *
     * <p>O método define a cor recebida no contexto gráfico, converte o texto para maiúsculas e
     * separa as marcas de acentuação para posicioná-las sobre a letra base correspondente.
     * Caracteres não cadastrados são representados pelo glifo de hífen.
     *
     * @param g contexto gráfico no qual o texto será desenhado
     * @param text texto a desenhar
     * @param x coordenada horizontal, em pixels, do início do texto
     * @param y coordenada vertical, em pixels, do topo das letras
     * @param scale quantidade de pixels de tela usada para representar cada pixel da fonte
     * @param color cor aplicada aos pixels do texto
     */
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

    /**
     * Desenha um texto centralizado em torno de uma coordenada horizontal.
     *
     * <p>A posição inicial é calculada a partir de {@link #width(String, int)} e o desenho é
     * delegado a {@link #draw(Graphics2D, String, int, int, int, Color)}.
     *
     * @param g contexto gráfico no qual o texto será desenhado
     * @param text texto a desenhar
     * @param centerX coordenada horizontal do centro do texto
     * @param y coordenada vertical do topo das letras
     * @param scale quantidade de pixels de tela usada para representar cada pixel da fonte
     * @param color cor aplicada aos pixels do texto
     */
    public static void drawCentered(Graphics2D g, String text, int centerX, int y, int scale, Color color) {
        draw(g, text, centerX - width(text, scale) / 2, y, scale, color);
    }

    /**
     * Desenha a matriz de um glifo, preenchendo somente as posições marcadas com {@code '#'}.
     *
     * @param g contexto gráfico no qual o glifo será desenhado
     * @param rows linhas que representam o glifo
     * @param x coordenada horizontal do início do glifo
     * @param y coordenada vertical do topo do glifo
     * @param scale tamanho, em pixels de tela, de cada pixel da matriz
     */
    private static void drawGlyph(Graphics2D g, String[] rows, int x, int y, int scale) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fillRect(x + col * scale, y + row * scale, scale, scale);
                }
            }
        }
    }

    /**
     * Desenha os pixels adicionais de uma marca diacrítica em relação à letra base.
     *
     * <p>São tratados os acentos agudo, grave, circunflexo e til, além da cedilha. Marcas não
     * reconhecidas não acrescentam pixels ao desenho.
     *
     * @param g contexto gráfico no qual a marca será desenhada
     * @param mark caractere Unicode que representa a marca diacrítica
     * @param x coordenada horizontal da letra base associada
     * @param y coordenada vertical do topo da letra base
     * @param scale tamanho, em pixels de tela, de cada pixel da marca
     */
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