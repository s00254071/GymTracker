package ie.atu.gymtracker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import java.io.File

// ---------- CAMERA ----------

@Composable
fun CameraScreen(navController: NavController, vm: GymViewModel, id: Int) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val workouts by vm.workouts.collectAsState()
    val item = workouts.find { it.workout.id == id }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    // ask for the camera straight away when the screen opens
    LaunchedEffect(Unit) {
        if (!hasPermission) {
            askPermission.launch(Manifest.permission.CAMERA)
        }
    }

    var error by remember { mutableStateOf("") }

    // used to take the photo, made once and kept for the whole screen
    val imageCapture = remember { ImageCapture.Builder().build() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Progress Photo", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (hasPermission) {
            // PreviewView is an old style android view so it goes inside AndroidView
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    startCamera(ctx, lifecycleOwner, previewView, imageCapture) {
                        error = "No camera found on this device"
                    }
                    previewView
                },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        } else {
            Column(modifier = Modifier.weight(1f)) {
                Text("The app needs the camera to take a progress photo.")
                Text("If it doesn't ask again, turn on Camera for this app in your phone settings.")
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { askPermission.launch(Manifest.permission.CAMERA) }) {
                    Text("Allow Camera")
                }
            }
        }

        if (error != "") {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Button(
            enabled = hasPermission && item != null,
            onClick = {
                val file = File(context.filesDir, "workout_${id}_${System.currentTimeMillis()}.jpg")
                val options = ImageCapture.OutputFileOptions.Builder(file).build()

                imageCapture.takePicture(
                    options,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                            if (item != null) {
                                vm.setPhoto(item.workout, file.absolutePath)
                            }
                            navController.popBackStack()
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e("Camera", "Photo failed", exception)
                            error = "Couldn't take the photo, try again"
                        }
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Take Photo")
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}

// connects the camera to the preview and the photo taker
// it's tied to the lifecycle so the camera turns off by itself when you leave the screen
fun startCamera(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    imageCapture: ImageCapture,
    onNoCamera: () -> Unit
) {
    val providerFuture = ProcessCameraProvider.getInstance(context)

    providerFuture.addListener({
        val provider = providerFuture.get()
        val preview = Preview.Builder().build()
        preview.setSurfaceProvider(previewView.surfaceProvider)

        try {
            // use the back camera, or the front one if there's no back camera
            val camera = if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, camera, preview, imageCapture)
        } catch (e: Exception) {
            Log.e("Camera", "Couldn't start the camera", e)
            onNoCamera()
        }
    }, ContextCompat.getMainExecutor(context))
}
