package inputs;

import enums.InputsEnum;
import utils.IFactory;

/**
 * Fábrica de entradas: cria a implementação de {@link IInputs} correspondente ao tipo pedido.
 * É usada pelo {@link game.MainGame}, que assim não depende de nenhuma entrada concreta.
 */
public class InputFactory implements IFactory<IInputs, InputsEnum> {
    
    /**
     * Cria a entrada do tipo informado.
     *
     * @param mode tipo de entrada desejado
     * @return a entrada criada (por exemplo, {@link KeyboardInput} para {@link enums.InputsEnum#KEYBOARD})
     */
    @Override
    public IInputs create(InputsEnum mode) {
        return switch (mode) {
            case KEYBOARD -> new KeyboardInput();
        };
    }
    
}
