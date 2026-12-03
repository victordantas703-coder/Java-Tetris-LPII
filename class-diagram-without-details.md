# Diagrama de Classes (sem detalhamento)

```mermaid
classDiagram

namespace game {
    class MainGame
}

namespace world {
    class Board
    class Score
    class Level
    class NextShape
    class Lines
}

namespace gameobject {
    class GameObject
    class Block
    class ShapeFactory
    class Shape {
        <<abstract>>
    }
    class Shape_LE
    class Shape_LD
    class Shape_ZE
    class Shape_ZD
    class Shape_Bar
    class Shape_T
    class Shape_Square
}

namespace inputs {
    class IInputs {
        <<interface>>
    }
    class KeyboardInput
    class InputFactory
}

namespace ui {
    class IRenderer {
        <<interface>>
    }
    class PixelFont
    class GUIRenderer
}

namespace language {
    class ILanguage {
        <<interface>>
    }
    class EnglishLanguage
    class PortugueseLanguage
    class LanguageFactory
}

namespace utils {
    class IFactory~E,K~ {
        <<interface>>
    }
}

namespace enums {
    class CommandsEnum {
        <<enum>>
    }
    class LanguageEnum {
        <<enum>>
    }
    class InputsEnum {
        <<enum>>
    }
    class GameStateEnum {
        <<enum>>
    }
}

namespace exception {
    class InvalidLevelException
    class InvalidLinesException
    class InvalidScoreException
}

namespace tests {
    class MainGameTest
    class LevelTest
    class LinesTest
    class ScoreTest
}

    MainGame ..> MainGameTest
    MainGameTest ..> MainGame
    MainGameTest ..> LevelTest
    MainGameTest ..> LinesTest
    MainGameTest ..> ScoreTest

    MainGame ..> InputFactory
    MainGame ..> LanguageFactory

    MainGame o-- Board
    MainGame o-- Shape : peça em jogo
    MainGame o-- Score
    MainGame o-- Level
    MainGame o-- Lines
    MainGame o-- NextShape
    MainGame --> IInputs
    MainGame --> IRenderer
    MainGame --> ILanguage
    MainGame --> GameStateEnum

    GameObject <|-- Block
    GameObject <|-- Shape

    IInputs <|.. KeyboardInput
    IInputs ..> CommandsEnum
    IRenderer <|.. GUIRenderer
    ILanguage <|.. EnglishLanguage
    ILanguage <|.. PortugueseLanguage

    IRenderer ..> Board
    IRenderer ..> Shape
    IRenderer ..> NextShape
    IRenderer ..> Score
    IRenderer ..> Level
    IRenderer ..> Lines
    IRenderer ..> ILanguage
    IRenderer ..> LanguageEnum

    IFactory <|.. InputFactory
    IFactory <|.. LanguageFactory

    LanguageFactory *-- ILanguage
    LanguageFactory ..> LanguageEnum

    InputFactory *-- IInputs
    InputFactory ..> InputsEnum

    Board *-- Block : matriz 20x10
    Shape *-- Block
    Shape ..> CommandsEnum
    Shape <|-- Shape_LE
    Shape <|-- Shape_LD
    Shape <|-- Shape_ZE
    Shape <|-- Shape_ZD
    Shape <|-- Shape_Bar
    Shape <|-- Shape_T
    Shape <|-- Shape_Square
    NextShape --> ShapeFactory
    ShapeFactory *-- Shape

    Level --> InvalidLevelException
    Lines --> InvalidLinesException
    Score --> InvalidScoreException

    GUIRenderer ..> PixelFont
```
