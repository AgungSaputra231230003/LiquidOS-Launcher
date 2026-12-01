package com.liquidos.launcher.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

data class ParallaxState(
    /** Normalized tilt in [-1f, 1f] used for ±14dp parallax shift */
    val tilt: Offset = Offset.Zero,
    /** Normalized light center in [0f, 1f] for Liquid Glass specular highlight */
    val specularCenter: Offset = Offset(0.25f, 0.15f)
)

/**
 * Battery-friendly gyroscope parallax controller.
 * Uses TYPE_GAME_ROTATION_VECTOR at SENSOR_DELAY_UI with exponential low-pass filter (alpha = 0.15f)
 * and automatically unregisters on ON_PAUSE.
 */
@Composable
fun rememberGyroParallaxState(): State<ParallaxState> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = remember { mutableStateOf(ParallaxState()) }

    DisposableEffect(context, lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)

        var filteredX = 0f
        var filteredY = 0f
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                // orientation[2] = roll, orientation[1] = pitch
                val rawX = (orientation[2] / 0.6f).coerceIn(-1f, 1f)
                val rawY = (orientation[1] / 0.6f).coerceIn(-1f, 1f)

                filteredX += 0.15f * (rawX - filteredX)
                filteredY += 0.15f * (rawY - filteredY)

                state.value = ParallaxState(
                    tilt = Offset(filteredX, filteredY),
                    specularCenter = Offset(
                        x = (0.35f + filteredX * 0.35f).coerceIn(0.05f, 0.95f),
                        y = (0.20f + filteredY * 0.35f).coerceIn(0.05f, 0.95f)
                    )
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun register() {
            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        fun unregister() {
            sensorManager?.unregisterListener(listener)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> unregister()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            register()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
        }
    }

    return state
}
