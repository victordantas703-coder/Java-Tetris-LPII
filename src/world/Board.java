package world;

import gameobject.Block;
import gameobject.Shape;

/**
 * Tabuleiro do jogo: uma matriz de {@link Block blocos} de {@value #BOARD_HEIGHT} linhas por
 * {@value #BOARD_WIDTH} colunas.
 *
 * <p>As células são indicadas por (coluna, linha), com a linha 0 no topo. Uma célula vazia guarda
 * {@code null}. O tabuleiro só guarda os blocos já fixados; a peça em queda ({@link gameobject.Shape})
 * fica fora dele até ser fixada por {@link #lock(gameobject.Shape)}.
 *
 * <p>Quando uma linha é completada, ela é primeiro <i>marcada</i> ({@link #markCompletedRows()}),
 * para que o renderizador possa exibi-la piscando, e só depois <i>removida</i>
 * ({@link #removeMarkedRows()}).
 */
public class Board {

    /**
     * Quantidade de linhas do tabuleiro.
     */
    public static final int BOARD_HEIGHT = 20;
    /**
     * Quantidade de colunas do tabuleiro.
     */
    public static final int BOARD_WIDTH = 10;

    /**
     * Matriz de blocos, indexada por {@code [linha][coluna]}. {@code null} indica célula vazia.
     */
    private Block[][] cells = new Block[BOARD_HEIGHT][BOARD_WIDTH];
    /**
     * Indica, para cada linha, se ela está marcada para ser removida.
     */
    private final boolean[] markedRows = new boolean[BOARD_HEIGHT];

    /**
     * Verifica se a célula pertence ao tabuleiro.
     *
     * @param column coluna da célula
     * @param row linha da célula
     * @return {@code true} se a célula está dentro dos limites do tabuleiro
     */
    public boolean isInside(int column, int row) {
        return column >= 0 && column < BOARD_WIDTH && row >= 0 && row < BOARD_HEIGHT;
    }

    /**
     * Retorna o bloco de uma célula.
     *
     * @param column coluna da célula
     * @param row linha da célula
     * @return o bloco, ou {@code null} se a célula estiver vazia ou fora do tabuleiro
     */
    public Block getBlock(int column, int row) {
        return isInside(column, row) ? cells[row][column] : null;
    }

    /**
     * Coloca (ou remove) um bloco em uma célula. A posição do bloco é atualizada para a da célula.
     *
     * @param column coluna da célula
     * @param row linha da célula
     * @param block bloco a guardar, ou {@code null} para esvaziar a célula
     * @throws IllegalArgumentException se a célula estiver fora do tabuleiro
     */
    public void setBlock(int column, int row, Block block) {
        if (!isInside(column, row))
            throw new IllegalArgumentException("Celula fora do tabuleiro: " + column + "," + row);
        cells[row][column] = block;
        if (block != null)
            block.setPosition(column, row);
    }

    /**
     * Verifica se a célula pode ser ocupada.
     *
     * @param column coluna da célula
     * @param row linha da célula
     * @return {@code true} se a célula está dentro do tabuleiro e vazia
     */
    public boolean isFree(int column, int row) {
        return isInside(column, row) && cells[row][column] == null;
    }

    /**
     * Verifica se a peça cabe na sua posição atual, isto é, se todos os seus blocos estão dentro do
     * tabuleiro e em células vazias. Usado para validar movimentos, rotações e o nascimento de peças.
     *
     * @param shape peça a verificar
     * @return {@code true} se nenhum bloco da peça sai do tabuleiro ou colide com outro bloco
     */
    public boolean canPlace(Shape shape) {
        for (Block block : shape.getBlocks()) {
            if (!isFree(block.getX(), block.getY()))
                return false;
        }
        return true;
    }

    /**
     * Fixa a peça no tabuleiro: seus blocos passam a ser guardados nas células que ocupam.
     *
     * @param shape peça a fixar
     * @throws IllegalArgumentException se algum bloco da peça estiver fora do tabuleiro
     */
    public void lock(Shape shape) {
        for(Block block : shape.getBlocks()) {
            setBlock(block.getX(), block.getY(), block);
        }
    }

    /**
     * Verifica se todas as células da linha estão ocupadas.
     *
     * @param row linha a verificar, entre 0 e {@code BOARD_HEIGHT - 1}
     * @return {@code true} se a linha está completa
     */
    public boolean isRowComplete(int row) {
        for (int column = 0; column < BOARD_WIDTH; column++) {
            if (cells[row][column] == null) 
                return false;
        }
        return true;
    }

    /**
     * Marca todas as linhas completas. As marcas anteriores são recalculadas. As linhas continuam no
     * tabuleiro até {@link #removeMarkedRows()}.
     *
     * @return quantidade de linhas marcadas
     */
    public int markCompletedRows() {
        int count = 0;
        for (int row = 0; row < BOARD_HEIGHT; row++) {
            markedRows[row] = isRowComplete(row);
            if (markedRows[row])
                count++;
        }
        return count;
    }

    /**
     * Verifica se a linha está marcada para ser removida (usado para exibi-la piscando).
     *
     * @param row linha a verificar
     * @return {@code true} se a linha está marcada; {@code false} também para linhas fora do tabuleiro
     */
    public boolean isRowMarked(int row) {
        return row >= 0 && row < BOARD_HEIGHT && markedRows[row];
    }

    /**
     * Remove as linhas marcadas e faz descer tudo o que estava acima delas. As posições dos blocos
     * são atualizadas e todas as marcas são limpas.
     *
     * @return quantidade de linhas removidas
     */
    public int removeMarkedRows() {
        Block[][] result = new Block[BOARD_HEIGHT][BOARD_WIDTH];
        int removed = 0;
        int targetRow = BOARD_HEIGHT - 1;

        for (int row = BOARD_HEIGHT - 1; row >= 0; row--) {
            if (markedRows[row]) {
                removed++;
                continue;
            }
            for (int column = 0; column < BOARD_WIDTH; column++) {
                Block block = cells[row][column];
                result[targetRow][column] = block;
                if (block != null)
                    block.setPosition(column, targetRow);
            }
            targetRow--;
        }

        cells = result;
        java.util.Arrays.fill(markedRows, false);
        return removed;
    }

    /**
     * Esvazia o tabuleiro e limpa as marcas de linhas.
     */
    public void clear() {
        cells = new Block[BOARD_HEIGHT][BOARD_WIDTH];
        java.util.Arrays.fill(markedRows, false);
    }

}
