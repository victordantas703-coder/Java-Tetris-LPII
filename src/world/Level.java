package world;

import exception.InvalidLevelException;

/**
 * Level atual do jogo, de {@value #START_LEVEL} a {@value #MAX_LEVEL}.
 *
 * <p>Quanto maior o level, mais rápido a peça cai ({@link #getFallDelayMs()}). A regra de quando
 * subir de level fica em {@link game.MainGame}; esta classe só guarda e protege o valor.
 */
public class Level {
    
    /**
     * Level inicial do jogo.
     */
    public static final int START_LEVEL = 0; 
    /**
     * Maior level possível.
     */
    public static final int MAX_LEVEL = 9; 

    /**
     * Tempo, em milissegundos, que a peça leva para descer uma linha em cada level.
     */
    private static final int[] FALL_DELAY_MS = { 887, 820, 753, 686, 619, 552, 469, 368, 285, 184 };

    /**
     * Level atual.
     */
    private int currentLevel = START_LEVEL;

    /**
     * Retorna o level atual.
     *
     * @return level atual
     */
    public int getCurrentLevel(){
        return this.currentLevel;
    }

    /**
     * Define o level atual. O valor não é validado aqui, pois é usado nos testes unitários.
     *
     * @param value novo level
     */
    public void setCurrentLevel(int value){
        this.currentLevel = value;
    }

    /**
     * Retorna o tempo que a peça leva para descer uma linha no level atual.
     *
     * @return tempo em milissegundos (887 no level 0, diminuindo até 184 no level 9); levels fora dos limites são tratados como o mais próximo
     */
    public int getFallDelayMs(){
        return FALL_DELAY_MS[Math.max(START_LEVEL, Math.min(MAX_LEVEL, this.currentLevel))];
    }

    /**
     * Método de guarda: verifica se o level atual é válido.
     *
     * @throws InvalidLevelException se o level atual estiver abaixo de {@code START_LEVEL} ou acima de {@code MAX_LEVEL}
     */
    private void increaseLevelGuard(){
        if (this.currentLevel < START_LEVEL)
            throw new InvalidLevelException("Level below " + START_LEVEL);
        if (this.currentLevel > MAX_LEVEL)
            throw new InvalidLevelException("Level above " + MAX_LEVEL);
    }

    /**
     * Sobe um level, a menos que já esteja no máximo.
     *
     * @return {@code true} se o level subiu; {@code false} se já estava em {@code MAX_LEVEL}
     * @throws InvalidLevelException se o level atual for inválido
     */
    public Boolean increaseLevel(){
        increaseLevelGuard();

        if (this.currentLevel < MAX_LEVEL){
            this.currentLevel++;
            return true;
        }

        return false;
    }

}
