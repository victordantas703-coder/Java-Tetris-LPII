package enums;

import java.util.Locale;

/**
 * Idiomas disponíveis no jogo.
 *
 * <p>Usado na tela de seleção de idioma e por {@link language.LanguageFactory} para decidir
 * qual implementação de {@link language.ILanguage} criar.
 */
public enum LanguageEnum {
    /**
     * Inglês ({@link language.EnglishLanguage}).
     */
    ENGLISH,
    /**
     * Português ({@link language.PortugueseLanguage}).
     */
    PORTUGUESE;

    /**
     * Retorna o idioma padrão, que já vem selecionado na tela de seleção de idioma.
     *
     * @return {@link #ENGLISH}
     */
    public static LanguageEnum from() { return ENGLISH; }
    /**
     * Converte um texto no idioma correspondente, ignorando espaços nas pontas e diferença
     * entre maiúsculas e minúsculas.
     *
     * @param mode nome do idioma
     * @return o idioma correspondente
     * @throws IllegalArgumentException se {@code mode} não corresponder a nenhum idioma
     */
    public static LanguageEnum from(String mode) {
        try {
            return valueOf(mode.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                "Language must be english or portuguese: " + mode,
                exception
            );
        }
    }
}
