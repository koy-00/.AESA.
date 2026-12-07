package com.example.depthclock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.*
import android.service.wallpaper.WallpaperService
import android.text.format.DateFormat
import android.view.SurfaceHolder
import java.io.File
import java.util.Date

class DepthWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = DepthEngine()

    inner class DepthEngine : Engine() {

        private var bg: Bitmap? = null
        private var fg: Bitmap? = null
        private var w = 0
        private var h = 0
        private var visible = false

        private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        private val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        private val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 220
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        private val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) = draw()
        }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            registerReceiver(receiver, filter)
        }

        override fun onDestroy() {
            unregisterReceiver(receiver)
            super.onDestroy()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            w = width
            h = height
            loadImages()
            draw()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                loadImages() // recarga por si cambiaste las imágenes en la app
                draw()
            }
        }

        private fun loadImages() {
            bg = decode(File(filesDir, "bg.png"))
            fg = decode(File(filesDir, "fg.png"))
        }

        private fun decode(f: File): Bitmap? =
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null

        private fun draw() {
            if (!visible) return
            val holder = surfaceHolder
            val canvas = try { holder.lockCanvas() } catch (e: Exception) { null } ?: return
            try {
                canvas.drawColor(Color.BLACK)
                val b = bg

                if (b != null) {
                    // center-crop: el wallpaper cubre toda la pantalla
                    val scale = maxOf(w.toFloat() / b.width, h.toFloat() / b.height)
                    val dw = b.width * scale
                    val dh = b.height * scale
                    val dst = RectF((w - dw) / 2f, (h - dh) / 2f, (w + dw) / 2f, (h + dh) / 2f)

                    // capa 1: fondo
                    canvas.drawBitmap(b, null, dst, bmpPaint)

                    // capa 2: reloj
                    drawClock(canvas)

                    // capa 3: sujeto recortado (mismo rect que el fondo)
                    fg?.let { canvas.drawBitmap(it, null, dst, bmpPaint) }
                } else {
                    drawClock(canvas)
                }
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun drawClock(canvas: Canvas) {
            val pattern = if (DateFormat.is24HourFormat(this@DepthWallpaperService)) "HH:mm" else "h:mm"
            val time = DateFormat.format(pattern, Date()).toString()
            val date = DateFormat.format("EEEE, d MMMM", Date()).toString()

            clockPaint.textSize = h * 0.17f
            datePaint.textSize = h * 0.022f

            val cx = w / 2f
            val cy = h * 0.27f
            canvas.drawText(time, cx, cy, clockPaint)
            canvas.drawText(date, cx, cy - clockPaint.textSize * 0.95f, datePaint)
        }
    }
}
