package com.logicmaze.educativo.model

import kotlinx.serialization.Serializable

@Serializable enum class Face { FRONT, BACK }
@Serializable enum class Direction { UP, RIGHT, DOWN, LEFT;
    fun opposite(): Direction = entries[(ordinal + 2) % 4]
}
@Serializable data class Node(
    val id: String, val x: Int, val y: Int, val face: Face = Face.FRONT,
    val canRotate: Boolean = false, val flipTo: String? = null,
    val isExit: Boolean = false
)
@Serializable data class Passage(
    val from: String, val to: String, val direction: Direction,
    val doorOrientation: Direction? = null, val bidirectional: Boolean = true
)
@Serializable data class Maze(
    val id: Int, val title: String, val tier: String, val concept: String,
    val start: String, val initialOrientation: Direction = Direction.UP,
    val requiredExitOrientation: Direction? = null,
    val nodes: List<Node>, val passages: List<Passage>
) {
    fun node(id: String): Node = nodes.first { it.id == id }
}
data class TrailStep(val nodeId: String, val orientation: Direction, val face: Face)
data class Snapshot(val nodeId: String, val orientation: Direction, val trail: List<TrailStep>, val completed: Boolean)
data class EstadoJogo(
    val maze: Maze, val nodeId: String = maze.start,
    val orientation: Direction = maze.initialOrientation,
    val trail: List<TrailStep> = listOf(TrailStep(maze.start, maze.initialOrientation, maze.node(maze.start).face)),
    val history: List<Snapshot> = emptyList(), val completed: Boolean = false,
    val message: String = "Explore as passagens. Aprenda jogando!"
) {
    val node: Node get() = maze.node(nodeId)
}
