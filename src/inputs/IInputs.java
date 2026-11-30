package inputs;

import enums.CommandsEnum;
import java.awt.Component;

/**
 * Origem dos comandos do jogador. Esconde do {@link game.MainGame} o
 * dispositivo físico: ele só enxerga {@link enums.CommandsEnum comandos}.
 *
 * <p>Há duas formas de consultar a entrada, porque o jogo precisa de duas informações diferentes:
 * <ul>
 *   <li>{@link #pollCommand()}: "o jogador acabou de acionar algo?" Cada pressão gera um único
 *       comando.</li>
 *   <li>{@link #isHeld(enums.CommandsEnum)}: "o botão ainda está pressionado?" Usado na queda
 *       rápida e na repetição do movimento lateral.</li>
 * </ul>
 */
public interface IInputs {
    
    /**
     * Registra a entrada como ouvinte dos eventos do componente de exibição.
     *
     * @param eventSource componente que recebe os eventos de entrada (veja {@link ui.IRenderer#getEventSource()})
     */
    void bindInput(Component eventSource);

    /**
     * Retira o próximo comando acionado desde a última consulta.
     *
     * @return o comando mais antigo ainda não lido, ou {@code null} se não houver nenhum
     */
    CommandsEnum pollCommand();

    /**
     * Informa se o comando está sendo segurado neste momento.
     *
     * @param command comando a verificar
     * @return {@code true} enquanto o botão correspondente estiver pressionado
     */
    boolean isHeld(CommandsEnum command);
}
