package gameobject;

import java.awt.Color;

/**
 * Um quadradinho do jogo. Uma peça ({@link Shape}) é formada por 4 blocos e, quando é fixada,
 * seus blocos passam a fazer parte do {@link world.Board}.
 *
 * <p>A posição (herdada de {@link GameObject}) é dada em células da grade.
 */
public class Block extends GameObject {
    
    /**
     * Cor usada para desenhar o bloco.
     */
    public Color blockColor;

    /**
     * Cria um bloco com a cor informada.
     *
     * @param blockColor cor do bloco
     */
    public Block(Color blockColor){
        this.blockColor = blockColor;
    }

    /**
     * Retorna a cor do bloco.
     *
     * @return cor do bloco
     */
    public Color getBlockColor() {
        return blockColor;
    }
    
}