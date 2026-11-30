package world;

import exception.InvalidLinesException;

/**
 * Quantidade de linhas completadas na partida, de {@value #START_LINES} a {@value #MAX_LINES}.
 * Esta classe só guarda e protege o valor; quem decide quando somar é o {@link game.MainGame}.
 */
public class Lines {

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
     * Quantidade de linhas completadas de uma vez em um <i>Tetris</i> (o máximo possível).
     */
    public static final int TETRIS = 4;
    
    /**
     * Quantidade inicial de linhas.
     */
    public static final int START_LINES = 0;
    /**
     * Maior quantidade de linhas que o contador guarda.
     */
    public static final int MAX_LINES = 999999;

    /**
     * Quantidade atual de linhas completadas.
     */
    private int currentLines = START_LINES;

    /**
     * Retorna a quantidade de linhas completadas.
     *
     * @return quantidade atual de linhas
     */
    public int getCurrentLines(){
        return this.currentLines;
    }

    /**
     * Define a quantidade de linhas. O valor não é validado aqui, pois é usado nos testes unitários.
     *
     * @param value nova quantidade de linhas
     */
    public void setCurrentLines(int value){
        this.currentLines = value;
    }

    /**
     * Método de guarda: verifica se o contador e a quantidade de linhas a somar são válidos.
     *
     * @param completedLines quantidade de linhas a somar
     * @throws InvalidLinesException se o contador atual estiver fora de {@code START_LINES}..{@code MAX_LINES}
     *         ou se {@code completedLines} não estiver entre {@code SINGLE} e {@code TETRIS}
     */
    private void increaseLinesGuard(int completedLines){
        if (this.currentLines < START_LINES)
            throw new InvalidLinesException("Lines below " + START_LINES);
        if (this.currentLines > MAX_LINES)
            throw new InvalidLinesException("Lines above " + MAX_LINES);
        if (completedLines < SINGLE || completedLines > TETRIS)
            throw new InvalidLinesException("Invalid completed lines quantity: " + completedLines);
    }

    /**
     * Soma linhas completadas. O contador para em {@code MAX_LINES}; o excedente é ignorado.
     *
     * @param completedLines quantidade de linhas completadas de uma vez, de {@code SINGLE} a {@code TETRIS}
     * @throws InvalidLinesException se o contador atual ou {@code completedLines} forem inválidos
     */
    public void increaseLines(int completedLines){
        increaseLinesGuard(completedLines);

        if(this.currentLines + completedLines > MAX_LINES)
            this.currentLines = MAX_LINES; // ignora as linhas adicionais
        else
            this.currentLines = this.currentLines + completedLines;
    }

}
