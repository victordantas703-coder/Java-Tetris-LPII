# Diagrama de Sequência

```mermaid
sequenceDiagram
    actor Jogador
    participant GUI as GUIRenderer
    participant Entrada as KeyboardInput
    participant Jogo as MainGame
    participant Proxima as NextShape
    participant Fabrica as ShapeFactory
    participant Tabuleiro as Board

    Note over Jogo,GUI: Inicialização do jogo
    Jogo->>GUI: open(onFrame)
    Jogo->>Entrada: bindInput(eventSource)

    Note over Jogador,Jogo: Jogador está no menu principal
    Jogador->>GUI: Pressiona Enter
    GUI->>Entrada: keyPressed(event)
    Entrada->>Entrada: Converte tecla em comando

    loop Ciclo de atualização do jogo
        GUI->>Jogo: onFrame() / update(deltaMs)
        Jogo->>Entrada: pollCommand()
        Entrada-->>Jogo: START

        Jogo->>Jogo: startNewGame()
        Jogo->>Proxima: take()
        Proxima->>Fabrica: generateShape()
        Fabrica-->>Proxima: Nova peça
        Proxima-->>Jogo: Peça atual

        Jogo->>Tabuleiro: canPlace(peca)
        Tabuleiro-->>Jogo: Resultado da validação

        alt Peça não pode ser posicionada
            Jogo->>Jogo: gameOver()
        else Peça pode ser posicionada
            loop Durante a partida
                Jogador->>GUI: Pressiona tecla
                GUI->>Entrada: keyPressed(event)
                Entrada->>Entrada: Enfileira comando

                GUI->>Jogo: update(deltaMs)
                Jogo->>Entrada: pollCommand()
                Entrada-->>Jogo: Comando do jogador

                alt Movimento ou rotação
                    Jogo->>Tabuleiro: canPlace(peca modificada)
                    Tabuleiro-->>Jogo: Resultado
                    opt Movimento inválido
                        Jogo->>Jogo: Desfaz movimento
                    end
                else Queda da peça
                    Jogo->>Tabuleiro: canPlace(abaixo)
                    Tabuleiro-->>Jogo: Resultado
                    opt Peça não pode descer
                        Jogo->>Tabuleiro: lock(peca)
                        Jogo->>Tabuleiro: markCompletedRows()
                        alt Existem linhas completas
                            Jogo->>Jogo: Entra em LINE_CLEAR
                            Note over Jogo,Tabuleiro: Aguarda o efeito visual
                            Jogo->>Tabuleiro: removeMarkedRows()
                            Jogo->>Jogo: Atualiza pontuação, linhas e nível
                        end
                        Jogo->>Proxima: take()
                        Proxima->>Fabrica: generateShape()
                        Fabrica-->>Proxima: Nova peça
                        Proxima-->>Jogo: Próxima peça
                    end
                else Pausar
                    Jogo->>Jogo: Altera estado para GAME_PAUSED
                end

                Jogo->>GUI: Exibe estado atual
            end
        end
    end

    opt Fim da partida
        Jogo->>GUI: showGameOver()
        GUI-->>Jogador: Exibe pontuação final
    end
```
