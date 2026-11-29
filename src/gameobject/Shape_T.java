package gameobject;

import java.awt.Color;

/**
 * Peça T, cor magenta. Possui 4 estados de rotação.
 *
 * <p>Formato inicial:
 * <pre>
 * ▢▢▢
 *  ▢ 
 * </pre>
 *
 * <p>Os movimentos e as rotações estão implementados em {@link Shape}; esta classe só informa os dados da peça.
 */
public class Shape_T extends Shape {

    /**
     * Deslocamentos {@code {x, y}} dos 4 blocos em relação ao pivô, na forma inicial.
     */
    private static final int[][] SPAWN_OFFSETS = { {0, 0}, {1, 0}, {-1, 0}, {0, 1} };

    /**
     * Cria a peça na posição (0, 0); use {@link #setPosition(int, int)} para posicioná-la.
     */
    public Shape_T() {
        super(Color.magenta, SPAWN_OFFSETS, 4);
    }

}
