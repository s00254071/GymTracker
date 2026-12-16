package ie.atu.gymtracker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// ---------- SETTINGS ----------

@Composable
fun SettingsScreen(vm: GymViewModel, lux: Float) {
    val autoDark by vm.autoDark.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto dark mode", style = MaterialTheme.typography.titleMedium)
                        Text("Uses the light sensor. The app goes dark when the room is dark.")
                    }
                    Switch(checked = autoDark, onCheckedChange = { vm.changeAutoDark(it) })
                }
                Spacer(modifier = Modifier.height(8.dp))

                if (lux < 0) {
                    Text("Light sensor not available on this phone")
                } else {
                    Text("Light level now: ${lux.toInt()} lux")
                }
            }
        }
    }
}
