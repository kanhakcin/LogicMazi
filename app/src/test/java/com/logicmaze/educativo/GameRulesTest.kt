package com.logicmaze.educativo

import com.logicmaze.educativo.model.*
import org.junit.Assert.*
import org.junit.Test

class GameRulesTest {
    private fun testMaze(orientation: Direction = Direction.UP) = Maze(
        id = 1, title = "Teste", tier = "Iniciante", concept = "Condicional", start = "A",
        nodes = listOf(Node("A", 0, 0, canRotate = true), Node("B", 1, 0, isExit = true)),
        passages = listOf(Passage("A", "B", Direction.RIGHT, orientation))
    )
    @Test fun movimentoValido() {
        val result = mover(EstadoJogo(testMaze()), Direction.RIGHT)
        assertEquals("B", result.nodeId); assertTrue(result.completed)
    }
    @Test fun bloqueadoPelaOrientacao() {
        val result = mover(EstadoJogo(testMaze(Direction.RIGHT)), Direction.RIGHT)
        assertEquals("A", result.nodeId); assertFalse(result.completed)
        assertTrue(result.message.contains("seta aponta para cima"))
    }
    @Test fun giroDestravaPorta() {
        val maze = testMaze(Direction.RIGHT)
        val blocked = mover(EstadoJogo(maze), Direction.RIGHT)
        val rotated = GameRules.girar(blocked)
        val reached = mover(rotated, Direction.RIGHT)
        assertEquals(Direction.RIGHT, rotated.orientation)
        assertTrue(reached.completed)
    }
    @Test fun desfazerRestauraOrientacaoEPosicao() {
        val initial = EstadoJogo(testMaze())
        val next = GameRules.girar(initial)
        val undo = GameRules.desfazer(next)
        assertEquals(initial.nodeId, undo.nodeId)
        assertEquals(initial.orientation, undo.orientation)
        assertEquals(initial.trail, undo.trail)
    }
    @Test fun virarTrocaFace() {
        val maze = Maze(1, "Faces", "Inicial", "Faces", "A",
            nodes = listOf(Node("A",0,0,flipTo="B"),Node("B",0,0,Face.BACK,flipTo="A",isExit=true)),
            passages = emptyList())
        assertEquals(Face.BACK, GameRules.virar(EstadoJogo(maze)).node.face)
    }
}
