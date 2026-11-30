package game;

import java.util.List;

import javax.swing.SwingUtilities;

import enums.CommandsEnum;
import enums.GameStateEnum;
import enums.InputsEnum;
import enums.LanguageEnum;
import gameobject.Shape;
import inputs.IInputs;
import inputs.InputFactory;
import language.ILanguage;
import language.LanguageFactory;
import tests.MainGameTest;
import ui.GUIRenderer;
import ui.IRenderer;
import world.Board;
import world.Level;
import world.Lines;
import world.NextShape;
import world.Score;

/**
 * Controlador central do jogo: concentra as regras da partida e o fluxo entre as telas.
 *
 * <p>O {@code MainGame} não conhece Swing nem teclado. Depende apenas das abstrações
 * {@link ui.IRenderer} (exibição), {@link inputs.IInputs} (entrada) e {@link language.ILanguage}
 * (textos), o que mantém o acoplamento baixo. Por isso a lógica também roda sem interface gráfica,
 * com o construtor {@link #MainGame()}, como faz {@link tests.MainGameTest}.
 *
 * <p><b>Estados.</b> O jogo é uma máquina de estados ({@link enums.GameStateEnum}):
 * <ol>
 *   <li>{@code UNIT_TESTS} (só com asserts ativados), {@code LANGUAGE_SELECT}, {@code GAME_MENU} e
 *       {@code GAME_PLAYING}, nessa ordem;</li>
 *   <li>durante {@code GAME_PLAYING}, START leva a {@code GAME_PAUSED} (e de volta); completar linhas
 *       leva a {@code LINE_CLEAR}, e depois a peça seguinte é adquirida;</li>
 *   <li>se a nova peça não couber ou a pontuação chegar ao máximo, vai para {@code GAME_OVER}; START
 *       volta ao {@code GAME_MENU}.</li>
 * </ol>
 *
 * <p><b>Tempo.</b> O jogo avança em {@link #update(long)}, que lê os comandos, aplica as regras
 * (gravidade, queda rápida, repetição do movimento lateral, efeito de linhas) e pede o desenho.
 * Em execução normal, o renderizador chama esse avanço a cada quadro.
 */
public class MainGame {
    
    /**
     * Quantidade de linhas completadas necessária para subir um level.
     */
    public static final int LINES_PER_LEVEL = 10;
    /**
     * Duração, em milissegundos, do efeito das linhas completas piscando antes de serem removidas.
     */
    public static final long LINE_CLEAR_DURATION_MS = 500;
    /**
     * Duração, em milissegundos, da tela com o relatório dos testes.
     */
    public static final long TEST_REPORT_DURATION_MS = 10000;

    /**
     * Coluna do pivô de uma peça recém-adquirida.
     */
    private static final int SPAWN_COLUMN = 4;
    /**
     * Linha do pivô de uma peça recém-adquirida.
     */
    private static final int SPAWN_ROW = 1;

    /**
     * Intervalo, em milissegundos, entre descidas enquanto a queda rápida está ativa.
     */
    private static final long SOFT_DROP_DELAY_MS = 50;
    /**
     * Tempo de espera, em milissegundos, antes de começar a repetir o movimento lateral de uma tecla segurada.
     */
    private static final long AUTO_SHIFT_DELAY_MS = 267;
    /**
     * Intervalo, em milissegundos, entre as repetições do movimento lateral de uma tecla segurada.
     */
    private static final long AUTO_SHIFT_REPEAT_MS = 100;
    /**
     * Maior tempo, em milissegundos, que um quadro pode avançar no jogo. Evita saltos após travamentos.
     */
    private static final long MAX_FRAME_DELTA_MS = 100;

    /**
     * Exibição do jogo; {@code null} no modo sem interface.
     */
    private final IRenderer renderer;
    /**
     * Entrada do jogador; {@code null} no modo sem interface.
     */
    private final IInputs inputs;
    /**
     * Cria os textos do idioma escolhido.
     */
    private final LanguageFactory languageFactory = new LanguageFactory();

    /**
     * Textos no idioma escolhido; {@code null} até o jogador escolher na seleção de idioma.
     */
    private ILanguage language;
    /**
     * Idioma atualmente destacado na seleção de idioma.
     */
    private LanguageEnum selectedLanguage = LanguageEnum.from();
    /**
     * Estado atual do jogo.
     */
    private GameStateEnum state = GameStateEnum.LANGUAGE_SELECT;
    /**
     * Mensagens do relatório de testes; vazia se os asserts estiverem desativados.
     */
    private List<String> testReport = List.of();

    /**
     * Tabuleiro com os blocos já fixados.
     */
    private Board board = new Board();
    /**
     * Pontuação da partida.
     */
    private Score score = new Score();
    /**
     * Level da partida.
     */
    private Level level = new Level();
    /**
     * Quantidade de linhas completadas na partida.
     */
    private Lines lines = new Lines();
    /**
     * Próxima peça a ser adquirida.
     */
    private NextShape nextShape = new NextShape();
    /**
     * Peça em queda; {@code null} quando não há peça em jogo (por exemplo, durante {@code LINE_CLEAR} e {@code GAME_OVER}).
     */
    private Shape currentShape;

    /**
     * Tempo, em milissegundos, passado no estado atual (usado nos estados com duração fixa).
     */
    private long stateTimerMs;
    /**
     * Tempo acumulado, em milissegundos, desde a última descida da peça por gravidade.
     */
    private long fallTimerMs;
    /**
     * Comando de movimento lateral que se repete enquanto o botão estiver segurado; {@code null} se nenhum.
     */
    private CommandsEnum autoShiftCommand;
    /**
     * Tempo, em milissegundos, até a próxima repetição do movimento lateral. Começa em {@code AUTO_SHIFT_DELAY_MS}, para dar um atraso antes de repetir.
     */
    private long autoShiftTimerMs;
    /**
     * Indica que o botão de queda rápida precisa ser solto antes de valer de novo. Evita que a queda rápida da peça anterior continue na nova peça.
     */
    private boolean downRequiresRelease;
    /**
     * Instante ({@link System#nanoTime()}) do último quadro, usado para calcular quanto tempo passou entre quadros.
     */
    private long lastFrameNanos;

    /**
     * Ponto de entrada do programa: cria a janela e inicia o jogo na thread de interface do Swing.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGame(new GUIRenderer()).run());
    }

    /**
     * Cria o jogo completo, com interface. A entrada é criada por {@link inputs.InputFactory}.
     *
     * @param renderer exibição que desenha o jogo (por exemplo, {@link GUIRenderer})
     */
    public MainGame(IRenderer renderer) {
        this.renderer = renderer;
        this.inputs = new InputFactory().create(InputsEnum.from());
    }

    /**
     * Cria o jogo sem interface e sem entrada. Serve para testar as regras sem janela
     * ({@link tests.MainGameTest}); nesse modo, {@link #run()} não pode ser usado e nada é desenhado.
     */
    public MainGame() {
        this.renderer = null;
        this.inputs = null;
    }

    /**
     * Inicia o programa: executa os testes (se os asserts estiverem ativados), abre a janela, registra a
     * entrada e começa a contar o tempo. O estado inicial é o relatório de testes ou, se não houver
     * testes, a seleção de idioma.
     *
     * @throws NullPointerException se o jogo foi criado com {@link #MainGame()}, que não tem exibição nem entrada
     */
    public void run() {
        testReport = MainGameTest.runAll(); // vazia se os asserts estiverem desativados
        if(testReport.isEmpty())
            state = GameStateEnum.LANGUAGE_SELECT;
        else
            state = GameStateEnum.UNIT_TESTS;

        stateTimerMs = 0;

        renderer.open(this::onFrame);
        inputs.bindInput(renderer.getEventSource());
        lastFrameNanos = System.nanoTime();
    }

    /**
     * Chamado pelo renderizador a cada quadro: calcula o tempo desde o quadro anterior, limitado a
     * {@code MAX_FRAME_DELTA_MS}, e avança o jogo com {@link #update(long)}.
     */
    private void onFrame() {
        long now = System.nanoTime();
        long deltaMs = (now - lastFrameNanos) / 1_000_000;
        if (deltaMs > MAX_FRAME_DELTA_MS) {
            deltaMs = MAX_FRAME_DELTA_MS;
            lastFrameNanos = now;
        } else {
            lastFrameNanos += deltaMs * 1_000_000;
        }
        update(deltaMs);
    }

    /**
     * Avança o jogo: trata os comandos pendentes, atualiza o estado conforme o tempo passado e desenha
     * a tela (se houver renderizador).
     *
     * @param deltaMs tempo, em milissegundos, que passou desde a última atualização
     */
    public void update(long deltaMs) {
        if (inputs != null) {
            CommandsEnum command;
            while ((command = inputs.pollCommand()) != null) {
                handleCommand(command);
            }
        }

        switch (state) {
            case UNIT_TESTS -> {
                stateTimerMs += deltaMs;
                if (stateTimerMs >= TEST_REPORT_DURATION_MS)
                    state = GameStateEnum.LANGUAGE_SELECT;
            }
            case GAME_PLAYING -> updatePlaying(deltaMs);
            case LINE_CLEAR -> {
                stateTimerMs += deltaMs;
                if (stateTimerMs >= LINE_CLEAR_DURATION_MS)
                    finishLineClear();
            }
            default -> { }
        }

        render();
    }

    /**
     * Pede ao renderizador que desenhe a tela correspondente ao estado atual. Não faz nada no modo sem interface.
     */
    private void render() {
        if (renderer == null)
            return;

        switch (state) {
            case UNIT_TESTS -> renderer.showTestReport(testReport);
            case LANGUAGE_SELECT -> renderer.showLanguageSelect(selectedLanguage);
            case GAME_MENU -> renderer.showMenu(language);
            case GAME_PLAYING, LINE_CLEAR ->
                renderer.showGame(board, currentShape, nextShape, score, level, lines, language);
            case GAME_PAUSED -> renderer.showPause(language, score, level, lines);
            case GAME_OVER -> renderer.showGameOver(language, score);
        }
    }

    /**
     * Trata um comando conforme o estado atual do jogo. Em {@code UNIT_TESTS} e {@code LINE_CLEAR}
     * os comandos são ignorados.
     *
     * @param command comando acionado pelo jogador
     */
    public void handleCommand(CommandsEnum command) {
        switch (state) {
            case LANGUAGE_SELECT -> handleLanguageSelectCommand(command);
            case GAME_MENU -> {
                if (command == CommandsEnum.START)
                    startNewGame();
            }
            case GAME_PLAYING -> handlePlayingCommand(command);
            case GAME_PAUSED -> {
                if (command == CommandsEnum.START)
                    state = GameStateEnum.GAME_PLAYING;
            }
            case GAME_OVER -> {
                if (command == CommandsEnum.START)
                    state = GameStateEnum.GAME_MENU;
            }
            default -> { } // TESTS e LINE_CLEAR n usam comandos
        }
    }

    /**
     * Trata um comando na seleção de idioma: esquerda e direita trocam o idioma de forma circular e
     * START confirma, cria os textos e vai para o menu.
     *
     * @param command comando acionado pelo jogador
     */
    private void handleLanguageSelectCommand(CommandsEnum command) {
        LanguageEnum[] languages = LanguageEnum.values();
        int index = selectedLanguage.ordinal();

        switch (command) {
            case LEFT -> selectedLanguage = languages[Math.floorMod(index - 1, languages.length)];
            case RIGHT -> selectedLanguage = languages[Math.floorMod(index + 1, languages.length)];
            case START -> {
                language = languageFactory.create(selectedLanguage);
                state = GameStateEnum.GAME_MENU;
            }
            default -> { }
        }
    }

    /**
     * Trata um comando durante a partida: esquerda/direita movem a peça e iniciam a repetição,
     * ROTATE_CLOCKWISE/ROTATE_COUNTERCLOCKWISE giram, baixo desce uma linha com queda rápida e START pausa.
     *
     * @param command comando acionado pelo jogador
     */
    private void handlePlayingCommand(CommandsEnum command) {
        switch (command) {
            case LEFT, RIGHT -> {
                tryShift(command);
                autoShiftCommand = command;
                autoShiftTimerMs = AUTO_SHIFT_DELAY_MS;
            }
            case ROTATE_CLOCKWISE, ROTATE_COUNTERCLOCKWISE -> tryRotate(command);
            case DOWN -> {
                downRequiresRelease = false;
                fallTimerMs = 0;
                moveDown(true);
            }
            case START -> {
                autoShiftCommand = null;
                state = GameStateEnum.GAME_PAUSED;
            }
        }
    }

    /**
     * Começa uma nova partida: recria tabuleiro, pontuação, level, linhas e próxima peça, e adquire a primeira peça.
     */
    public void startNewGame() {
        board = new Board();
        score = new Score();
        level = new Level();
        lines = new Lines();
        nextShape = new NextShape();
        autoShiftCommand = null;
        state = GameStateEnum.GAME_PLAYING;
        spawnShape();
    }

    /**
     * Adquire a próxima peça e a coloca no topo do tabuleiro. Se ela não couber, o jogo termina
     * ({@code GAME_OVER}).
     */
    public void spawnShape() {
        currentShape = nextShape.take();
        currentShape.setPosition(SPAWN_COLUMN, SPAWN_ROW);
        fallTimerMs = 0;

        downRequiresRelease = inputs != null && inputs.isHeld(CommandsEnum.DOWN); // evita o soft drop usado na peça anterior da nova peça adquirida 

        if (!board.canPlace(currentShape))
            gameOver();
    }

    /**
     * Atualiza a partida pelo tempo passado: aplica a repetição do movimento lateral e a gravidade.
     * A peça desce a cada {@link world.Level#getFallDelayMs()} milissegundos, ou a cada
     * {@code SOFT_DROP_DELAY_MS} se a queda rápida estiver ativa (o que for menor). Pode descer mais de
     * uma linha se o quadro durou muito.
     *
     * @param deltaMs tempo, em milissegundos, que passou desde a última atualização
     */
    private void updatePlaying(long deltaMs) {
        boolean softDrop = isSoftDropHeld();
        applyAutoShift(deltaMs);

        long delay = level.getFallDelayMs();
        if (softDrop)
            delay = Math.min(delay, SOFT_DROP_DELAY_MS);

        fallTimerMs += deltaMs;
        while (state == GameStateEnum.GAME_PLAYING && fallTimerMs >= delay) {
            fallTimerMs -= delay;
            if (!moveDown(softDrop))
                break;
        }
    }

    /**
     * Informa se a queda rápida está ativa: o botão está segurado e não precisa mais ser solto
     * ({@code downRequiresRelease}). Libera essa exigência quando o botão é solto.
     *
     * @return {@code true} se a queda rápida deve ser aplicada; sempre {@code false} sem entrada
     */
    private boolean isSoftDropHeld() {
        if (inputs == null)
            return false;
        boolean held = inputs.isHeld(CommandsEnum.DOWN);
        if (!held)
            downRequiresRelease = false;
        return held && !downRequiresRelease;
    }

    /**
     * Repete o movimento lateral enquanto o botão estiver segurado: espera
     * {@code AUTO_SHIFT_DELAY_MS} e depois repete a cada {@code AUTO_SHIFT_REPEAT_MS}. Cancela a repetição
     * quando o botão é solto.
     *
     * @param deltaMs tempo, em milissegundos, que passou desde a última atualização
     */
    private void applyAutoShift(long deltaMs) {
        if (autoShiftCommand == null || inputs == null)
            return;
        if (!inputs.isHeld(autoShiftCommand)) {
            autoShiftCommand = null;
            return;
        }

        autoShiftTimerMs -= deltaMs; // igual a AUTO_SHIFT_DELAY_MS inicialmente
        while (autoShiftTimerMs <= 0) {
            tryShift(autoShiftCommand);
            autoShiftTimerMs += AUTO_SHIFT_REPEAT_MS;
        }
    }

    /**
     * Tenta mover a peça para o lado. Se ela não couber (parede ou blocos), o movimento é desfeito.
     *
     * @param command {@code LEFT} ou {@code RIGHT}
     */
    private void tryShift(CommandsEnum command) {
        currentShape.updateBlocksPosition(command);
        if (!board.canPlace(currentShape))
            currentShape.updateBlocksPosition(opposite(command)); // evita da peça sair da área do tabuleiro
    }

    /**
     * Tenta girar a peça. Se ela não couber, a rotação é desfeita (não há <i>wall kick</i>).
     *
     * @param command {@code ROTATE_CLOCKWISE} ou {@code ROTATE_COUNTERCLOCKWISE}
     */
    private void tryRotate(CommandsEnum command) {
        currentShape.updateBlocksPosition(command);
        if (!board.canPlace(currentShape))
            currentShape.updateBlocksPosition(opposite(command)); // evita da peça sair da área do tabuleiro
    }

    /**
     * Retorna o comando que desfaz o movimento ou a rotação informados.
     *
     * @param command {@code LEFT}, {@code RIGHT}, {@code ROTATE_CLOCKWISE} ou {@code ROTATE_COUNTERCLOCKWISE}
     * @return o comando oposto
     * @throws IllegalArgumentException se o comando não tem oposto
     */
    private static CommandsEnum opposite(CommandsEnum command) { 
        return switch (command) {
            case LEFT -> CommandsEnum.RIGHT;
            case RIGHT -> CommandsEnum.LEFT;
            case ROTATE_CLOCKWISE -> CommandsEnum.ROTATE_COUNTERCLOCKWISE;
            case ROTATE_COUNTERCLOCKWISE -> CommandsEnum.ROTATE_CLOCKWISE;
            default -> throw new IllegalArgumentException("Command has no opposite: " + command);
        };
    }

    /**
     * Desce a peça uma linha. Se não houver espaço, desfaz a descida e fixa a peça no tabuleiro.
     *
     * @param softDrop {@code true} se a descida veio da queda rápida
     * @return {@code true} se a peça desceu; {@code false} se ela foi fixada
     */
    private boolean moveDown(boolean softDrop) {
        currentShape.updateFall();
        if (board.canPlace(currentShape)) {
            if (softDrop) {
                score.increaseScoreBySoftDrop(1);
                if (score.hasReachedMax())
                    gameOver();
            }
            return true;
        }

        currentShape.move(0, -1);
        lockCurrentShape();
        return false;
    }

    /**
     * Fixa a peça atual no tabuleiro e marca as linhas completas. Se houver linhas completas, vai para
     * {@code LINE_CLEAR} (as linhas piscam antes de sumir); senão, adquire a próxima peça.
     */
    private void lockCurrentShape() {
        board.lock(currentShape);
        currentShape = null;

        if (board.markCompletedRows() > 0) {
            state = GameStateEnum.LINE_CLEAR; // completar linhas é um estado diferente, pois interrompe o fluxo normal do jogo
            stateTimerMs = 0;
        } else {
            spawnShape();
        }
    }

    /**
     * Conclui o efeito de linhas completas: remove as linhas e soma pontuação e linhas. A pontuação usa o
     * level de antes de subir de level. O level sobe uma vez a cada {@code LINES_PER_LEVEL} linhas, até
     * {@code Level.MAX_LEVEL}. Em seguida, volta a {@code GAME_PLAYING} e adquire a próxima peça, ou
     * termina o jogo se a pontuação chegou ao máximo.
     */
    private void finishLineClear() {
        int completedLines = board.removeMarkedRows();

        score.increaseScoreByLines(level, completedLines);
        lines.increaseLines(completedLines);

        int levelByLines = Math.min(Level.MAX_LEVEL, lines.getCurrentLines() / LINES_PER_LEVEL);
        while (level.getCurrentLevel() < levelByLines) {
            level.increaseLevel();
        }

        state = GameStateEnum.GAME_PLAYING;
        if (score.hasReachedMax())
            gameOver();
        else
            spawnShape();
    }

    /**
     * Termina o jogo: descarta a peça em queda e a repetição de movimento e vai para {@code GAME_OVER}.
     */
    private void gameOver() {
        currentShape = null;
        autoShiftCommand = null;
        state = GameStateEnum.GAME_OVER;
    }

    /**
     * Retorna o estado atual do jogo (usado pelos testes).
     *
     * @return estado atual
     */
    public GameStateEnum getState() { return state; }
    /**
     * Retorna o tabuleiro (usado pelos testes).
     *
     * @return tabuleiro da partida
     */
    public Board getBoard() { return board; }
    /**
     * Retorna a pontuação (usado pelos testes).
     *
     * @return pontuação da partida
     */
    public Score getScore() { return score; }
    /**
     * Retorna o level (usado pelos testes).
     *
     * @return level da partida
     */
    public Level getLevel() { return level; }
    /**
     * Retorna o contador de linhas (usado pelos testes).
     *
     * @return linhas completadas da partida
     */
    public Lines getLines() { return lines; }
    /**
     * Retorna a peça em queda (usado pelos testes).
     *
     * @return peça em queda, ou {@code null} se não houver
     */
    public Shape getCurrentShape() { return currentShape; }
    /**
     * Troca a peça em queda e zera o tempo da gravidade. Permite aos testes controlar qual peça está caindo.
     *
     * @param shape nova peça em queda
     */
    public void setCurrentShape(Shape shape) {
        this.currentShape = shape;
        this.fallTimerMs = 0;
    }

}
