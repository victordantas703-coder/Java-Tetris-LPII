package gameobject;

import java.util.Random;

/**
 * Fábrica de peças: sorteia e cria um dos 7 formatos do Tetris.
 *
 * <p>É usada por {@link world.NextShape} para renovar a próxima peça.
 */
public class ShapeFactory {
    
    /**
     * Quantidade de formatos de peça existentes.
     */
    private static final int SHAPES_QUANTITY = 7;

    /**
     * Sorteia uma peça nova. Os 7 formatos têm a mesma probabilidade.
     *
     * @return uma nova peça, na posição e rotação iniciais (nunca {@code null}, pois o sorteio está
     *         sempre entre 0 e {@code SHAPES_QUANTITY - 1})
     */
    public static Shape generateShape() {
        
        Shape shape = null;
        
        int randomNumber = new Random().nextInt(SHAPES_QUANTITY);
        switch (randomNumber) {
            case 0:
                shape = new Shape_LD();
                break;
            case 1:
                shape = new Shape_LE();
                break;
            case 2:
                shape = new Shape_Square();
                break;
            case 3:
                shape = new Shape_T();
                break;
            case 4:
                shape = new Shape_ZD();
                break;
            case 5:
                shape = new Shape_ZE();
                break;
            case 6:
                shape = new Shape_Bar();
                break;
            default:
                break;
        }

        return shape;

    }

}
