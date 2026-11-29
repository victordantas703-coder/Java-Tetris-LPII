package language;

import enums.LanguageEnum;
import utils.IFactory;

/**
 * Fábrica de idiomas: cria a implementação de {@link ILanguage} correspondente ao idioma
 * escolhido. É usada pelo {@link game.MainGame} depois da tela de seleção de idioma.
 */
public class LanguageFactory implements IFactory<ILanguage, LanguageEnum> {
    
    /**
     * Cria os textos do idioma informado.
     *
     * @param idiom idioma desejado
     * @return {@link EnglishLanguage} ou {@link PortugueseLanguage}, conforme o idioma
     */
    @Override 
    public ILanguage create(LanguageEnum idiom){
        return switch (idiom) {
            case ENGLISH -> new EnglishLanguage();
            case PORTUGUESE -> new PortugueseLanguage();
        };
    }
    
}
