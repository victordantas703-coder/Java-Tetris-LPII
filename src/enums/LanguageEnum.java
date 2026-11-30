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
    ENGLISH("English"),
    /**
     * Português ({@link language.PortugueseLanguage}).
     */
    PORTUGUESE("Português");

    /**
     * Nome do idioma em sua própria linguagem para exibição
     */
    private final String displayName;

    /**
     * Faz com que o idioma informe seu próprio nome traduzido em sua própria linguagem para exibição
     *
     * @param displayName nome do idioma em sua própria linguagem para exibição
     */
    LanguageEnum(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Retorna o nome do idioma em sua própria linguagem para exibição.
     *
     * @return {@link #displayName}
     */
    public String getDisplayName() { return displayName; }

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
