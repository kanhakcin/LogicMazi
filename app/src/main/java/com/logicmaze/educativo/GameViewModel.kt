package com.logicmaze.educativo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.logicmaze.educativo.data.MazeRepository
import com.logicmaze.educativo.data.ProgressRepository
import com.logicmaze.educativo.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val mazes = MazeRepository(application).all
    private val progress = ProgressRepository(application)
    private val _game = MutableStateFlow<EstadoJogo?>(null)
    val game: StateFlow<EstadoJogo?> = _game.asStateFlow()
    private val _completed = MutableStateFlow<Set<Int>>(emptySet())
    val completed: StateFlow<Set<Int>> = _completed.asStateFlow()
    val levels: List<Maze> get() = mazes

    init { viewModelScope.launch { progress.completed.collect { _completed.value = it } } }
    fun unlocked(id: Int): Boolean = id <= 4 || (id <= 8 && (1..4).all { it in _completed.value }) ||
        (id <= 12 && (1..8).all { it in _completed.value })
    fun open(id: Int) { if (unlocked(id)) _game.value = EstadoJogo(mazes.first { it.id == id }) }
    fun close() { _game.value = null }
    fun move(dir: Direction) = change { GameRules.mover(it, dir) }
    fun rotate() = change { GameRules.girar(it) }
    fun flip() = change { GameRules.virar(it) }
    fun undo() = change { GameRules.desfazer(it) }
    fun restart() { _game.value?.let { _game.value = EstadoJogo(it.maze) } }
    fun clearProgress() { viewModelScope.launch { progress.clear(); close() } }
    private fun change(action: (EstadoJogo) -> EstadoJogo) {
        val previous = _game.value ?: return
        val updated = action(previous)
        _game.value = updated
        if (!previous.completed && updated.completed) viewModelScope.launch { progress.finish(updated.maze.id) }
    }
}
