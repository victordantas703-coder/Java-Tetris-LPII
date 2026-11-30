package utils;

/**
 * Contrato do padrão <i>Factory</i> usado no projeto: cria um objeto do tipo {@code E} a partir
 * de uma chave do tipo {@code K}.
 *
 * <p>Implementações: {@link inputs.InputFactory} e {@link language.LanguageFactory}. Quem usa a
 * fábrica conhece apenas a interface do produto, nunca a classe concreta.
 *
 * @param <E> tipo do objeto criado
 * @param <K> tipo da chave que escolhe qual objeto criar (normalmente um enum)
 */
public interface IFactory<E, K> {

    /**
     * Cria o objeto correspondente à chave.
     *
     * @param key chave que identifica qual objeto criar
     * @return o objeto criado
     */
    E create(K key);

}