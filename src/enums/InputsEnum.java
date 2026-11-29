package enums;

import java.util.Locale;

/**
 * Tipos de entrada disponíveis.
 *
 * <p>Usado por {@link inputs.InputFactory} para decidir qual implementação de
 * {@link inputs.IInputs} criar.
 */
public enum InputsEnum {
    /**
     * Entrada pelo teclado ({@link inputs.KeyboardInput}).
     */
    KEYBOARD;

    /**
     * Retorna o tipo de entrada padrão.
     *
     * @return {@link #KEYBOARD}
     */
    public static InputsEnum from() { return KEYBOARD; }
    /**
     * Converte um texto no tipo de entrada correspondente, ignorando espaços nas pontas e
     * diferença entre maiúsculas e minúsculas.
     *
     * @param mode nome do tipo de entrada (por exemplo, {@code "keyboard"})
     * @return o tipo de entrada correspondente
     * @throws IllegalArgumentException se {@code mode} não corresponder a nenhum tipo de entrada
     */
    public static InputsEnum from(String mode) {
        try {
            return valueOf(mode.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                "Mode must be keyboard: " + mode,
                exception
            );
        }
    }
}
