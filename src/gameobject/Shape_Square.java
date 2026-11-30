package gameobject;

import java.awt.Color;

/**
 * Peça quadrado, cor amarela. Possui 1 estado de rotação, ou seja, girar não altera a peça.
 *
 * <p>Formato inicial:
 * <pre>
 * ▢▢
 * ▢▢
 * </pre>
 *
 * <p>Os movimentos e as rotações estão implementados em {@link Shape}; esta classe só informa os dados da peça.
 */
public class Shape_Square extends Shape {

    /**
     * Deslocamentos {@code {x, y}} dos 4 blocos em relação ao pivô, na forma inicial.
     */
    private static final int[][] SPAWN_OFFSETS = { {0, 0}, {1, 0}, {0, 1}, {1, 1} };

    /**
     * Cria a peça na posição (0, 0); use {@link #setPosition(int, int)} para posicioná-la.
     */
    public Shape_Square() {
        super(Color.yellow, SPAWN_OFFSETS, 1);
    }

}