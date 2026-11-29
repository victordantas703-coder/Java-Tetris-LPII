package enums;

/**
 * Estados em que o {@link game.MainGame} pode estar. Cada estado corresponde a uma tela exibida
 * por {@link ui.IRenderer}, exceto {@link #LINE_CLEAR}, que usa a tela do jogo.
 *
 * <p>Fluxo normal: {@link #UNIT_TESTS} (somente com asserts ativados) → {@link #LANGUAGE_SELECT}
 * → {@link #GAME_MENU} → {@link #GAME_PLAYING}. Durante a partida, o jogo pode ir para
 * {@link #GAME_PAUSED} ou {@link #LINE_CLEAR} e voltar a {@link #GAME_PLAYING}. Ao terminar,
 * vai para {@link #GAME_OVER} e, com START, volta a {@link #GAME_MENU}.
 */
public enum GameStateEnum {
    /**
     * Relatório dos testes com {@code assert}; só ocorre quando o programa é executado com {@code -ea}.
     */
    UNIT_TESTS,
    /**
     * Tela de seleção de idioma.
     */
    LANGUAGE_SELECT,
    /**
     * Menu do jogo.
     */
    GAME_MENU,
    /**
     * Partida em andamento.
     */
    GAME_PLAYING,
    /**
     * Linhas completas piscando antes de serem removidas. Não há peça em queda e os comandos são ignorados.
     */
    LINE_CLEAR,
    /**
     * Partida pausada.
     */
    GAME_PAUSED,
    /**
     * Fim de jogo: exibe a pontuação final.
     */
    GAME_OVER
}
