package gameobject;

import enums.CommandsEnum;

import java.awt.Color;


/**
 * Peça do Tetris: 4 {@link Block blocos} e seus estados de rotação.
 *
 * <p><b>Como a peça é representada:</b> a posição da própria peça (herdada de
 * {@link GameObject}) é uma célula de referência, o <i>pivô</i>. Cada bloco fica em
 * "pivô + deslocamento", e os deslocamentos mudam conforme o estado de rotação. Mover a peça é
 * mudar o pivô; girar é trocar o conjunto de deslocamentos.
 *
 * <p><b>Colisão:</b> a peça não conhece o tabuleiro. Quem a usa ({@link game.MainGame}) move ou
 * gira a peça, pergunta ao {@link world.Board} se ela cabe e desfaz o movimento se não couber.
 * Não há <i>wall kick</i>, uma rotação que colidiria é cancelada.
 *
 * <p>As subclasses ({@link Shape_Bar}, {@link Shape_LD}, {@link Shape_LE}, {@link Shape_Square},
 * {@link Shape_T}, {@link Shape_ZD} e {@link Shape_ZE}) apenas informam a cor, o formato inicial e
 * a quantidade de estados de rotação.
 */
public abstract class Shape extends GameObject {

    /**
     * Quantidade de blocos de toda peça.
     */
    private static final int SHAPE_BLOCKS_QUANTITY = 4;

    /**
     * Os blocos da peça. São criados uma única vez; apenas suas posições mudam.
     */
    private final Block[] blocks = new Block[SHAPE_BLOCKS_QUANTITY];
    /**
     * Estados de rotação, indexados por {@code [estado][bloco]}; cada item é o deslocamento {@code {x, y}} do bloco em relação ao pivô.
     */
    private final int[][][] rotationStates;
    /**
     * Estado de rotação atual (índice em {@code rotationStates}). Começa na forma inicial da peça.
     */
    private int rotationIndex = 0;

    /**
     * Cria a peça. Os estados de rotação seguintes ao inicial são calculados girando o anterior
     * 90° no sentido horário.
     *
     * @param blockColor cor dos 4 blocos
     * @param spawnOffsets deslocamentos {@code {x, y}} dos 4 blocos, em relação ao pivô, na forma inicial
     * @param rotationStatesQuantity quantidade de estados de rotação
     */
    protected Shape(Color blockColor, int[][] spawnOffsets, int rotationStatesQuantity) {
        
        for (int i = 0; i < SHAPE_BLOCKS_QUANTITY; i++) {
            this.blocks[i] = new Block(blockColor);
        }

        this.rotationStates = new int[rotationStatesQuantity][][];
        this.rotationStates[0] = spawnOffsets;
        for (int i = 1; i < rotationStatesQuantity; i++) {
            this.rotationStates[i] = rotateClockwise(this.rotationStates[i - 1]);
        }

        refreshBlocksPosition();
    }

    /**
     * Gira deslocamentos 90° no sentido horário. Como o eixo y cresce para baixo, a fórmula é
     * {@code (x, y) → (-y, x)}.
     *
     * @param offsets deslocamentos {@code {x, y}} dos blocos
     * @return novos deslocamentos, já girados (o array original não é alterado)
     */
    private static int[][] rotateClockwise(int[][] offsets) {
        
        int[][] rotated = new int[offsets.length][];
        for (int i = 0; i < offsets.length; i++) {
            rotated[i] = new int[] { -offsets[i][1], offsets[i][0] };
        }

        return rotated;
    }

    /**
     * Retorna os blocos da peça.
     *
     * @return uma cópia do array de blocos (os objetos {@link Block} são os mesmos da peça)
     */
    public Block[] getBlocks() {
        return blocks.clone();
    }

    /**
     * Move o pivô da peça e reposiciona os 4 blocos junto com ele, mantendo-os sempre sincronizados.
     *
     * @param x nova coluna do pivô
     * @param y nova linha do pivô
     */
    @Override
    public void setPosition(int x, int y) {
        super.setPosition(x, y);
        refreshBlocksPosition();
    }

    /**
     * Move a peça relativamente à posição atual.
     *
     * @param deltaColumns quantidade de colunas a somar (negativo move para a esquerda)
     * @param deltaRows quantidade de linhas a somar (positivo move para baixo)
     */
    public void move(int deltaColumns, int deltaRows) {
        setPosition(getX() + deltaColumns, getY() + deltaRows);
    }

    /**
     * Aplica à peça um comando de movimento lateral ou de rotação.
     *
     * @param command {@code LEFT}, {@code RIGHT}, {@code ROTATE_CLOCKWISE} ou {@code ROTATE_COUNTERCLOCKWISE}
     * @throws IllegalArgumentException se o comando não move a peça (por exemplo, {@code START})
     */
    public void updateBlocksPosition(CommandsEnum command) {
        switch (command) {
            case LEFT -> move(-1, 0);
            case RIGHT -> move(1, 0);
            case ROTATE_CLOCKWISE -> rotate(1);
            case ROTATE_COUNTERCLOCKWISE -> rotate(-1);
            default -> throw new IllegalArgumentException("Command does not move the shape: " + command);
        }
    }

    /**
     * Desce a peça uma linha.
     */
    public void updateFall() {
        move(0, 1);
    }

    /**
     * Avança ou retrocede o estado de rotação, voltando ao início quando passa do último estado.
     *
     * @param step {@code 1} para o sentido horário ou {@code -1} para o anti-horário
     */
    private void rotate(int step) {
        rotationIndex = Math.floorMod(rotationIndex + step, rotationStates.length);
        refreshBlocksPosition();
    }

    /**
     * Coloca cada bloco em "pivô + deslocamento do estado atual". É o único ponto que escreve a posição dos blocos.
     */
    private void refreshBlocksPosition() {
        int[][] offsets = rotationStates[rotationIndex];
        for (int i = 0; i < SHAPE_BLOCKS_QUANTITY; i++) {
            blocks[i].setPosition(getX() + offsets[i][0], getY() + offsets[i][1]);
        }
    }

}
