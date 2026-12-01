package com.logicmaze.educativo.data

import android.content.Context
import com.logicmaze.educativo.model.Maze
import kotlinx.serialization.json.Json

class MazeRepository(private val context: Context) {
    private val parser = Json { ignoreUnknownKeys = false }
    val all: List<Maze> by lazy {
        (1..12).map { id ->
            val source = context.assets.open("mazes/maze_%02d.json".format(id))
                .bufferedReader().use { it.readText() }
            parser.decodeFromString<Maze>(source)
        }
    }
}
