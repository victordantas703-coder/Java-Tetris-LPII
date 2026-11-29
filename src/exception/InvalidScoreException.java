package exception;

/**
 * Indica a pontuação inválido(a).
 *
 * <p>É uma exceção não verificada ({@link RuntimeException}) lançada por {@link world.Score#increaseScoreByLines(world.Level, int)} e {@link world.Score#increaseScoreBySoftDrop(int)}
 * quando um valor está fora dos limites permitidos. Funciona como proteção contra estados
 * inconsistentes do jogo.
 */
public class InvalidScoreException extends RuntimeException {
    
    /**
     * Cria a exceção com uma mensagem descrevendo o valor inválido.
     *
     * @param message descrição do problema
     */
    public InvalidScoreException(String message){
        super(message);
    }

}
