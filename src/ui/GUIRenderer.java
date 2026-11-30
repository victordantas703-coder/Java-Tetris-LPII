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

/** Exibição em Swing: fundo quadriculado, painéis escuros e texto em pixel art. */
public class GUIRenderer implements IRenderer {

    private static final int PANEL_WIDTH = 550;
    private static final int PANEL_HEIGHT = 640;
    private static final int FRAME_PERIOD_MS = 16;

    // Tamanho de um bloco na tela (a lógica do jogo trabalha em células, não em pixels)
    private static final int BLOCK_SIZE = 30;

    // Canto superior esquerdo e tamanho da área principal do jogo
    private static final int BOARD_X = 20;
    private static final int BOARD_Y = 20;
    private static final int BOARD_WIDTH = Board.BOARD_WIDTH * BLOCK_SIZE;
    private static final int BOARD_HEIGHT = Board.BOARD_HEIGHT * BLOCK_SIZE;
    private static final int BORDER_GAP = 2;

    // Painéis da direita
    private static final int SIDE_X = 350;
    private static final int SIDE_WIDTH = 180;
    private static final int NEXT_Y = 20;
    private static final int NEXT_HEIGHT = 180;
    private static final int STAT_HEIGHT = 90;
    private static final int[] STAT_Y = { 220, 330, 440 };

    private static final int FLASH_PERIOD_MS = 100;  // piscar das linhas completas
    private static final int BLINK_PERIOD_MS = 500;  // piscar do "press start"

    private static final Color[] TITLE_COLORS = {
        Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.CYAN, Color.MAGENTA
    };

    private static final Color BG_DARK = new Color(0x0D0D1A);
    private static final Color BG_LIGHT = new Color(0x13132A);
    private static final int CHECK_SIZE = 30;
    private static final Color PANEL_FILL = new Color(0x0D0D1A);
    private static final Color BORDER = new Color(0xF2F2F2);
    private static final Color TEXT = Color.WHITE;
    private static final Color SELECTED_FILL = new Color(0xFFE066);
    private static final Color DANGER = new Color(0xFF4D6D);
    private static final Font SMALL_FONT = new Font(Font.MONOSPACED, Font.BOLD, 14);

    private final JPanel panel;
    private JFrame frame;
    private Timer frameTimer;
    private Consumer<Graphics2D> scene = g -> { };
    private static final int GHOST_ALPHA = 70;   // 0 = invisível, 255 = opaco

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

    @Override
    public void close() {
        if (frameTimer != null) {
            frameTimer.stop();
        }
        if (frame != null) {
            frame.dispose();
        }
    }

    @Override
    public Component getEventSource() {
        return panel;
    }

    // ---------------------------------------------------------------- estados de exibição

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

    @Override
    public void showPause(ILanguage language, Score score, Level level, Lines lines) {
        setScene(g -> {
            drawBoardFrame(g);
            drawNextBox(g, language, null);
            drawStats(g, language, score, level, lines);
            drawPauseIcon(g, BOARD_X + BOARD_WIDTH / 2, BOARD_Y + BOARD_HEIGHT / 2);

        });
    }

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

    private void setScene(Consumer<Graphics2D> newScene) {
        this.scene = newScene;
        panel.repaint();
    }

    private void drawBackground(Graphics2D g) {
        for (int row = 0; row * CHECK_SIZE < PANEL_HEIGHT; row++) {
            for (int column = 0; column * CHECK_SIZE < PANEL_WIDTH; column++) {
                g.setColor((row + column) % 2 == 0 ? BG_DARK : BG_LIGHT);
                g.fillRect(column * CHECK_SIZE, row * CHECK_SIZE, CHECK_SIZE, CHECK_SIZE);
            }
        }
    }

    private void drawBoardFrame(Graphics2D g) {
        // O contorno fica por fora da área onde as peças são desenhadas
        g.setColor(BORDER);
        drawBox(g, BOARD_X - BORDER_GAP, BOARD_Y - BORDER_GAP,
                BOARD_WIDTH + 2 * BORDER_GAP, BOARD_HEIGHT + 2 * BORDER_GAP);
    }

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

    private void drawShape(Graphics2D g, Shape shape) {
        for (Block block : shape.getBlocks()) {
            drawBlock(g, block.getX(), block.getY(), block.getBlockColor());
        }
    }

    // Quantas linhas a peça ainda pode descer até encostar no fundo ou em outro bloco
    private int dropDistance(Board board, Shape shape) {
        int distance = 0;
        while (canMoveDown(board, shape, distance + 1)) {
            distance++;
        }
        return distance;
    }

// A peça cabe se todos os blocos, deslocados 'distance' linhas, estão em células livres
    private boolean canMoveDown(Board board, Shape shape, int distance) {
        for (Block block : shape.getBlocks()) {
            if (!board.isFree(block.getX(), block.getY() + distance)) {
                return false;
            }
        }
        return true;
    }

    // Desenha um bloco na célula (coluna, linha) do tabuleiro
    private void drawBlock(Graphics2D g, int column, int row, Color color) {
        drawBlockAtPixel(g, BOARD_X + column * BLOCK_SIZE, BOARD_Y + row * BLOCK_SIZE, color);
    }

    private void drawBlockAtPixel(Graphics2D g, int x, int y, Color color) {
        g.setColor(color);
        g.fillRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
        g.setColor(BG_DARK);
        g.setStroke(new BasicStroke(1));
        g.drawRect(x, y, BLOCK_SIZE, BLOCK_SIZE);
    }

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

    private void drawStats(Graphics2D g, ILanguage language, Score score, Level level, Lines lines) {
        drawStat(g, STAT_Y[0], language.getScoreText(), formatScore(score));
        drawStat(g, STAT_Y[1], language.getLevelText(), String.valueOf(level.getCurrentLevel()));
        drawStat(g, STAT_Y[2], language.getLinesText(), String.valueOf(lines.getCurrentLines()));
    }

    private void drawStat(Graphics2D g, int y, String label, String value) {
        g.setColor(PANEL_FILL);
        g.fillRect(SIDE_X, y, SIDE_WIDTH, STAT_HEIGHT);
        g.setColor(BORDER);
        drawBox(g, SIDE_X, y, SIDE_WIDTH, STAT_HEIGHT);
        pixelText(g, label, SIDE_X + 15, y + 18, 2, TEXT);
        int scale = 3;
        pixelText(g, value, SIDE_X + SIDE_WIDTH - 15 - PixelFont.width(value, scale), y + 50, scale, SELECTED_FILL);
    }

    private void pixelText(Graphics2D g, String text, int x, int y, int scale, Color color) {
        PixelFont.draw(g, text, x, y, scale, color);
    }
    private void pixelCentered(Graphics2D g, String text, int centerX, int y, int scale, Color color) {
        PixelFont.drawCentered(g, text, centerX, y, scale, color);
    }

    private void pixelText3D(Graphics2D g, String text, int x, int y, int scale, Color color, int depth) {
        Color shadow = color.darker().darker();
        for (int d = depth; d >= 1; d--) {
            PixelFont.draw(g, text, x + d, y + d, scale, shadow);
        }
        PixelFont.draw(g, text, x, y, scale, color);
    }

    // Contorno translúcido no lugar onde a peça vai parar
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


// Botão visual: o selecionado fica preenchido
    private void drawButton(Graphics2D g, int x, int y, int width, int height, String text, boolean selected) {
        g.setColor(selected ? SELECTED_FILL : PANEL_FILL);
        g.fillRect(x, y, width, height);
        g.setColor(BORDER);
        drawBox(g, x, y, width, height);
        int scale = 3;
        int textY = y + (height - PixelFont.GLYPH_HEIGHT * scale) / 2;
        pixelCentered(g, text, x + width / 2, textY, scale, selected ? BG_DARK : TEXT);
    }

    // Símbolo de pausa: duas barras verticais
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

    private void drawBox(Graphics2D g, int x, int y, int width, int height) {
        g.setStroke(new BasicStroke(3));
        g.drawRect(x, y, width, height);
    }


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

    private String formatScore(Score score) {
        return String.format("%06d", score.getCurrentScore());
    }

    private boolean isBlinkOn() {
        return (System.currentTimeMillis() / BLINK_PERIOD_MS) % 2 == 0;
    }

}
