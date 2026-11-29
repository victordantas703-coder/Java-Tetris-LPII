package exception;

/**
 * Indica o level inválido(a).
 *
 * <p>É uma exceção não verificada ({@link RuntimeException}) lançada por {@link world.Level#increaseLevel()}
 * quando um valor está fora dos limites permitidos. Funciona como proteção contra estados
 * inconsistentes do jogo.
 */
public class InvalidLevelException extends RuntimeException {
    
    /**
     * Cria a exceção com uma mensagem descrevendo o valor inválido.
     *
     * @param message descrição do problema
     */
    public InvalidLevelException(String message){
        super(message);
    }

}
