package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Component;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import enums.LanguageEnum;
import gameobject.Block;
import gameobject.Shape;
import language.ILanguage;
import world.Board;
import world.Level;
import world.Lines;
import world.NextShape;
import world.Score;

/**
 * Implementação gráfica de {@link IRenderer} usando Swing e AWT.
 *
 * <p>Esta classe é responsável somente pela apresentação do Tetris: cria a janela, mantém o ciclo
 * de atualização da interface e desenha as telas recebidas de {@link game.MainGame}. As regras da
 * partida e o tratamento das entradas permanecem fora do renderizador.
 *
 * <p>A tela é composta por um painel de dimensões fixas, com o tabuleiro à esquerda e os dados da
 * partida à direita. As peças, os blocos e os textos em pixel art são desenhados com primitivas
 * gráficas do AWT e com a fonte definida em {@link PixelFont}. O renderizador também apresenta a
 * posição provável de queda da peça, o piscar de linhas completas e os efeitos de destaque dos
 * menus.
 *
 * <p>O método {@link #open(Runnable)} inicia um {@link Timer} que chama o callback fornecido a cada
 * aproximadamente 16 milissegundos. Cada método {@code show*} substitui a cena atual e solicita
 * que o painel seja redesenhado.
 */
public class GUIRenderer implements IRenderer {

    /** Largura fixa, em pixels, do painel principal. */
    private static final int PANEL_WIDTH = 550;
    /** Altura fixa, em pixels, do painel principal. */
    private static final int PANEL_HEIGHT = 640;
    /** Intervalo, em milissegundos, entre os callbacks do ciclo de atualização da interface. */
    private static final int FRAME_PERIOD_MS = 16;

    /** Tamanho, em pixels, de cada célula do tabuleiro na tela. */
    private static final int BLOCK_SIZE = 30;

    /** Coordenada horizontal do canto superior esquerdo do tabuleiro. */
    private static final int BOARD_X = 20;
    /** Coordenada vertical do canto superior esquerdo do tabuleiro. */
    private static final int BOARD_Y = 20;
    /** Largura, em pixels, da área do tabuleiro. */
    private static final int BOARD_WIDTH = Board.BOARD_WIDTH * BLOCK_SIZE;
    /** Altura, em pixels, da área do tabuleiro. */
    private static final int BOARD_HEIGHT = Board.BOARD_HEIGHT * BLOCK_SIZE;
    /** Espaço, em pixels, entre o limite do tabuleiro e sua moldura. */
    private static final int BORDER_GAP = 2;

    /** Coordenada horizontal inicial dos painéis laterais. */
    private static final int SIDE_X = 350;
    /** Largura, em pixels, dos painéis laterais. */
    private static final int SIDE_WIDTH = 180;
    /** Coordenada vertical inicial do painel da próxima peça. */
    private static final int NEXT_Y = 20;
    /** Altura, em pixels, do painel da próxima peça. */
    private static final int NEXT_HEIGHT = 180;
    /** Altura, em pixels, de cada painel de estatísticas. */
    private static final int STAT_HEIGHT = 90;
    /** Coordenadas verticais dos painéis de pontuação, nível e linhas, nessa ordem. */
    private static final int[] STAT_Y = { 220, 330, 440 };

    /** Período, em milissegundos, usado para alternar a aparência das linhas completas. */
    private static final int FLASH_PERIOD_MS = 100;
    /** Período, em milissegundos, usado para piscar as instruções de iniciar a partida. */
    private static final int BLINK_PERIOD_MS = 500;

    /** Cores usadas em sequência nas letras dos títulos. */
    private static final Color[] TITLE_COLORS = {
        Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.CYAN, Color.MAGENTA
    };

    /** Cor mais escura do padrão quadriculado do fundo. */
    private static final Color BG_DARK = new Color(0x0D0D1A);
    /** Cor mais clara do padrão quadriculado do fundo. */
    private static final Color BG_LIGHT = new Color(0x13132A);
    /** Tamanho, em pixels, de cada quadrado do fundo quadriculado. */
    private static final int CHECK_SIZE = 30;
    /** Cor de preenchimento dos painéis laterais. */
    private static final Color PANEL_FILL = new Color(0x0D0D1A);
    /** Cor das bordas dos painéis e dos blocos. */
    private static final Color BORDER = new Color(0xF2F2F2);
    /** Cor padrão dos textos. */
    private static final Color TEXT = Color.WHITE;
    /** Cor de destaque para opções selecionadas e valores de estatísticas. */
    private static final Color SELECTED_FILL = new Color(0xFFE066);
    /** Cor reservada para elementos visuais de alerta. */
    private static final Color DANGER = new Color(0xFF4D6D);
    /** Fonte monoespaçada usada em mensagens menores, como o relatório de testes. */
    private static final Font SMALL_FONT = new Font(Font.MONOSPACED, Font.BOLD, 14);

    /** Painel Swing responsável por receber o desenho e os eventos de entrada. */
    private final JPanel panel;
    /** Janela principal; {@code null} antes de {@link #open(Runnable)}. */
    private JFrame frame;
    /** Temporizador que aciona o callback de atualização; {@code null} antes da abertura. */
    private Timer frameTimer;
    /** Função que desenha a cena atualmente selecionada no painel. */
    private Consumer<Graphics2D> scene = g -> { };
    /** Valor de transparência do preenchimento da peça fantasma, entre 0 e 255. */
    private static final int GHOST_ALPHA = 70;

    /**
     * Cria o painel da interface e configura suas dimensões e propriedades iniciais.
     *
     * <p>A janela propriamente dita é criada posteriormente por {@link #open(Runnable)}. O painel
     * começa com uma cena vazia e desenha o fundo quadriculado antes de executar a cena atual.
     */
    public GUIRenderer() {
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                drawBackground(g2);
                scene.accept(g2);
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        panel.setBackground(BG_DARK);
        panel.setFocusable(true);
    }

    // ---------------------------------------------------------------- ciclo de vida

    /**
     * Cria e exibe a janela do Tetris e inicia o ciclo periódico de atualização.
     *
     * <p>O callback é executado pelo temporizador Swing, na thread de despacho de eventos, a cada
     * {@value #FRAME_PERIOD_MS} milissegundos aproximadamente. A janela é posicionada no centro da
     * tela e não pode ser redimensionada.
     *
     * @param frameCallback ação chamada a cada ciclo para atualizar a lógica do jogo
     */
    @Override
    public void open(Runnable frameCallback) {
        frame = new JFrame("Tetris");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        SwingUtilities.invokeLater(panel::requestFocusInWindow);

        frameTimer = new Timer(FRAME_PERIOD_MS, event -> frameCallback.run());
        frameTimer.start();
    }

    /**
     * Interrompe o temporizador e fecha a janela, liberando os recursos gráficos associados.
     *
     * <p>Verifica se a janela e o temporizador já foram criados antes de encerrá-los.
     */
    @Override
    public void close() {
        if (frameTimer != null) {
            frameTimer.stop();
        }
        if (frame != null) {
            frame.dispose();
        }
    }

    /**
     * Retorna o painel que recebe os eventos de teclado e outros eventos de interface.
     *
     * @return painel Swing usado como origem dos eventos de entrada
     */
    @Override
    public Component getEventSource() {
        return panel;
    }

    // ---------------------------------------------------------------- estados de exibição

    /**
     * Exibe o relatório dos testes executados com {@code assert}.
     *
     * <p>As mensagens são copiadas para evitar que alterações posteriores na lista recebida
     * modifiquem o conteúdo da cena já configurada. Mensagens maiores que a área disponível são
     * encurtadas com reticências.
     *
     * @param messages mensagens que descrevem os testes executados, uma por linha
     */
    @Override
    public void showTestReport(List<String> messages) {
        List<String> lines = List.copyOf(messages);
        setScene(g -> {
            pixelCentered(g, "ASSERT TESTS", PANEL_WIDTH / 2, 40, 5, TEXT);
            g.setColor(TEXT);

            g.setFont(SMALL_FONT);
            FontMetrics metrics = g.getFontMetrics();
            int y = 120;
            for (String message : lines) {
                g.drawString(fit(message, metrics, PANEL_WIDTH - 40), 20, y);
                y += 22;
            }
        });
    }

    /**
     * Exibe as opções de idioma disponíveis e destaca a opção atualmente selecionada.
     *
     * @param selectedLanguage idioma que deve aparecer visualmente selecionado
     */
    @Override
    public void showLanguageSelect(LanguageEnum selectedLanguage) {
        setScene(g -> {
            pixelCentered(g, "LANGUAGE / IDIOMA", PANEL_WIDTH / 2, 200, 4, TEXT);
            LanguageEnum[] languages = LanguageEnum.values();
            int optionWidth = 220, optionHeight = 64, gap = 30;
            int x = (PANEL_WIDTH - (languages.length * optionWidth + (languages.length - 1) * gap)) / 2;
            for (LanguageEnum language : languages) {
                drawButton(g, x, 300, optionWidth, optionHeight, language.getDisplayName(), language == selectedLanguage);
                x += optionWidth + gap;
            }
            pixelCentered(g, "<  >    ENTER", PANEL_WIDTH / 2, 420, 2, TEXT);
        });
    }

    /**
     * Exibe o menu inicial, com o título, a instrução intermitente para iniciar e os controles.
     *
     * @param language provedor dos textos que devem aparecer no idioma escolhido
     */
    @Override
    public void showMenu(ILanguage language) {
        setScene(g -> {
            drawColorfulTitle(g, language.getTitleText(), PANEL_WIDTH / 2, 140, 10);
            if (isBlinkOn()) {
                drawButton(g, 100, 300, 350, 70, language.getPressStartText(), true);
            }
            int y = 440;
            for (String text : language.getControlsTexts()) {
                pixelCentered(g, text, PANEL_WIDTH / 2, y, 2, TEXT);
                y += 28;
            }
        });
    }

    /**
     * Exibe a tela principal da partida.
     *
     * <p>Desenha a moldura e os blocos fixados no tabuleiro, a peça atual, sua posição fantasma,
     * a próxima peça e as estatísticas. Linhas marcadas no {@link Board} alternam entre a cor
     * original dos blocos e branco para produzir o efeito de piscar.
     *
     * @param board tabuleiro com os blocos já fixados
     * @param currentShape peça em queda; pode ser {@code null} durante a animação de remoção de linhas
     * @param nextShape objeto que fornece a próxima peça a ser exibida
     * @param score pontuação atual da partida
     * @param level nível atual da partida
     * @param lines quantidade de linhas completadas
     * @param language provedor dos rótulos e textos no idioma escolhido
     */
    @Override
    public void showGame(Board board, Shape currentShape, NextShape nextShape,
                         Score score, Level level, Lines lines, ILanguage language) {
        setScene(g -> {
            drawBoardFrame(g);
            drawBoard(g, board);
            if (currentShape != null) {
                drawGhost(g, board, currentShape);   // novo
                drawShape(g, currentShape);
            }
            if (currentShape != null) {
                drawShape(g, currentShape);
            }
            drawNextBox(g, language, nextShape.getShape());
            drawStats(g, language, score, level, lines);
        });
    }

    /**
     * Exibe a tela de pausa, mantendo as estatísticas visíveis e desenhando o símbolo de pausa.
     *
     * @param language provedor dos rótulos no idioma escolhido
     * @param score pontuação atual da partida
     * @param level nível atual da partida
     * @param lines quantidade de linhas completadas
     */
    @Override
    public void showPause(ILanguage language, Score score, Level level, Lines lines) {
        setScene(g -> {
            drawBoardFrame(g);
            drawNextBox(g, language, null);
            drawStats(g, language, score, level, lines);
            drawPauseIcon(g, BOARD_X + BOARD_WIDTH / 2, BOARD_Y + BOARD_HEIGHT / 2);

        });
    }

    /**
     * Exibe a tela de fim de jogo com a mensagem correspondente e a pontuação final formatada.
     *
     * @param language provedor dos textos no idioma escolhido
     * @param score pontuação final da partida
     */
    @Override
    public void showGameOver(ILanguage language, Score score) {
        setScene(g -> {
            drawColorfulTitle(g, language.getGameOverText(), PANEL_WIDTH / 2, 110, 8);
            pixelCentered(g, language.getFinalScoreText(), PANEL_WIDTH / 2, 260, 3, TEXT);
            pixelCentered(g, formatScore(score), PANEL_WIDTH / 2, 310, 6, SELECTED_FILL);
            if (isBlinkOn()) {
                drawButton(g, 100, 430, 350, 70, language.getPressStartText(), true);
            }
        });
    }

    // ---------------------------------------------------------------- desenho

    /**
     * Substitui a cena atual e solicita que o Swing redesenhe o painel.
     *
     * @param newScene função que desenha a próxima cena quando o painel for repintado
     */
    private void setScene(Consumer<Graphics2D> newScene) {
        this.scene = newScene;
        panel.repaint();
    }

    /**
     * Desenha o fundo quadriculado que aparece atrás de todas as telas.
     *
     * @param g contexto gráfico usado no desenho
     */
    private void drawBackground(Graphics2D g) {
        for (int row = 0; row * CHECK_SIZE < PANEL_HEIGHT; row++) {
            for (int column = 0; column * CHECK_SIZE < PANEL_WIDTH; column++) {
                g.setColor((row + column) % 2 == 0 ? BG_DARK : BG_LIGHT);
                g.fillRect(column * CHECK_SIZE, row * CHECK_SIZE, CHECK_SIZE, CHECK_SIZE);
            }
        }
    }

    /**
     * Desenha a moldura externa da área ocupada pelo tabuleiro.
     *
     * @param g contexto gráfico usado no desenho
     */
    private void drawBoardFrame(Graphics2D g) {
        // O contorno fica por fora da área onde as peças são desenhadas
        g.setColor(BORDER);
        drawBox(g, BOARD_X - BORDER_GAP, BOARD_Y - BORDER_GAP,
                BOARD_WIDTH + 2 * BORDER_GAP, BOARD_HEIGHT + 2 * BORDER_GAP);
    }

    /**
     * Desenha os blocos fixados no tabuleiro, fazendo as linhas marcadas piscarem.
     *
     * @param g contexto gráfico usado no desenho
     * @param board tabuleiro cujas células serão percorridas
     */
    private void drawBoard(Graphics2D g, Board board) {
        boolean flashOn = (System.currentTimeMillis() / FLASH_PERIOD_MS) % 2 == 0;

        for (int row = 0; row < Board.BOARD_HEIGHT; row++) {
            boolean flashing = board.isRowMarked(row) && flashOn;
            for (int column = 0; column < Board.BOARD_WIDTH; column++) {
                Block block = board.getBlock(column, row);
                if (block != null) {
                    drawBlock(g, column, row, flashing ? Color.WHITE : block.getBlockColor());
                }
            }
        }
    }

    /**
     * Desenha todos os blocos de uma peça nas posições e cores atuais.
     *
     * @param g contexto gráfico usado no desenho
     * @param shape peça que será desenhada
     */
    private void drawShape(Graphics2D g, Shape shape) {
        for (Block block : shape.getBlocks()) {
            drawBlock(g, block.getX(), block.getY(), block.getBlockColor());
        }
    }

    /**
     * Calcula quantas linhas a peça pode descer antes de encontrar um obstáculo.
     *
     * @param board tabuleiro usado para verificar as células livres
     * @param shape peça cuja posição de queda será calculada
     * @return quantidade máxima de linhas que a peça pode descer
     */
    private int dropDistance(Board board, Shape shape) {
        int distance = 0;
        while (canMoveDown(board, shape, distance + 1)) {
            distance++;
        }
        return distance;
    }

    /**
     * Verifica se todos os blocos da peça permanecem em células livres após um deslocamento vertical.
     *
     * @param board tabuleiro usado na validação
     * @param shape peça a verificar
     * @param distance deslocamento vertical, em linhas, para baixo
     * @return {@code true} se todos os blocos podem ocupar as posições deslocadas
     */
    private boolean canMoveDown(Board board, Shape shape, int distance) {
        for (Block block : shape.getBlocks()) {
            if (!board.isFree(block.getX(), block.getY() + distance)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Desenha um bloco na célula indicada, convertendo suas coordenadas em pixels.
     *
     * @param g contexto gráfico usado no desenho
     * @param column coluna da célula do tabuleiro
     * @param row linha da célula do tabuleiro
     * @param color cor de preenchimento do bloco
     */
    private void drawBlock(Graphics2D g, int column, int row, Color color) {
        drawBlockAtPixel(g, BOARD_X + column * BLOCK_SIZE, BOARD_Y + row * BLOCK_SIZE, color);
    }

    /**
     * Desenha um bloco em coordenadas de pixel, incluindo o contorno escuro.
     *
     * @param g contexto gráfico usado no desenho
     * @param x coordenada horizontal do canto superior esquerdo do bloco
     * @param y coordenada vertical do canto superior esquerdo do bloco
     * @param color cor de preenchimento do bloco
     */
    private void drawBlockAtPixel(Graphics2D g, int x, int y, Color color) {
        g.setColor(color);
        g.fillRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
        g.setColor(BG_DARK);
        g.setStroke(new BasicStroke(1));
        g.drawRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
    }

    /**
     * Desenha o painel da próxima peça e centraliza a forma dentro da área reservada.
     *
     * @param g contexto gráfico usado no desenho
     * @param language provedor do texto que identifica o painel
     * @param nextShape próxima peça; quando {@code null}, somente o painel e seu título são exibidos
     */
    private void drawNextBox(Graphics2D g, ILanguage language, Shape nextShape) {
        g.setColor(Color.WHITE);
        g.setColor(PANEL_FILL); 
        
        g.fillRect(SIDE_X, NEXT_Y, SIDE_WIDTH, NEXT_HEIGHT); g.setColor(BORDER);
        drawBox(g, SIDE_X, NEXT_Y, SIDE_WIDTH, NEXT_HEIGHT);
        pixelText(g, language.getNextText(), SIDE_X + 15, NEXT_Y + 18, 2, TEXT);

        if (nextShape == null)
            return;

        // Centraliza a peça na área abaixo do título
        int minColumn = Integer.MAX_VALUE, maxColumn = Integer.MIN_VALUE;
        int minRow = Integer.MAX_VALUE, maxRow = Integer.MIN_VALUE;
        for (Block block : nextShape.getBlocks()) {
            minColumn = Math.min(minColumn, block.getX());
            maxColumn = Math.max(maxColumn, block.getX());
            minRow = Math.min(minRow, block.getY());
            maxRow = Math.max(maxRow, block.getY());
        }

        int areaTop = NEXT_Y + 45;
        int areaHeight = NEXT_HEIGHT - 55;
        int originX = SIDE_X + (SIDE_WIDTH - (maxColumn - minColumn + 1) * BLOCK_SIZE) / 2;
        int originY = areaTop + (areaHeight - (maxRow - minRow + 1) * BLOCK_SIZE) / 2;

        for (Block block : nextShape.getBlocks()) {
            drawBlockAtPixel(g,
                originX + (block.getX() - minColumn) * BLOCK_SIZE,
                originY + (block.getY() - minRow) * BLOCK_SIZE,
                block.getBlockColor());
        }
    }

    /**
     * Desenha os três painéis de estatísticas: pontuação, nível e linhas completadas.
     *
     * @param g contexto gráfico usado no desenho
     * @param language provedor dos rótulos no idioma escolhido
     * @param score pontuação atual
     * @param level nível atual
     * @param lines quantidade de linhas completadas
     */
    private void drawStats(Graphics2D g, ILanguage language, Score score, Level level, Lines lines) {
        drawStat(g, STAT_Y[0], language.getScoreText(), formatScore(score));
        drawStat(g, STAT_Y[1], language.getLevelText(), String.valueOf(level.getCurrentLevel()));
        drawStat(g, STAT_Y[2], language.getLinesText(), String.valueOf(lines.getCurrentLines()));
    }

    /**
     * Desenha um painel individual de estatística, com rótulo e valor alinhado à direita.
     *
     * @param g contexto gráfico usado no desenho
     * @param y coordenada vertical do início do painel
     * @param label rótulo da estatística
     * @param value valor da estatística
     */
    private void drawStat(Graphics2D g, int y, String label, String value) {
        g.setColor(PANEL_FILL);
        g.fillRect(SIDE_X, y, SIDE_WIDTH, STAT_HEIGHT);
        g.setColor(BORDER);
        drawBox(g, SIDE_X, y, SIDE_WIDTH, STAT_HEIGHT);
        pixelText(g, label, SIDE_X + 15, y + 18, 2, TEXT);
        int scale = 3;
        pixelText(g, value, SIDE_X + SIDE_WIDTH - 15 - PixelFont.width(value, scale), y + 50, scale, SELECTED_FILL);
    }

    /**
     * Encaminha o desenho de um texto para a fonte pixel art do projeto.
     *
     * @param g contexto gráfico usado no desenho
     * @param text texto a desenhar
     * @param x coordenada horizontal inicial
     * @param y coordenada vertical inicial
     * @param scale escala aplicada aos pixels da fonte
     * @param color cor do texto
     */
    private void pixelText(Graphics2D g, String text, int x, int y, int scale, Color color) {
        PixelFont.draw(g, text, x, y, scale, color);
    }

    /**
     * Desenha um texto pixel art centralizado em torno da coordenada horizontal informada.
     *
     * @param g contexto gráfico usado no desenho
     * @param text texto a desenhar
     * @param centerX coordenada horizontal do centro do texto
     * @param y coordenada vertical inicial
     * @param scale escala aplicada aos pixels da fonte
     * @param color cor do texto
     */
    private void pixelCentered(Graphics2D g, String text, int centerX, int y, int scale, Color color) {
        PixelFont.drawCentered(g, text, centerX, y, scale, color);
    }

    /**
     * Desenha um texto pixel art com sombra deslocada para criar uma aparência tridimensional.
     *
     * @param g contexto gráfico usado no desenho
     * @param text texto a desenhar
     * @param x coordenada horizontal inicial
     * @param y coordenada vertical inicial
     * @param scale escala aplicada aos pixels da fonte
     * @param color cor principal do texto
     * @param depth deslocamento máximo da sombra, em pixels de tela
     */
    private void pixelText3D(Graphics2D g, String text, int x, int y, int scale, Color color, int depth) {
        Color shadow = color.darker().darker();
        for (int d = depth; d >= 1; d--) {
            PixelFont.draw(g, text, x + d, y + d, scale, shadow);
        }
        PixelFont.draw(g, text, x, y, scale, color);
    }

    /**
     * Desenha a peça fantasma na posição mais baixa que ela alcançaria sem colisão.
     *
     * <p>A forma é representada com preenchimento translúcido, sem alterar a posição da peça real
     * nem modificar o tabuleiro. Se a peça já estiver apoiada, o desenho é omitido.
     *
     * @param g contexto gráfico usado no desenho
     * @param board tabuleiro usado para calcular a distância de queda
     * @param shape peça atual
     */
    private void drawGhost(Graphics2D g, Board board, Shape shape) {
        int distance = dropDistance(board, shape);
        if (distance == 0) {
            return;   // já está apoiada: o fantasma ficaria escondido atrás da peça
        }
        for (Block block : shape.getBlocks()) {
            Color base = block.getBlockColor();
            int x = BOARD_X + block.getX() * BLOCK_SIZE;
            int y = BOARD_Y + (block.getY() + distance) * BLOCK_SIZE;
            g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), GHOST_ALPHA));
            g.fillRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
            g.setColor(base);
            g.setStroke(new BasicStroke(1));
            g.drawRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
        }
    }


    /**
     * Desenha um botão com borda; o botão selecionado recebe preenchimento destacado.
     *
     * @param g contexto gráfico usado no desenho
     * @param x coordenada horizontal do canto superior esquerdo
     * @param y coordenada vertical do canto superior esquerdo
     * @param width largura do botão em pixels
     * @param height altura do botão em pixels
     * @param text texto exibido no botão
     * @param selected indica se o botão deve aparecer selecionado
     */
    private void drawButton(Graphics2D g, int x, int y, int width, int height, String text, boolean selected) {
        g.setColor(selected ? SELECTED_FILL : PANEL_FILL);
        g.fillRect(x, y, width, height);
        g.setColor(BORDER);
        drawBox(g, x, y, width, height);
        int scale = 3;
        int textY = y + (height - PixelFont.GLYPH_HEIGHT * scale) / 2;
        pixelCentered(g, text, x + width / 2, textY, scale, selected ? BG_DARK : TEXT);
    }

    /**
     * Desenha o símbolo de pausa formado por duas barras verticais com sombra.
     *
     * @param g contexto gráfico usado no desenho
     * @param centerX coordenada horizontal do centro do símbolo
     * @param centerY coordenada vertical do centro do símbolo
     */
    private void drawPauseIcon(Graphics2D g, int centerX, int centerY) {
        int barWidth = 18, barHeight = 70, gap = 20;
        int leftX = centerX - gap / 2 - barWidth;
        int rightX = centerX + gap / 2;
        int top = centerY - barHeight / 2;
        for (int depth = 5; depth >= 1; depth--) {          // sombra para o efeito 3D
            g.setColor(Color.GRAY.darker());
            g.fillRect(leftX + depth, top + depth, barWidth, barHeight);
            g.fillRect(rightX + depth, top + depth, barWidth, barHeight);
        }
        g.setColor(TEXT);
        g.fillRect(leftX, top, barWidth, barHeight);
        g.fillRect(rightX, top, barWidth, barHeight);
    }

    /**
     * Desenha um título centralizado, alternando as cores das letras não vazias.
     *
     * @param g contexto gráfico usado no desenho
     * @param title texto do título
     * @param centerX coordenada horizontal do centro do título
     * @param y coordenada vertical inicial
     * @param scale escala aplicada aos pixels da fonte
     */
    private void drawColorfulTitle(Graphics2D g, String title, int centerX, int y, int scale) {
        int x = centerX - PixelFont.width(title, scale) / 2;
        int colorIndex = 0;
        for (int i = 0; i < title.length(); i++) {
            String letter = title.substring(i, i + 1);
            if (!letter.equals(" ")) {
                pixelText3D(g, letter, x, y, scale, TITLE_COLORS[colorIndex % TITLE_COLORS.length], scale / 2);
            colorIndex++;
            }
            x += PixelFont.ADVANCE * scale;
        }
    }

    /**
     * Desenha o contorno retangular usado em painéis e botões.
     *
     * @param g contexto gráfico usado no desenho
     * @param x coordenada horizontal do canto superior esquerdo
     * @param y coordenada vertical do canto superior esquerdo
     * @param width largura do retângulo em pixels
     * @param height altura do retângulo em pixels
     */
    private void drawBox(Graphics2D g, int x, int y, int width, int height) {
        g.setStroke(new BasicStroke(3));
        g.drawRect(x, y, width, height);
    }

    /**
     * Ajusta uma mensagem à largura disponível, acrescentando reticências quando necessário.
     *
     * @param text texto original
     * @param metrics métricas da fonte usada para medir o texto
     * @param maxWidth largura máxima disponível, em pixels
     * @return texto original ou versão encurtada com reticências
     */
    private String fit(String text, FontMetrics metrics, int maxWidth) {
        if (metrics.stringWidth(text) <= maxWidth)
            return text;
        String ellipsis = "...";
        int end = text.length();
        while (end > 0 && metrics.stringWidth(text.substring(0, end) + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }

    /**
     * Formata a pontuação com seis dígitos, completando com zeros à esquerda.
     *
     * @param score pontuação a formatar
     * @return representação da pontuação com seis dígitos
     */
    private String formatScore(Score score) {
        return String.format("%06d", score.getCurrentScore());
    }

    /**
     * Informa se a fase atual do ciclo de piscar está visível.
     *
     * @return {@code true} durante a metade visível do período de piscar
     */
    private boolean isBlinkOn() {
        return (System.currentTimeMillis() / BLINK_PERIOD_MS) % 2 == 0;
    }

}
