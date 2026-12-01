package com.logicmaze.educativo.model

/** Motor puro, sem dependências de Android ou Compose. */
object GameRules {
    private fun checkpoint(s: EstadoJogo) = Snapshot(s.nodeId, s.orientation, s.trail, s.completed)

    private fun advance(s: EstadoJogo, id: String, orientation: Direction, msg: String): EstadoJogo {
        val destination = s.maze.node(id)
        val isWin = destination.isExit && (s.maze.requiredExitOrientation == null || s.maze.requiredExitOrientation == orientation)
        val note = when {
            isWin -> "Labirinto concluído! Muito bem."
            destination.isExit -> "A saída exige orientação ${s.maze.requiredExitOrientation}. Replaneje o percurso."
            else -> msg
        }
        return s.copy(nodeId = id, orientation = orientation,
            trail = s.trail + TrailStep(id, orientation, destination.face),
            history = s.history + checkpoint(s), completed = isWin, message = note)
    }

    fun mover(estado: EstadoJogo, direcao: Direction): EstadoJogo {
        if (estado.completed) return estado
        if (direcao != estado.orientation) {
            return estado.copy(message = "Gire o jogador para a direção desejada antes de avançar.")
        }
        val passage = estado.maze.passages.firstOrNull {
            (it.from == estado.nodeId && it.direction == direcao) ||
                    (it.bidirectional && it.to == estado.nodeId && it.direction.opposite() == direcao)
        } ?: return estado.copy(message = "Não existe caminho nessa direção.")
        val target = if (passage.from == estado.nodeId) passage.to else passage.from
        if (estado.maze.node(target).face != estado.node.face) return estado.copy(message = "Vire a carta para chegar à outra face.")
        val required = passage.doorOrientation
        if (required != null && required != estado.orientation) {
            return estado.copy(message = "Porta fechada. Orientação necessária: $required.")
        }
        return advance(estado, target, estado.orientation, "Caminho percorrido. Qual é o próximo passo?")
    }

    fun girar(s: EstadoJogo): EstadoJogo {
        if (s.completed) return s
        val next = when (s.orientation) {
            Direction.UP -> Direction.RIGHT
            Direction.RIGHT -> Direction.DOWN
            Direction.DOWN -> Direction.LEFT
            Direction.LEFT -> Direction.UP
        }
        return advance(s, s.nodeId, next, "Jogador girado. Observe a direção e as portas!")
    }

    fun virar(s: EstadoJogo): EstadoJogo {
        if (s.completed) return s
        val target = s.node.flipTo ?: return s.copy(message = "Procure o símbolo ⇄ para virar a carta.")
        require(s.maze.node(target).face != s.node.face) { "O destino da virada deve estar na outra face." }
        return advance(s, target, s.orientation, "Outra face! A posição lógica foi preservada.")
    }

    fun desfazer(s: EstadoJogo): EstadoJogo {
        val old = s.history.lastOrNull() ?: return s.copy(message = "Ainda não há movimento para desfazer.")
        return s.copy(nodeId = old.nodeId, orientation = old.orientation,
            trail = old.trail, completed = old.completed, history = s.history.dropLast(1),
            message = "Última ação desfeita. Teste outra hipótese.")
    }
}

fun mover(estado: EstadoJogo, direcao: Direction): EstadoJogo = GameRules.mover(estado, direcao)
