package com.saino.twomanga.reader.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class PdfComicReader private constructor(
    private val pfd: ParcelFileDescriptor,
    private val renderer: PdfRenderer
) : ComicArchiveReader {

    private val mutex = Mutex()
    private val dimensionsCache = HashMap<Int, PageDimensions>()

    override val pageCount: Int get() = renderer.pageCount

    override suspend fun getPageDimensions(index: Int): PageDimensions? = withContext(Dispatchers.IO) {
        if (index !in 0 until pageCount) return@withContext null
        dimensionsCache[index]?.let { return@withContext it }

        mutex.withLock {
            dimensionsCache[index]?.let { return@withLock it }
            renderer.openPage(index).use { page ->
                val dim = PageDimensions(max(1, page.width), max(1, page.height))
                dimensionsCache[index] = dim
                dim
            }
        }
    }

    override suspend fun renderPageBitmap(
        index: Int,
        maxWidth: Int,
        maxPixels: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (index !in 0 until pageCount) return@withContext null
        mutex.withLock {
            renderer.openPage(index).use { page ->
                val pageW = max(1, page.width)
                val pageH = max(1, page.height)
                dimensionsCache[index] = PageDimensions(pageW, pageH)

                val targetWByWidth = min(maxWidth, max(pageW * 2, 1200)).coerceAtLeast(1)
                val baseScale = targetWByWidth.toFloat() / pageW.toFloat()
                val estW = (pageW * baseScale).toInt().coerceAtLeast(1)
                val estH = (pageH * baseScale).toInt().coerceAtLeast(1)
                val totalPx = estW.toLong() * estH.toLong()
                val pixelClamp = if (totalPx > maxPixels) sqrt(maxPixels.toDouble() / totalPx.toDouble()).toFloat() else 1f
                val outW = max(1, (estW * pixelClamp).toInt())
                val outH = max(1, (estH * pixelClamp).toInt())

                val bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                Canvas(bitmap).drawColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        }
    }

    override suspend fun detectWebtoonLayout(): Boolean {
        if (pageCount <= 0) return false
        val dim = getPageDimensions(0) ?: return false
        return dim.height.toFloat() / dim.width.coerceAtLeast(1) >= 2.0f
    }

    override suspend fun extractCoverThumbnail(maxWidth: Int): Bitmap? {
        if (pageCount <= 0) return null
        return renderPageBitmap(0, maxWidth = maxWidth, maxPixels = maxWidth * maxWidth * 2)
    }

    override fun close() {
        runCatching { renderer.close() }
        runCatching { pfd.close() }
    }

    companion object {
        suspend fun open(context: Context, uri: Uri): PdfComicReader = withContext(Dispatchers.IO) {
            val pfd = if (uri.scheme == "file") {
                ParcelFileDescriptor.open(File(uri.path ?: ""), ParcelFileDescriptor.MODE_READ_ONLY)
            } else {
                context.contentResolver.openFileDescriptor(uri, "r")
                    ?: throw IllegalStateException("فایل PDF قابل باز کردن نیست")
            }
            try {
                val renderer = PdfRenderer(pfd)
                PdfComicReader(pfd, renderer)
            } catch (t: Throwable) {
                runCatching { pfd.close() }
                throw t
            }
        }
    }
}
