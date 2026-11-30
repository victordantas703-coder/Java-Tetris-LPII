package gameobject;

/**
 * Objeto posicionado na grade do tabuleiro.
 *
 * <p>A posição é dada em <b>células</b>, não em pixels: {@code x} é a coluna e {@code y} é a
 * linha, com a linha 0 no topo.
 * É a superclasse de {@link Block} e de {@link Shape}.
 */
public class GameObject {

    /**
     * Coluna onde o objeto está.
     */
    private int x;
    /**
     * Linha onde o objeto está (0 é a linha do topo).
     */
    private int y;

    /**
     * Retorna a coluna do objeto.
     *
     * @return coluna (começa em 0, na esquerda)
     */
    public int getX() {
        return x;
    }

    /**
     * Retorna a linha do objeto.
     *
     * @return linha (começa em 0, no topo)
     */
    public int getY() {
        return y;
    }

    /**
     * Define a posição do objeto. Subclasses podem sobrescrever para manter outros elementos
     * sincronizados (como faz {@link Shape}).
     *
     * @param x nova coluna
     * @param y nova linha
     */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Verifica se o objeto está na célula informada.
     *
     * @param x coluna a verificar
     * @param y linha a verificar
     * @return {@code true} se o objeto está exatamente nessa célula
     */
    public boolean isAt(int x, int y) {
        return this.x == x && this.y == y;
    }

}
