package com.nova.companion.voice

import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicReference

/**
 * Explicit deterministic states for Phase 71 Voice Assistant Lifecycle.
 */
enum class VoiceLifecycleState {
    IDLE,
    LISTENING,
    PROCESSING,
    RESPONDING,
    INTERRUPTED,
    WAITING_FOR_INPUT,
    ERROR
}

data class VoiceStateTransition(
    val from: VoiceLifecycleState,
    val to: VoiceLifecycleState,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * VoiceStateMachine
 *
 * Deterministic, testable state machine governing voice interaction lifecycle.
 */
object VoiceStateMachine {

    private val currentState = AtomicReference(VoiceLifecycleState.IDLE)
    private val history = CopyOnWriteArrayList<VoiceStateTransition>()

    private val allowedTransitions: Map<VoiceLifecycleState, Set<VoiceLifecycleState>> = mapOf(
        VoiceLifecycleState.IDLE to setOf(
            VoiceLifecycleState.LISTENING,
            VoiceLifecycleState.RESPONDING,
            VoiceLifecycleState.ERROR
        ),
        VoiceLifecycleState.LISTENING to setOf(
            VoiceLifecycleState.PROCESSING,
            VoiceLifecycleState.IDLE,
            VoiceLifecycleState.ERROR
        ),
        VoiceLifecycleState.PROCESSING to setOf(
            VoiceLifecycleState.RESPONDING,
            VoiceLifecycleState.WAITING_FOR_INPUT,
            VoiceLifecycleState.IDLE,
            VoiceLifecycleState.ERROR
        ),
        VoiceLifecycleState.RESPONDING to setOf(
            VoiceLifecycleState.IDLE,
            VoiceLifecycleState.INTERRUPTED,
            VoiceLifecycleState.WAITING_FOR_INPUT,
            VoiceLifecycleState.ERROR
        ),
        VoiceLifecycleState.INTERRUPTED to setOf(
            VoiceLifecycleState.LISTENING,
            VoiceLifecycleState.IDLE,
            VoiceLifecycleState.ERROR
        ),
        VoiceLifecycleState.WAITING_FOR_INPUT to setOf(
            VoiceLifecycleState.LISTENING,
            VoiceLifecycleState.IDLE,
            VoiceLifecycleState.INTERRUPTED,
            VoiceLifecycleState.ERROR
        ),
        VoiceLifecycleState.ERROR to setOf(
            VoiceLifecycleState.IDLE,
            VoiceLifecycleState.LISTENING
        )
    )

    fun getState(): VoiceLifecycleState = currentState.get()

    fun canTransition(from: VoiceLifecycleState, to: VoiceLifecycleState): Boolean {
        if (from == to) return true
        return allowedTransitions[from]?.contains(to) == true
    }

    @Synchronized
    fun transitionTo(target: VoiceLifecycleState, reason: String = ""): Boolean {
        val from = currentState.get()
        if (!canTransition(from, target)) {
            return false
        }
        if (from != target) {
            currentState.set(target)
            history.add(VoiceStateTransition(from, target, reason))
            if (history.size > 100) {
                history.removeAt(0)
            }
        }
        return true
    }

    fun getHistory(): List<VoiceStateTransition> = history.toList()

    @Synchronized
    fun reset() {
        currentState.set(VoiceLifecycleState.IDLE)
        history.clear()
    }
}
