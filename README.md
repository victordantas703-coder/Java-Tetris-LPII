# Java-Tetris-LPII

Tetris produzido em Java e se utiliza dos conceitos de POO vistos na disciplina de Linguagem de Programação II.

Conta com uso de classe abstrata, encapsulamento, testes unitários, tratamentos de excessões, factories, GUI e comunicação entre classes por interfaces, sendo `ILanguage` implementada por duas classes e utilizadas de maneira polimórfica.

Usando esse padrão de projeto, extensões futuras serão mais fáceis de serem implementadas, há menos dívida técnica e é possível fazer testes e avaliações de algoritmos em pequenas porções do projeto.

Versão do JDK utilizada: `26.0.2.1`

## Compilar

```bash
# na pasta do projeto
javac -encoding UTF-8 -sourcepath src -d bin src/game/MainGame.java

# gerar o .jar
jar cfe Tetris.jar game.MainGame -C bin .
```

## Executar

### Executar sem .jar

```bash
java -cp bin game.MainGame
```

```bash
# usando testes unitários
java -ea -cp bin game.MainGame
```

### Executar com .jar

Duplo clique em `Tetris.jar` ou

```bash
java -jar Tetris.jar
```
```bash
# usando testes unitários
java -ea -jar Tetris.jar
```

## Gerar javadoc

## Controles

| Tecla | Ação |
| --- | --- |
| ← / → | mover |
| ↓ | queda rápida |
| Enter | start / pause |
| Z | girar no sentido horário |
| X | girar no sentido anti-horário |
