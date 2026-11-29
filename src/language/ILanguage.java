package language;

/**
 * Todos os textos exibidos no jogo, depois que o idioma é escolhido. Cada idioma é uma
 * implementação desta interface, usada de forma polimórfica pelo renderizador
 * ({@link ui.IRenderer}); trocar de idioma não exige mudar nenhuma outra classe.
 *
 * <p>Implementações: {@link EnglishLanguage} e {@link PortugueseLanguage}. Para criá-las, use
 * {@link LanguageFactory}.
 */
public interface ILanguage {

    /**
     * Título do jogo, exibido no menu.
     *
     * @return texto do título
     */
    String getTitleText();
    /**
     * Instrução para apertar start, exibida no menu e na tela de fim de jogo.
     *
     * @return texto da instrução
     */
    String getPressStartText();
    
    /**
     * Explicação das teclas, exibida no menu, uma linha de texto por item.
     *
     * @return linhas com a descrição dos controles
     */
    String[] getControlsTexts();

    /**
     * Título da caixa da próxima peça.
     *
     * @return texto do título
     */
    String getNextText();
    /**
     * Rótulo da pontuação.
     *
     * @return texto do rótulo
     */
    String getScoreText();
    /**
     * Rótulo do level.
     *
     * @return texto do rótulo
     */
    String getLevelText();
    /**
     * Rótulo da quantidade de linhas completadas.
     *
     * @return texto do rótulo
     */
    String getLinesText();
    /**
     * Texto exibido enquanto o jogo está pausado.
     *
     * @return texto de pausa
     */
    String getPauseText();
    /**
     * Texto da tela de fim de jogo.
     *
     * @return texto de fim de jogo
     */
    String getGameOverText();
    /**
     * Rótulo da pontuação atingida, exibido na tela de fim de jogo.
     *
     * @return texto do rótulo
     */
    String getFinalScoreText();
}
