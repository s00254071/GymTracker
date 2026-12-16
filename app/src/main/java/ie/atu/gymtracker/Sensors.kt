package ie.atu.gymtracker

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

// ---------- LIGHT SENSOR ----------

// gives back the live light level in lux, or -1 if the phone has no light sensor
// used for auto dark mode
@Composable
fun rememberLightLevel(): Float {
    val context = LocalContext.current
    var lux by remember { mutableFloatStateOf(-1f) }

    // only listens while the app is open, stops when it goes to the background to save battery
    LifecycleResumeEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                lux = event.values[0]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (lightSensor != null) {
            sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onPauseOrDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return lux
}

// ---------- PROXIMITY SENSOR ----------

// calls onWave every time something comes close to the top of the phone, like your hand
// gives back false if the phone has no proximity sensor
@Composable
fun rememberProximityWave(onWave: () -> Unit): Boolean {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val proximity = remember { sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) }

    // makes sure the listener always calls the newest onWave
    val latestOnWave by rememberUpdatedState(onWave)

    LifecycleResumeEffect(Unit) {
        var wasNear = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // anything under the max range means something is close
                val near = event.values[0] < event.sensor.maximumRange
                // only count it once when the hand comes in, not the whole time it's there
                if (near && !wasNear) {
                    latestOnWave()
                }
                wasNear = near
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (proximity != null) {
            sensorManager.registerListener(listener, proximity, SensorManager.SENSOR_DELAY_UI)
        }

        onPauseOrDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return proximity != null
}
