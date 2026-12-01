package world;

import exception.InvalidScoreException;

/**
 * Pontuação atual do jogo, de {@value #START_SCORE} a {@value #MAX_SCORE}. Ao chegar ao máximo, o
 * {@link game.MainGame} encerra o jogo (Game Over).
 *
 * <p>A pontuação vem de duas fontes:
 * <ul>
 *   <li>linhas completadas: valor base ({@value #SINGLE_SCORE}, {@value #DOUBLE_SCORE},
 *       {@value #TRIPLE_SCORE} ou {@value #TETRIS_SCORE}) multiplicado por {@code level + 1}
 *       ({@link #increaseScoreByLines(Level, int)});</li>
 *   <li>queda rápida: 1 ponto por linha percorrida, sem multiplicar por level
 *       ({@link #increaseScoreBySoftDrop(int)}).</li>
 * </ul>
 */
public class Score {

    /**
     * Pontuação inicial.
     */
    public static final int START_SCORE = 0; 
    /**
     * Pontuação máxima; ao atingi-la o jogo termina.
     */
    public static final int MAX_SCORE = 999999; 

    /**
     * Quantidade de linhas completadas de uma vez em um <i>Single</i>.
     */
    public static final int SINGLE = 1;
    /**
     * Quantidade de linhas completadas de uma vez em um <i>Double</i>.
     */
    public static final int DOUBLE = 2;
    /**
     * Quantidade de linhas completadas de uma vez em um <i>Triple</i>.
     */
    public static final int TRIPLE = 3;
    /**
     * Quantidade de linhas completadas de uma vez em um <i>Tetris</i>.
     */
    public static final int TETRIS = 4;

    /**
     * Pontos base por completar 1 linha (<i>Single</i>).
     */
    public static final int SINGLE_SCORE = 40;
    /**
     * Pontos base por completar 2 linhas (<i>Double</i>).
     */
    public static final int DOUBLE_SCORE = 100;
    /**
     * Pontos base por completar 3 linhas (<i>Triple</i>).
     */
    public static final int TRIPLE_SCORE = 300;
    /**
     * Pontos base por completar 4 linhas (<i>Tetris</i>).
     */
    public static final int TETRIS_SCORE = 1200;

    /**
     * Pontuação atual.
     */
    private int currentScore = START_SCORE;

    /**
     * Retorna a pontuação atual.
     *
     * @return pontuação atual
     */
    public int getCurrentScore(){
        return this.currentScore;
    }

    /**
     * Verifica se a pontuação chegou ao máximo, o que encerra o jogo.
     *
     * @return {@code true} se a pontuação é {@code MAX_SCORE} ou maior
     */
    public boolean hasReachedMax(){
        return this.currentScore >= MAX_SCORE;
    }

    /**
     * Define a pontuação atual. O valor não é validado aqui, pois é usado nos testes unitários.
     *
     * @param value nova pontuação
     */
    public void setCurrentScore(int value){
        this.currentScore = value;
    }

    /**
     * Método de guarda: verifica se a pontuação atual é válida.
     *
     * @throws InvalidScoreException se a pontuação estiver abaixo de {@code START_SCORE} ou acima de {@code MAX_SCORE}
     */
    private void increaseScoreGuard() {
        if (this.currentScore < START_SCORE)
            throw new InvalidScoreException("Score below " + START_SCORE);
        if (this.currentScore > MAX_SCORE)
            throw new InvalidScoreException("Score above " + MAX_SCORE);
    }

    /**
     * Soma a pontuação de linhas completadas: valor base da quantidade de linhas multiplicado por
     * {@code level + 1}. A pontuação para em {@code MAX_SCORE}.
     *
     * @param level level usado no multiplicador (o level de antes de eventualmente subir)
     * @param completedLines quantidade de linhas completadas de uma vez, de {@code SINGLE} a {@code TETRIS}
     * @throws InvalidScoreException se a pontuação atual ou {@code completedLines} forem inválidos
     */
    public void increaseScoreByLines(Level level, int completedLines){
        increaseScoreGuard();
        if (completedLines < Score.SINGLE || completedLines > Score.TETRIS)
            throw new InvalidScoreException("Invalid completed lines quantity: " + completedLines);

        int baseScoreValue = 0;
        switch (completedLines) {
            case SINGLE:
                baseScoreValue = SINGLE_SCORE;
                break;
            case DOUBLE:
                baseScoreValue = DOUBLE_SCORE;
                break;
            case TRIPLE:
                baseScoreValue = TRIPLE_SCORE;
                break;
            case TETRIS:
                baseScoreValue = TETRIS_SCORE;
                break;
            default:
                break;
        }

        if ((this.currentScore + (baseScoreValue * (level.getCurrentLevel() + 1))) > MAX_SCORE)
            this.currentScore = MAX_SCORE;
        else
            this.currentScore = this.currentScore + (baseScoreValue * (level.getCurrentLevel() + 1));
    }

    /**
     * Soma a pontuação da queda rápida: 1 ponto por linha percorrida, sem multiplicar por level.
     * A pontuação para em {@code MAX_SCORE}.
     *
     * @param skippedLinesQuantity quantidade de linhas percorridas, de 0 até {@link Board#BOARD_HEIGHT}
     * @throws InvalidScoreException se a pontuação atual ou a quantidade de linhas forem inválidas
     */
    public void increaseScoreBySoftDrop(int skippedLinesQuantity) {
        increaseScoreGuard();
        if (skippedLinesQuantity < 0 || skippedLinesQuantity > Board.BOARD_HEIGHT)
            throw new InvalidScoreException("Invalid skipped lines quantity: " + skippedLinesQuantity);

        if (this.currentScore + skippedLinesQuantity > MAX_SCORE)
            this.currentScore = MAX_SCORE; // ignora a pontuação extra
        else
            this.currentScore = this.currentScore + skippedLinesQuantity;
    }
    
}
