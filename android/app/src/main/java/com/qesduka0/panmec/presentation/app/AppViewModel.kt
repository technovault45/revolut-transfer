package com.qesduka0.panmec.presentation.app

import androidx.lifecycle.ViewModel
import com.qesduka0.panmec.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val stack = mutableListOf<Screen>()

    private var attempts = 0

    private val current = MutableStateFlow<Screen>(Screen.Splash)

    val screen: StateFlow<Screen> = current.asStateFlow()

    fun push(target: Screen) {
        val previous = current.value
        if (previous !is Screen.Splash) stack.add(previous)
        current.value = target
    }

    fun replace(target: Screen) {
        current.value = target
    }

    fun back(): Boolean {
        if (stack.isEmpty()) return false
        current.value = stack.removeAt(stack.size - 1)
        return true
    }

    fun startGame(level: Int, fromMenu: Boolean) {
        attempts++
        val target = Screen.Game(level, attempts)
        if (fromMenu) push(target) else replace(target)
    }

    fun toMenu() {
        stack.clear()
        current.value = Screen.Menu
    }
}
