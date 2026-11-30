package inputs;

import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import enums.CommandsEnum;

/**
 * Entrada pelo teclado. Teclas:
 * <ul>
 *   <li>setas esquerda, direita e baixo: {@code LEFT}, {@code RIGHT} e {@code DOWN};</li>
 *   <li>Enter: {@code START} (iniciar/pausar);</li>
 *   <li>Z: {@code ROTATE_CLOCKWISE} (girar no sentido horário);</li>
 *   <li>X: {@code ROTATE_COUNTERCLOCKWISE} (girar no sentido anti-horário).</li>
 * </ul>
 *
 * <p>Cada evento de tecla vira um comando ({@link enums.CommandsEnum}) em uma fila, lida por
 * {@link #pollCommand()}, e o estado "segurado" de cada comando é mantido para
 * {@link #isHeld(enums.CommandsEnum)}. A repetição automática de teclas do sistema operacional
 * é descartada: segurar uma tecla gera apenas um comando.
 */
public class KeyboardInput extends KeyAdapter implements IInputs {
    
    /**
     * Tolerância, em nanossegundos, depois de soltar uma tecla em que ela ainda conta como segurada.
     * Em alguns sistemas operacionais, segurar uma tecla gera sequências de "soltou + pressionou"; a
     * tolerância impede que isso seja tratado como soltura real ou como nova pressão.
     */
    private static final long RELEASE_GRACE_NANOS = 20_000_000L;

    /**
     * Associa o código de cada tecla ({@link java.awt.event.KeyEvent}) ao comando do jogo.
     */
    private final Map<Integer, CommandsEnum> keyMap = new java.util.HashMap<>();
    /**
     * Indica quais comandos estão com a tecla pressionada neste momento.
     */
    private final Map<CommandsEnum, Boolean> held = new EnumMap<>(CommandsEnum.class);
    /**
     * Instante ({@link System#nanoTime()}) em que cada comando foi solto pela última vez.
     */
    private final Map<CommandsEnum, Long> releasedAt = new EnumMap<>(CommandsEnum.class);
    /**
     * Fila de comandos acionados e ainda não lidos por {@link #pollCommand()}.
     */
    private final Queue<CommandsEnum> pressed = new ConcurrentLinkedQueue<>();

    /**
     * Cria a entrada e define o mapeamento de teclas para comandos.
     */
    public KeyboardInput() {
        keyMap.put(KeyEvent.VK_LEFT, CommandsEnum.LEFT);
        keyMap.put(KeyEvent.VK_RIGHT, CommandsEnum.RIGHT);
        keyMap.put(KeyEvent.VK_DOWN, CommandsEnum.DOWN);
        keyMap.put(KeyEvent.VK_ENTER, CommandsEnum.START);
        keyMap.put(KeyEvent.VK_Z, CommandsEnum.ROTATE_CLOCKWISE);
        keyMap.put(KeyEvent.VK_X, CommandsEnum.ROTATE_COUNTERCLOCKWISE);
    }

    /**
     * Passa a escutar o teclado do componente informado.
     *
     * @param eventSource componente que recebe os eventos de teclado
     */
    @Override
    public void bindInput(Component eventSource) {
        eventSource.addKeyListener(this);
    }

    /**
     * Retira o próximo comando acionado.
     *
     * @return o comando mais antigo ainda não lido, ou {@code null} se a fila estiver vazia
     */
    @Override
    public CommandsEnum pollCommand() {
        return pressed.poll();
    }

    /**
     * Informa se a tecla do comando está pressionada, considerando também a tolerância de soltura
     * ({@code RELEASE_GRACE_NANOS}).
     *
     * @param command comando a verificar
     * @return {@code true} se a tecla está pressionada ou foi solta há menos que a tolerância
     */
    @Override
    public boolean isHeld(CommandsEnum command) {
        if (held.getOrDefault(command, false))
            return true;

        long released = releasedAt.getOrDefault(command, Long.MIN_VALUE / 2);   //
        return System.nanoTime() - released < RELEASE_GRACE_NANOS;              // filtro necessário para prevenir sequencias de pressionar e soltar em alguns SOs
    }

    /**
     * Trata o aperto de uma tecla: marca o comando como segurado e, se ele não estava segurado,
     * coloca-o na fila. Isso descarta a repetição automática do sistema operacional.
     *
     * @param event evento de tecla pressionada; teclas sem comando associado são ignoradas
     */
    @Override
    public void keyPressed(KeyEvent event) {
        CommandsEnum command = keyMap.get(event.getKeyCode());
        if (command == null)
            return;

        boolean wasHeld = isHeld(command);
        held.put(command, true);
        if (!wasHeld)                  // previne auto-repeat do SO
            pressed.add(command);
    }

    /**
     * Trata a soltura de uma tecla: marca o comando como não segurado e guarda o instante da soltura.
     *
     * @param event evento de tecla solta; teclas sem comando associado são ignoradas
     */
    @Override
    public void keyReleased(KeyEvent event) {
        CommandsEnum command = keyMap.get(event.getKeyCode());
        if (command == null)
            return;

        held.put(command, false);
        releasedAt.put(command, System.nanoTime());
    }

}
