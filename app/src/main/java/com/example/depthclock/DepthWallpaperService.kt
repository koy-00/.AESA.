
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

        private val bmpPaint = Paint(
            Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG
        )

        private val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(
                "sans-serif",
                Typeface.BOLD
            )
        }

        private val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 220
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(
                "sans-serif-medium",
                Typeface.NORMAL
            )
        }

        private val receiver = object : BroadcastReceiver() {
            override fun onReceive(
                context: Context?,
                intent: Intent?
            ) {
                draw()
            }
        }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)

            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }

            if (android.os.Build.VERSION.SDK_INT >= 33) {
                registerReceiver(
                    receiver,
                    filter,
                    Context.RECEIVER_NOT_EXPORTED
                )
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(receiver, filter)
            }
        }

        override fun onDestroy() {
            unregisterReceiver(receiver)

            bg?.recycle()
            fg?.recycle()

            bg = null
            fg = null

            super.onDestroy()
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)

            w = width
            h = height

            loadImages()
            draw()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible

            if (visible) {
                loadImages()
                draw()
            }
        }

        private fun loadImages() {
            bg = decode(File(filesDir, "bg.png"))
            fg = decode(File(filesDir, "fg.png"))
        }

        private fun decode(file: File): Bitmap? =
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                null
            }

        private fun draw() {
            if (!visible || w <= 0 || h <= 0) return

            val holder = surfaceHolder

            val canvas = try {
                holder.lockCanvas()
            } catch (e: Exception) {
                null
            } ?: return

            try {
                canvas.drawColor(Color.BLACK)

                val background = bg

                if (background != null) {

                    val scale = maxOf(
                        w.toFloat() / background.width,
                        h.toFloat() / background.height
                    )

                    val dw = background.width * scale
                    val dh = background.height * scale

                    val dst = RectF(
                        (w - dw) / 2f,
                        (h - dh) / 2f,
                        (w + dw) / 2f,
                        (h + dh) / 2f
                    )

                    canvas.drawBitmap(
                        background,
                        null,
                        dst,
                        bmpPaint
                    )

                    // El reloj queda entre el fondo y el sujeto.
                    drawClock(canvas)

                    // El PNG transparente se dibuja encima del reloj.
                    fg?.let {
                        canvas.drawBitmap(
                            it,
                            null,
                            dst,
                            bmpPaint
                        )
                    }

                } else {
                    drawClock(canvas)
                }

            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun drawClock(canvas: Canvas) {

            val pattern =
                if (DateFormat.is24HourFormat(
                    this@DepthWallpaperService
                )) "HH:mm" else "h:mm"

            val time = DateFormat.format(
                pattern,
                Date()
            ).toString()

            val date = DateFormat.format(
                "EEEE, d MMMM",
                Date()
            ).toString()

            clockPaint.textSize = h * 0.17f
            datePaint.textSize = h * 0.022f

            val cx = w / 2f
            val cy = h * 0.27f

            canvas.drawText(
                time,
                cx,
                cy,
                clockPaint
            )

            canvas.drawText(
                date,
                cx,
                cy - clockPaint.textSize * 0.95f,
                datePaint
            )
        }
    }
}

