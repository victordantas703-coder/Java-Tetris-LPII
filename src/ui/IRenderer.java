package ui;

import java.awt.Component;
import java.util.List;

import enums.LanguageEnum;
import gameobject.Shape;
import language.ILanguage;
import world.Board;
import world.Level;
import world.Lines;
import world.NextShape;
import world.Score;

/**
 * Exibição do jogo. Cada método {@code show*} é um <b>estado de exibição</b>: recebe os objetos
 * do jogo e desenha a tela correspondente. Os demais métodos cuidam apenas do ciclo de vida da
 * janela.
 *
 * <p>O {@link game.MainGame} depende somente desta interface, então a forma de exibir o jogo
 * pode mudar sem alterar as regras.
 */
public interface IRenderer {

    /**
     * Abre a janela do jogo.
     *
     * @param frameCallback ação chamada a cada quadro (cerca de 60 vezes por segundo) na thread da
     *        interface; o {@link game.MainGame} a usa para avançar o jogo
     */
    void open(Runnable frameCallback);
    /**
     * Fecha a janela do jogo e libera seus recursos.
     */
    void close();

    /**
     * Retorna o componente que recebe os eventos de entrada, para que uma implementação de
     * {@link inputs.IInputs} se registre como ouvinte dele.
     *
     * @return componente de exibição onde as entradas acontecem
     */
    Component getEventSource();

    /**
     * Exibe o relatório dos testes com {@code assert} (só ocorre com asserts ativados).
     *
     * @param messages uma mensagem por teste executado
     */
    void showTestReport(List<String> messages);

    /**
     * Exibe a tela de seleção de idioma.
     *
     * @param selectedLanguage idioma atualmente destacado
     */
    void showLanguageSelect(LanguageEnum selectedLanguage);

    /**
     * Exibe o menu do jogo, com o título e a instrução para apertar start.
     *
     * @param language textos no idioma escolhido
     */
    void showMenu(ILanguage language);

    /**
     * Exibe o jogo: tabuleiro, peça em queda, próxima peça, pontuação, level e linhas completadas.
     * Linhas marcadas em {@link world.Board#isRowMarked(int)} são exibidas piscando.
     *
     * @param board tabuleiro com os blocos já fixados
     * @param currentShape peça em queda, ou {@code null} se não houver (por exemplo, enquanto as linhas piscam)
     * @param nextShape próxima peça
     * @param score pontuação atual
     * @param level level atual
     * @param lines quantidade de linhas completadas
     * @param language textos no idioma escolhido
     */
    void showGame(Board board, Shape currentShape, NextShape nextShape,
                  Score score, Level level, Lines lines, ILanguage language);

    /**
     * Exibe a tela de pausa.
     *
     * @param language textos no idioma escolhido
     * @param score pontuação atual
     * @param level level atual
     * @param lines quantidade de linhas completadas
     */
    void showPause(ILanguage language, Score score, Level level, Lines lines);

    /**
     * Exibe a tela de fim de jogo com a pontuação atingida.
     *
     * @param language textos no idioma escolhido
     * @param score pontuação final
     */
    void showGameOver(ILanguage language, Score score);
}

