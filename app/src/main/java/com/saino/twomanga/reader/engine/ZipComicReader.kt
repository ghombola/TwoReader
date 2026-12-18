package com.saino.twomanga.reader.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

class ZipComicReader private constructor(
    private val zipFile: ZipFile,
    private val entries: List<ZipEntry>
) : ComicArchiveReader {

    private val mutex = Mutex()
    private val dimensionsCache = HashMap<Int, PageDimensions>()

    override val pageCount: Int get() = entries.size

    override suspend fun getPageDimensions(index: Int): PageDimensions? = withContext(Dispatchers.IO) {
        if (index !in entries.indices) return@withContext null
        dimensionsCache[index]?.let { return@withContext it }

        mutex.withLock {
            dimensionsCache[index]?.let { return@withLock it }
            val entry = entries[index]
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            zipFile.getInputStream(entry).use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
            if (opts.outWidth > 0 && opts.outHeight > 0) {
                val dim = PageDimensions(opts.outWidth, opts.outHeight)
                dimensionsCache[index] = dim
                dim
            } else null
        }
    }

    override suspend fun renderPageBitmap(
        index: Int,
        maxWidth: Int,
        maxPixels: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (index !in entries.indices) return@withContext null
        val entry = entries[index]
        val bytes = mutex.withLock {
            zipFile.getInputStream(entry).use { it.readBytes() }
        }
        val decoded = BitmapDecoderUtil.decodeSampled(bytes, maxWidth, maxPixels)
        if (decoded != null && !dimensionsCache.containsKey(index)) {
            BitmapDecoderUtil.decodeBounds(bytes)?.let { dimensionsCache[index] = it }
        }
        decoded
    }

    override suspend fun detectWebtoonLayout(): Boolean {
        if (entries.isEmpty()) return false
        val sampleIndices = listOf(0, entries.size / 3, (entries.size * 2) / 3)
            .distinct()
            .filter { it in entries.indices }
        var tallCount = 0
        var checked = 0
        for (idx in sampleIndices) {
            val dim = getPageDimensions(idx) ?: continue
            checked++
            if (dim.height.toFloat() / dim.width.coerceAtLeast(1) >= 2.0f) {
                tallCount++
            }
        }
        return checked > 0 && tallCount >= (checked + 1) / 2
    }

    override suspend fun extractCoverThumbnail(maxWidth: Int): Bitmap? {
        if (entries.isEmpty()) return null
        return renderPageBitmap(0, maxWidth = maxWidth, maxPixels = maxWidth * maxWidth * 2)
    }

    override fun close() {
        runCatching { zipFile.close() }
    }

    companion object {
        suspend fun open(file: File): ZipComicReader = withContext(Dispatchers.IO) {
            val zip = ZipFile(file)
            val imageEntries = zip.entries().asSequence()
                .filter { !it.isDirectory && NaturalSort.isImageEntry(it.name) }
                .sortedWith { a, b -> NaturalSort.pathComparator.compare(a.name, b.name) }
                .toList()
            ZipComicReader(zip, imageEntries)
        }
    }
}
