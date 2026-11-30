package exception;

/**
 * Indica a quantidade de linhas inválido(a).
 *
 * <p>É uma exceção não verificada ({@link RuntimeException}) lançada por {@link world.Lines#increaseLines(int)}
 * quando um valor está fora dos limites permitidos. Funciona como proteção contra estados
 * inconsistentes do jogo.
 */
public class InvalidLinesException extends RuntimeException {
    
    /**
     * Cria a exceção com uma mensagem descrevendo o valor inválido.
     *
     * @param message descrição do problema
     */
    public InvalidLinesException(String message){
        super(message);
    }

}
