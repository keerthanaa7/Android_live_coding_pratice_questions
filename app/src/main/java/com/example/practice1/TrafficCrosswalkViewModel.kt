package com.example.practice1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class VehicleLight { RED, RED_YELLOW, GREEN, YELLOW }
enum class PedestrianSignal { WALK, FLASHING_STOP, STOP }
enum class CrosswalkRequest { IDLE, REQUESTED, ACTIVE }

data class IntersectionUiState(
    val vehicleLight: VehicleLight = VehicleLight.RED,
    val pedestrianSignal: PedestrianSignal = PedestrianSignal.WALK,
    val crosswalkRequest: CrosswalkRequest = CrosswalkRequest.IDLE,
    val timerSeconds: Int = 10,
    val statusMessage: String = "Pedestrians Crossing. Cars Stopped."
)

class TrafficCrosswalkViewModel : ViewModel() {

    // StateFlow 1: Core Intersection Signal State
    private val _intersectionState = MutableStateFlow(IntersectionUiState())
    val intersectionState: StateFlow<IntersectionUiState> = _intersectionState.asStateFlow()

    // StateFlow 2: Pedestrian Button Queue / Request State
    private val _pedestrianQueue = MutableStateFlow(false)
    val pedestrianQueue: StateFlow<Boolean> = _pedestrianQueue.asStateFlow()

    // Atomic State Transitions using .update { }
    fun advanceTrafficCycle() {
        _intersectionState.update { current ->
            when (current.vehicleLight) {
                VehicleLight.RED -> {
                    current.copy(
                        vehicleLight = VehicleLight.GREEN,
                        pedestrianSignal = PedestrianSignal.STOP,
                        crosswalkRequest = CrosswalkRequest.IDLE,
                        timerSeconds = 15,
                        statusMessage = "Cars GO. Pedestrians DO NOT WALK."
                    )
                }
                VehicleLight.GREEN -> {
                    current.copy(
                        vehicleLight = VehicleLight.YELLOW,
                        pedestrianSignal = PedestrianSignal.STOP,
                        timerSeconds = 3,
                        statusMessage = "Cars SLOW DOWN."
                    )
                }
                VehicleLight.YELLOW -> {
                    current.copy(
                        vehicleLight = VehicleLight.RED,
                        pedestrianSignal = PedestrianSignal.WALK,
                        timerSeconds = 10,
                        statusMessage = "Cars STOP. Pedestrians WALK."
                    )
                }
                VehicleLight.RED_YELLOW -> {
                    current.copy(
                        vehicleLight = VehicleLight.GREEN,
                        pedestrianSignal = PedestrianSignal.STOP,
                        timerSeconds = 15,
                        statusMessage = "Cars GO."
                    )
                }
            }
        }
    }

    fun pressPedestrianButton() {
        _pedestrianQueue.update { true }
        _intersectionState.update { current ->
            if (current.vehicleLight == VehicleLight.GREEN) {
                current.copy(
                    crosswalkRequest = CrosswalkRequest.REQUESTED,
                    statusMessage = "Walk requested. Will change after green cycle."
                )
            } else {
                current.copy(
                    crosswalkRequest = CrosswalkRequest.ACTIVE,
                    statusMessage = "Pedestrian crossing currently active."
                )
            }
        }
    }
}
