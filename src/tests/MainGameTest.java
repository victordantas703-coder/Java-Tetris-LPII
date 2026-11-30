package tests;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import enums.CommandsEnum;
import enums.GameStateEnum;
import game.MainGame;
import gameobject.Block;
import gameobject.Shape;
import gameobject.Shape_Bar;
import gameobject.Shape_Square;
import gameobject.Shape_T;
import world.Board;
import world.Score;

/**
 * Testes com {@code assert} das regras do {@link game.MainGame} (execute com {@code -ea}).
 *
 * <p>Usa o jogo sem interface ({@link game.MainGame#MainGame()}) e controla o tempo com
 * {@link game.MainGame#update(long)}. O método {@link #runAll()} também executa
 * {@link LevelTest}, {@link LinesTest} e {@link ScoreTest} e devolve as mensagens exibidas na tela
 * de testes ao abrir o programa.
 */
public class MainGameTest {

    /**
     * Prefixo da mensagem de um teste que passou.
     */
    private static final String OK = "[OK] ";
    /**
     * Prefixo da mensagem de um teste que falhou.
     */
    private static final String FAILED = "[FALHOU] ";

    /**
     * Índice da última linha do tabuleiro.
     */
    private static final int LAST_ROW = Board.BOARD_HEIGHT - 1;

    /**
     * Verifica se os asserts estão ativados na execução atual. A atribuição dentro do {@code assert}
     * só é executada quando estão ativados.
     *
     * @return {@code true} se o programa foi executado com {@code -ea}
     */
    public static boolean assertsEnabled() {
        boolean enabled = false;
        assert enabled = true; 
        return enabled;
    }

    /**
     * Executa todos os testes e monta o relatório exibido na tela de testes.
     *
     * @return uma mensagem por teste, indicando se passou ou falhou; lista vazia se os asserts
     *         estiverem desativados
     */
    public static List<String> runAll() {
        List<String> report = new ArrayList<>();
        if (!assertsEnabled())
            return report;

        run(report, "LevelTest.increseLevelTest", LevelTest::increaseLevelTest);
        run(report, "LinesTest.increaseLinesTest", LinesTest::increaseLinesTest);
        run(report, "ScoreTest.increaseScoreByLinesTest", ScoreTest::increaseScoreByLinesTest);
        run(report, "ScoreTest.increaseScoreBySoftDropTest", ScoreTest::increaseScoreBySoftDropTest);
        run(report, "MainGameTest.lineDisappearsWhenCompletedTest", MainGameTest::lineDisappearsWhenCompletedTest);
        run(report, "MainGameTest.levelIncreasesAfterTenLinesTest", MainGameTest::levelIncreasesAfterTenLinesTest);
        run(report, "MainGameTest.softDropGivesOnePointTest", MainGameTest::softDropGivesOnePointTest);
        run(report, "MainGameTest.shapeStopsAtWallTest", MainGameTest::shapeStopsAtWallTest);
        run(report, "MainGameTest.rotationBothDirectionsTest", MainGameTest::rotationBothDirectionsTest);
        run(report, "MainGameTest.rotationBlockedByWallTest", MainGameTest::rotationBlockedByWallTest);
        run(report, "MainGameTest.gameOverAtMaxScoreTest", MainGameTest::gameOverAtMaxScoreTest);

        return report;
    }

    /**
     * Executa um teste e registra o resultado no relatório. Falhas de {@code assert} e exceções
     * não derrubam o programa: viram uma mensagem de falha.
     *
     * @param report relatório que recebe a mensagem
     * @param name nome do teste
     * @param test teste a executar
     */
    private static void run(List<String> report, String name, Runnable test) {
        try {
            test.run();
            report.add(OK + name);
        } catch (AssertionError error) {
            report.add(FAILED + name + ": " + error.getMessage());
        } catch (RuntimeException exception) {
            report.add(FAILED + name + ": " + exception);
        }
    }

    /**
     * Verifica que, ao completar uma linha, ela é marcada, o jogo entra em {@code LINE_CLEAR} e, depois do efeito, a linha some, a contagem de linhas sobe e uma nova peça é adquirida.
     */
    public static void lineDisappearsWhenCompletedTest() {
        MainGame game = newGame();
        prepareSingleLineClear(game);

        dropCurrentShape(game);
        assert game.getState() == GameStateEnum.LINE_CLEAR : "Ao completar a linha, o jogo deveria ir para LINE_CLEAR";
        assert game.getBoard().isRowMarked(LAST_ROW) : "A linha completa deveria estar marcada para piscar";

        finishLineClear(game);
        assert game.getState() == GameStateEnum.GAME_PLAYING : "Depois do efeito, o jogo deveria voltar para GAME_PLAYING";
        assert game.getCurrentShape() != null : "Uma nova peça deveria ser adquirida depois que a linha some";
        for (int column = 0; column < Board.BOARD_WIDTH; column++) {
            assert game.getBoard().getBlock(column, LAST_ROW) == null : "A linha completa deveria ter desaparecido";
        }
        assert game.getLines().getCurrentLines() == 1 : "Deveria ter 1 linha completada";
    }

    /**
     * Verifica que o level sobe de 0 para 1 ao completar a décima linha.
     */
    public static void levelIncreasesAfterTenLinesTest() {
        MainGame game = newGame();
        game.getLines().setCurrentLines(9);
        prepareSingleLineClear(game);

        dropCurrentShape(game);
        finishLineClear(game);

        assert game.getLines().getCurrentLines() == 10 : "Deveria ter 10 linhas completadas";
        assert game.getLevel().getCurrentLevel() == 1 : "O level deveria ser 1 ao completar 10 linhas";
    }

    /**
     * Verifica que descer com a queda rápida move a peça uma linha e vale 1 ponto.
     */
    public static void softDropGivesOnePointTest() {
        MainGame game = newGame();
        Shape shape = new Shape_T();
        shape.setPosition(4, 5);
        game.setCurrentShape(shape);

        game.handleCommand(CommandsEnum.DOWN);

        assert shape.getY() == 6 : "A peça deveria descer uma linha";
        assert game.getScore().getCurrentScore() == 1 : "Descer segurando baixo deveria valer 1 ponto";
    }

    /**
     * Verifica que a peça não atravessa as paredes esquerda e direita do tabuleiro.
     */
    public static void shapeStopsAtWallTest() {
        MainGame game = newGame();
        Shape shape = new Shape_Square();
        shape.setPosition(0, 5);
        game.setCurrentShape(shape);

        game.handleCommand(CommandsEnum.LEFT);
        assert shape.getX() == 0 : "A peça não deveria atravessar a parede esquerda";

        shape.setPosition(Board.BOARD_WIDTH - 2, 5); // ocupa as duas últimas colunas
        game.handleCommand(CommandsEnum.RIGHT);
        assert shape.getX() == Board.BOARD_WIDTH - 2 : "A peça não deveria atravessar a parede direita";
    }

    /**
     * Verifica que girar nos dois sentidos desfaz a rotação e que 4 giros horários voltam à posição original.
     */
    public static void rotationBothDirectionsTest() {
        MainGame game = newGame();
        Shape shape = new Shape_T();
        shape.setPosition(4, 5);
        game.setCurrentShape(shape);
        int[][] original = positionsOf(shape);

        game.handleCommand(CommandsEnum.ROTATE_CLOCKWISE);
        assert !java.util.Arrays.deepEquals(original, positionsOf(shape)) : "Girar deveria mudar a posição dos blocos";
        game.handleCommand(CommandsEnum.ROTATE_COUNTERCLOCKWISE);
        assert java.util.Arrays.deepEquals(original, positionsOf(shape)) : "Girar nos dois sentidos deveria voltar à posição original";

        for (int i = 0; i < 4; i++) {
            game.handleCommand(CommandsEnum.ROTATE_CLOCKWISE);
        }
        assert java.util.Arrays.deepEquals(original, positionsOf(shape)) : "4 giros horários deveriam voltar à posição original";
    }

    /**
     * Verifica que uma rotação que faria a peça sair do tabuleiro é bloqueada.
     */
    public static void rotationBlockedByWallTest() {
        MainGame game = newGame();
        Shape bar = new Shape_Bar();
        bar.updateBlocksPosition(CommandsEnum.ROTATE_CLOCKWISE); // vertical
        bar.setPosition(0, 5); // encostada na parede esquerda
        game.setCurrentShape(bar);
        int[][] before = positionsOf(bar);

        game.handleCommand(CommandsEnum.ROTATE_CLOCKWISE); // na horizontal precisaria da coluna -1
        assert java.util.Arrays.deepEquals(before, positionsOf(bar)) : "A rotação deveria ser bloqueada pela parede";
    }

    /**
     * Verifica que o jogo termina ({@code GAME_OVER}) ao chegar à pontuação máxima, que não é ultrapassada.
     */
    public static void gameOverAtMaxScoreTest() {
        MainGame game = newGame();
        game.getScore().setCurrentScore(Score.MAX_SCORE - 10);
        prepareSingleLineClear(game);

        dropCurrentShape(game);
        finishLineClear(game);

        assert game.getScore().getCurrentScore() == Score.MAX_SCORE : "O score deveria parar em " + Score.MAX_SCORE;
        assert game.getState() == GameStateEnum.GAME_OVER : "Deveria ser Game Over ao atingir " + Score.MAX_SCORE;
    }

    /**
     * Cria um jogo sem interface já com uma partida iniciada.
     *
     * @return jogo em {@code GAME_PLAYING}
     */
    private static MainGame newGame() {
        MainGame game = new MainGame();
        game.startNewGame();
        return game;
    }

    /**
     * Prepara a última linha cheia, exceto um vão de 4 colunas (3 a 6), e coloca uma barra deitada, pronta
     * para preenchê-lo e completar a linha.
     *
     * @param game jogo a preparar
     */
    private static void prepareSingleLineClear(MainGame game) {
        fillRowExcept(game.getBoard(), LAST_ROW, 3, 6);

        Shape bar = new Shape_Bar();
        bar.setPosition(4, 1);
        game.setCurrentShape(bar);
    }

    /**
     * Preenche uma linha do tabuleiro com blocos, exceto em um intervalo de colunas.
     *
     * @param board tabuleiro a preencher
     * @param row linha a preencher
     * @param gapFirstColumn primeira coluna do vão (fica vazia)
     * @param gapLastColumn última coluna do vão (fica vazia)
     */
    private static void fillRowExcept(Board board, int row, int gapFirstColumn, int gapLastColumn) {
        for (int column = 0; column < Board.BOARD_WIDTH; column++) {
            if (column < gapFirstColumn || column > gapLastColumn)
                board.setBlock(column, row, new Block(Color.GRAY));
        }
    }

    /**
     * Deixa a gravidade agir até a peça em queda ser fixada.
     *
     * @param game jogo em andamento
     */
    private static void dropCurrentShape(MainGame game) {
        Shape shape = game.getCurrentShape();
        for (int i = 0; i < 100 && game.getCurrentShape() == shape; i++) {
            game.update(game.getLevel().getFallDelayMs());
        }
        assert game.getCurrentShape() != shape : "A peça deveria ter sido fixada";
    }

    /**
     * Avança o tempo o suficiente para terminar o efeito de linhas completas.
     *
     * @param game jogo em {@code LINE_CLEAR}
     */
    private static void finishLineClear(MainGame game) {
        game.update(MainGame.LINE_CLEAR_DURATION_MS);
    }

    /**
     * Lista as posições dos blocos de uma peça, para comparar antes e depois de um movimento.
     *
     * @param shape peça a consultar
     * @return uma posição {@code {coluna, linha}} por bloco
     */
    private static int[][] positionsOf(Shape shape) {
        Block[] blocks = shape.getBlocks();
        int[][] positions = new int[blocks.length][];
        for (int i = 0; i < blocks.length; i++) {
            positions[i] = new int[] { blocks[i].getX(), blocks[i].getY() };
        }
        return positions;
    }

}
