package gameobject;

import java.awt.Color;

/**
 * Peça barra, cor ciano. Possui 2 estados de rotação (horizontal e vertical).
 *
 * <p>Formato inicial:
 * <pre>
 * ▢▢▢▢
 * </pre>
 *
 * <p>Os movimentos e as rotações estão implementados em {@link Shape}; esta classe só informa os dados da peça.
 */
public class Shape_Bar extends Shape {

    /**
     * Deslocamentos {@code {x, y}} dos 4 blocos em relação ao pivô, na forma inicial.
     */
    private static final int[][] SPAWN_OFFSETS = { {0, 0}, {1, 0}, {-1, 0}, {2, 0} };

    /**
     * Cria a peça na posição (0, 0); use {@link #setPosition(int, int)} para posicioná-la.
     */
    public Shape_Bar() {
        super(Color.cyan, SPAWN_OFFSETS, 2);
    }

}
