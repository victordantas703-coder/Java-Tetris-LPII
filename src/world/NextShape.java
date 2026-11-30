package world;

import gameobject.Shape;
import gameobject.ShapeFactory;

/**
 * Guarda a próxima peça a ser adquirida. O {@link game.MainGame} usa {@link #take()} para obter
 * uma peça e, em seguida, esta classe usa {@link gameobject.ShapeFactory} para guardar uma nova.
 * Assim o jogador sempre pode ver a peça seguinte.
 */
public class NextShape {
    
    /**
     * Próxima peça, já sorteada.
     */
    private Shape shape = ShapeFactory.generateShape();

    /**
     * Consulta a próxima peça sem retirá-la (usado para exibi-la).
     *
     * @return a próxima peça
     */
    public Shape getShape() {
        return shape;
    }

    /**
     * Entrega a próxima peça e sorteia a seguinte. Como no Tetris de Game Boy, se a nova peça for do
     * mesmo formato da que acabou de sair, sorteia mais uma vez.
     *
     * @return a peça que estava guardada
     */
    public Shape take() {
        Shape taken = shape;
        shape = ShapeFactory.generateShape();
        // Se o sorteio gerar a mesma peça que a anterior, sorteia novamente, como no tetris de gameboy
        if(shape.getClass().equals(taken.getClass())) {
            shape = ShapeFactory.generateShape();
        }
        return taken;
    }
}
