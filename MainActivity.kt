
package com.andika.cctvpro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private lateinit var preview: PreviewView
    private lateinit var status: TextView

    private val permission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) startCamera()
            else status.text = "Izin kamera diperlukan"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 25, 20, 20)
            setBackgroundColor(0xFF101418.toInt())
        }

        val title = TextView(this).apply {
            text = "ANDIKA CCTV PRO"
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
        }

        status = TextView(this).apply {
            text = "CCTV SIAP"
            textSize = 16f
            setTextColor(0xFF00FF88.toInt())
        }

        preview = PreviewView(this)

        val start = Button(this).apply {
            text = "AKTIFKAN KAMERA"
            setOnClickListener {
                if (ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    startCamera()
                } else {
                    permission.launch(Manifest.permission.CAMERA)
                }
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(preview,
            LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(start)

        setContentView(layout)
    }

    private fun startCamera() {
        val future =
            ProcessCameraProvider.getInstance(this)

        future.addListener({

            val provider = future.get()

            val cameraPreview = Preview.Builder().build()

            cameraPreview.setSurfaceProvider(
                preview.surfaceProvider
            )

            provider.unbindAll()

            provider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                cameraPreview
            )

            status.text = "KAMERA AKTIF"

        }, ContextCompat.getMainExecutor(this))
    }
}
