package com.example.depthclock

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private val REQ_BG = 1
    private val REQ_FG = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (24 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "1) Wallpaper normal\n" +
                   "2) PNG del sujeto recortado\n" +
                   "3) Activar"
            textSize = 16f
        })

        root.addView(Button(this).apply {
            text = "Elegir wallpaper"
            setOnClickListener { pick(REQ_BG) }
        })

        root.addView(Button(this).apply {
            text = "Elegir PNG recortado"
            setOnClickListener { pick(REQ_FG) }
        })

        root.addView(Button(this).apply {
            text = "Activar live wallpaper"

            setOnClickListener {
                val intent = Intent(
                    WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
                ).putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(
                        this@MainActivity,
                        DepthWallpaperService::class.java
                    )
                )

                startActivity(intent)
            }
        })

        setContentView(root)
    }

    private fun pick(code: Int) {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        startActivityForResult(intent, code)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) return

        val uri: Uri = data?.data ?: return

        val name = if (requestCode == REQ_BG) {
            "bg.png"
        } else {
            "fg.png"
        }

        try {
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(File(filesDir, name)).use {
                    input.copyTo(it)
                }
            }

            Toast.makeText(
                this,
                "Guardado ✔",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
