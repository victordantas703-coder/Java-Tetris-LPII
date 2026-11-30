package enums;

/**
 * Comandos do jogo, independentes do dispositivo de entrada.
 *
 * <p>Uma implementação de {@link inputs.IInputs},
 * traduz a entrada física para um destes comandos, e o
 * {@link game.MainGame} reage a eles sem saber de onde vieram.
 */
public enum CommandsEnum {
    /**
     * Mover a peça uma coluna para a esquerda. Também move o cursor na seleção de idioma.
     */
    LEFT,
    /**
     * Mover a peça uma coluna para a direita. Também move o cursor na seleção de idioma.
     */
    RIGHT,
    /**
     * Fazer a peça descer mais rápido.
     */
    DOWN,
    /**
     * Confirmar uma seleção, iniciar o jogo ou pausar/retomar a partida.
     */
    START,
    /**
     * Girar a peça 90° no sentido horário.
     */
    ROTATE_CLOCKWISE,
    /**
     * Girar a peça 90° no sentido anti-horário.
     */
    ROTATE_COUNTERCLOCKWISE;

}
