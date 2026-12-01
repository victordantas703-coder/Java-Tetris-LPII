# Diagrama de Classes

```mermaid

classDiagram

namespace game {
    class MainGame {
        -renderer: IRenderer
        -inputs: IInputs
        -languageFactory: LanguageFactory
        -language: ILanguage
        -selectedLanguage: LanguageEnum
        -state: GameStateEnum
        -testReport: List~String~
        -board: Board
        -score: Score
        -level: Level
        -lines: Lines
        -nextShape: NextShape
        -currentShape: Shape
        -stateTimerMs: long
        -fallTimerMs: long
        -autoShiftCommand: CommandsEnum
        -autoShiftTimerMs: long
        -downRequiresRelease: boolean
        -lastFrameNanos: long
        +main$(args: String[]) void
        +MainGame(renderer: IRenderer)
        +MainGame()
        +run(): void
        -onFrame(): void
        +update(deltaMs: long): void
        -render(): void
        +handleCommand(command: CommandsEnum): void
        -handleLanguageSelectCommand(command: CommandsEnum): void
        -handlePlayingCommand(command: CommandsEnum): void
        +startNewGame(): void
        +spawnShape(): void
        -updatePlaying(deltaMs: long): void
        -isSoftDropHeld(): boolean
        -applyAutoShift(deltaMs: long): void
        -tryShift(command: CommandsEnum): void
        -tryRotate(command: CommandsEnum): void
        -opposite$(command: CommandsEnum): CommandsEnum
        -moveDown(softDrop: boolean): boolean
        -lockCurrentShape(): void
        -finishLineClear(): void
        -gameOver(): void
        +getState(): GameStateEnum
        +getBoard(): Board
        +getScore(): Score
        +getLevel(): Level
        +getLines(): Lines
        +getCurrentShape(): Shape
        +setCurrentShape(shape: Shape): void
    }
}

namespace world {
    class Board {
        -cells: Block[][]
        -markedRows: boolean[]
        +isInside(column: int, row: int): boolean
        +getBlock(column: int, row: int): Block
        +setBlock(column: int, row: int, block: Block): void
        +isFree(column: int, row: int): boolean
        +canPlace(shape: Shape): boolean
        +lock(shape: Shape): void
        +isRowComplete(row: int): boolean
        +markCompletedRows(): int
        +isRowMarked(row: int): boolean
        +removeMarkedRows(): int
        +clear(): void
    }

    class Score {
        -currentScore: int
        +getCurrentScore(): int
        +hasReachedMax(): boolean
        +setCurrentScore(value: int): void
        -increaseScoreGuard(): void
        +increaseScoreByLines(level: Level, completedLines: int): void
        +increaseScoreBySoftDrop(skippedLinesQuantity: int): void
    }

    class Level {
        -currentLevel: int
        +getCurrentLevel(): int
        +setCurrentLevel(value: int): void
        +getFallDelayMs(): int
        -increaseLevelGuard(): void
        +increaseLevel(): Boolean
    }

    class NextShape {
        -shape: Shape
        +getShape(): Shape
        +take(): Shape
    }

    class Lines {
        -currentLines: int
        +getCurrentLines(): int
        +setCurrentLines(value: int): void
        -increaseLinesGuard(completedLines: int): void
        +increaseLines(completedLines: int): void
    }
}

namespace gameobject {
    class GameObject {
        -x: int
        -y: int
        +getX(): int
        +getY(): int
        +setPosition(x: int, y: int): void
        +isAt(x: int, y: int): boolean
    }

    class Block {
        +blockColor: Color
        +Block(blockColor: Color)
        +getBlockColor(): Color
    }

    class Shape {
        <<abstract>>
        -blocks: Block[]
        -rotationStates: int[][][]
        -rotationIndex: int
        #Shape(blockColor: Color, spawnOffsets: int[][], rotationStatesQuantity: int)
        -rotateClockwise$(offsets: int[][]): int[][]
        +getBlocks(): Block[]
        +setPosition(x: int, y: int): void
        +move(deltaColumns: int, deltaRows: int): void
        +updateBlocksPosition(command: CommandsEnum): void
        +updateFall(): void
        -rotate(step: int): void
        -refreshBlocksPosition(): void
    }

    class ShapeFactory {
        +generateShape$(): Shape
    }

    class Shape_LE {
        +Shape_LE()
    }

    class Shape_LD {
        +Shape_LD()
    }

    class Shape_ZE {
        +Shape_ZE()
    }

    class Shape_ZD {
        +Shape_ZD()
    }

    class Shape_Bar {
        +Shape_Bar()
    }

    class Shape_T {
        +Shape_T()
    }

    class Shape_Square {
        +Shape_Square()
    }
}

namespace inputs {
    class IInputs {
        <<interface>>
        +bindInput(eventSource: Component): void
        +pollCommand(): CommandsEnum
        +isHeld(command: CommandsEnum): boolean
    }

    class KeyboardInput {
        -keyMap: Map~Integer, CommandsEnum~
        -held: Map~CommandsEnum, Boolean~
        -releasedAt: Map~CommandsEnum, Long~
        -pressed: Queue~CommandsEnum~
        +KeyboardInput()
        +bindInput(eventSource: Component): void
        +pollCommand(): CommandsEnum
        +isHeld(command: CommandsEnum): boolean
        +keyPressed(event: KeyEvent): void
        +keyReleased(event: KeyEvent): void
    }

    class InputFactory {
        +create(mode: InputsEnum): IInputs
    }
}

namespace ui {
    class IRenderer {
        <<interface>>
        +open(frameCallback: Runnable): void
        +close(): void
        +getEventSource(): Component
        +showTestReport(messages: List~String~): void
        +showLanguageSelect(selectedLanguage: LanguageEnum): void
        +showMenu(language: ILanguage): void
        +showGame(board: Board, currentShape: Shape, nextShape: NextShape, score: Score, level: Level, lines: Lines, language: ILanguage): void
        +showPause(language: ILanguage, score: Score, level: Level, lines: Lines): void
        +showGameOver(language: ILanguage, score: Score): void
    }

    class GUIRenderer {
        -panel: JPanel
        -frame: JFrame
        -frameTimer: Timer
        -scene: Consumer~Graphics2D~
        +GUIRenderer()
        +open(frameCallback: Runnable): void
        +close(): void
        +getEventSource(): Component
        +showTestReport(messages: List~String~): void
        +showLanguageSelect(selectedLanguage: LanguageEnum): void
        +showMenu(language: ILanguage): void
        +showGame(board: Board, currentShape: Shape, nextShape: NextShape, score: Score, level: Level, lines: Lines, language: ILanguage): void
        +showPause(language: ILanguage, score: Score, level: Level, lines: Lines): void
        +showGameOver(language: ILanguage, score: Score): void
        -setScene(newScene: Consumer~Graphics2D~): void
        -drawBackground(g: Graphics2D): void
        -drawBoardFrame(g: Graphics2D): void
        -drawBoard(g: Graphics2D, board: Board): void
        -drawShape(g: Graphics2D, shape: Shape): void
        -dropDistance(board: Board, shape: Shape): int
        -canMoveDown(board: Board, shape: Shape, distance: int): boolean
        -drawBlock(g: Graphics2D, column: int, row: int, color: Color): void
        -drawBlockAtPixel(g: Graphics2D, x: int, y: int, color: Color): void
        -drawNextBox(g: Graphics2D, language: ILanguage, nextShape: Shape): void
        -drawStats(g: Graphics2D, language: ILanguage, score: Score, level: Level, lines: Lines): void
        -drawStat(g: Graphics2D, y: int, label: String, value: String): void
        -pixelText(g: Graphics2D, text: String, x: int, y: int, scale: int, color: Color): void
        -pixelCentered(g: Graphics2D, text: String, centerX: int, y: int, scale: int, color: Color): void
        -pixelText3D(g: Graphics2D, text: String, x: int, y: int, scale: int, color: Color, depth: int): void
        -drawGhost(g: Graphics2D, board: Board, shape: Shape): void
        -drawButton(g: Graphics2D, x: int, y: int, width: int, height: int, text: String, selected: boolean): void
        -drawPauseIcon(g: Graphics2D, centerX: int, centerY: int): void
        -drawColorfulTitle(g: Graphics2D, title: String, centerX: int, y: int, scale: int): void
        -drawBox(g: Graphics2D, x: int, y: int, width: int, height: int): void
        -fit(text: String, metrics: FontMetrics, maxWidth: int): String
        -formatScore(score: Score): String
        -isBlinkOn(): boolean
    }

    class PixelFont {
        -PixelFont()
        -def$(c: char, rows: String): void
        +width$(text: String, scale: int): int
        +draw$(g: Graphics2D, text: String, x: int, y: int, scale: int, color: Color): void
        +drawCentered$(g: Graphics2D, text: String, centerX: int, y: int, scale: int, color: Color): void
        -drawGlyph$(g: Graphics2D, rows: String[], x: int, y: int, scale: int): void
        -drawMark$(g: Graphics2D, mark: char, x: int, y: int, scale: int): void
    }
}

namespace language {
    class ILanguage {
        <<interface>>
        +getTitleText(): String
        +getPressStartText(): String
        +getControlsTexts(): String[]
        +getNextText(): String
        +getScoreText(): String
        +getLevelText(): String
        +getLinesText(): String
        +getPauseText(): String
        +getGameOverText(): String
        +getFinalScoreText(): String
    }

    class EnglishLanguage {
        +getTitleText(): String
        +getPressStartText(): String
        +getControlsTexts(): String[]
        +getNextText(): String
        +getScoreText(): String
        +getLevelText(): String
        +getLinesText(): String
        +getPauseText(): String
        +getGameOverText(): String
        +getFinalScoreText(): String
    }

    class PortugueseLanguage {
        +getTitleText(): String
        +getPressStartText(): String
        +getControlsTexts(): String[]
        +getNextText(): String
        +getScoreText(): String
        +getLevelText(): String
        +getLinesText(): String
        +getPauseText(): String
        +getGameOverText(): String
        +getFinalScoreText(): String
    }

    class LanguageFactory {
        +create(idiom: LanguageEnum): ILanguage
    }
}

namespace utils {
    class IFactory~E,K~ {
        <<interface>>
        +create(key: K): E
    }
}

namespace enums {
    class CommandsEnum {
        <<enum>>
        LEFT
        RIGHT
        DOWN
        START
        ROTATE_CLOCKWISE
        ROTATE_COUNTERCLOCKWISE
    }

    class LanguageEnum {
        <<enum>>
        ENGLISH
        PORTUGUESE
        -displayName: String
        -LanguageEnum(displayName: String)
        +getDisplayName(): String
        +from$(): LanguageEnum
        +from$(mode: String): LanguageEnum
    }

    class InputsEnum {
        <<enum>>
        KEYBOARD
        +from$(): InputsEnum
        +from$(mode: String): InputsEnum
    }

    class GameStateEnum {
        <<enum>>
        UNIT_TESTS
        LANGUAGE_SELECT
        GAME_MENU
        GAME_PLAYING
        LINE_CLEAR
        GAME_PAUSED
        GAME_OVER
    }
}

namespace exception {
    class InvalidLevelException {
        +InvalidLevelException(message: String)
    }

    class InvalidLinesException {
        +InvalidLinesException(message: String)
    }

    class InvalidScoreException {
        +InvalidScoreException(message: String)
    }
}

namespace tests {
    class MainGameTest {
        +assertsEnabled$(): boolean
        +runAll$(): List~String~
        -run$(report: List~String~, name: String, test: Runnable): void
        +lineDisappearsWhenCompletedTest$(): void
        +levelIncreasesAfterTenLinesTest$(): void
        +softDropGivesOnePointTest$(): void
        +shapeStopsAtWallTest$(): void
        +rotationBothDirectionsTest$(): void
        +rotationBlockedByWallTest$(): void
        +gameOverAtMaxScoreTest$(): void
        -newGame$(): MainGame
        -prepareSingleLineClear$(game: MainGame): void
        -fillRowExcept$(board: Board, row: int, gapFirstColumn: int, gapLastColumn: int): void
        -dropCurrentShape$(game: MainGame): void
        -finishLineClear$(game: MainGame): void
        -positionsOf$(shape: Shape): int[][]
    }

    class LevelTest {
        +increaseLevelTest$(): void
    }

    class LinesTest {
        +increaseLinesTest$(): void
    }

    class ScoreTest {
        +increaseScoreByLinesTest$(): void
        +increaseScoreBySoftDropTest$(): void
    }
}

%% Relacionamentos

MainGame ..> MainGameTest : executa testes
MainGameTest ..> MainGame
MainGameTest ..> LevelTest
MainGameTest ..> LinesTest
MainGameTest ..> ScoreTest

MainGame ..> InputFactory : cria entrada
MainGame *-- LanguageFactory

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
MainGame ..> CommandsEnum
MainGame ..> LanguageEnum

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

IFactory~E,K~ <|.. InputFactory
IFactory~E,K~ <|.. LanguageFactory

InputFactory ..> IInputs
InputFactory ..> InputsEnum
InputFactory ..> KeyboardInput

LanguageFactory ..> ILanguage
LanguageFactory ..> LanguageEnum
LanguageFactory ..> EnglishLanguage
LanguageFactory ..> PortugueseLanguage

Board *-- Block : matriz 20x10
Shape *-- Block : quatro blocos
Shape ..> CommandsEnum

Shape <|-- Shape_LE
Shape <|-- Shape_LD
Shape <|-- Shape_ZE
Shape <|-- Shape_ZD
Shape <|-- Shape_Bar
Shape <|-- Shape_T
Shape <|-- Shape_Square

NextShape *-- Shape
NextShape ..> ShapeFactory

ShapeFactory ..> Shape
ShapeFactory ..> Shape_LE
ShapeFactory ..> Shape_LD
ShapeFactory ..> Shape_ZE
ShapeFactory ..> Shape_ZD
ShapeFactory ..> Shape_Bar
ShapeFactory ..> Shape_T
ShapeFactory ..> Shape_Square

Level ..> InvalidLevelException
Lines ..> InvalidLinesException
Score ..> InvalidScoreException

GUIRenderer ..> PixelFont
GUIRenderer ..> Board
GUIRenderer ..> Shape
GUIRenderer ..> NextShape
GUIRenderer ..> Score
GUIRenderer ..> Level
GUIRenderer ..> Lines
GUIRenderer ..> ILanguage
GUIRenderer ..> LanguageEnum

```
