// SPDX-License-Identifier: GPL-3.0-only
package com.aurora.store.data.installer

import com.aefyr.sai.model.apksource.ApkSource
import com.aefyr.sai.model.apksource.DefaultApkSource
import com.aefyr.sai.model.filedescriptor.FileDescriptor
import com.aefyr.sai.model.filedescriptor.NormalFileDescriptor
import java.io.File
import java.io.IOException
import java.io.OutputStream

/** One immutable snapshot of a verified Aurora download, never a public directory. */
internal class SaiSplits(files: List<File>) {
    private val parts = files.toList()
    val size: Long

    init {
        if (parts.isEmpty() || parts.any { !it.isFile || it.length() <= 0 || !it.canRead() }) {
            throw IOException("Thiếu APK hoặc không đọc được tệp đã tải")
        }
        size = parts.sumOf { it.length() }
    }

    // Adapted from SAI installer2 RootlessSaiPackageInstaller.install. SAI consumes its list.
    fun stage(write: (String, Long, ApkSource) -> Unit) {
        val descriptors = parts.mapTo(ArrayList<FileDescriptor>()) { NormalFileDescriptor(it) }
        DefaultApkSource(descriptors).use { source ->
            var index = 0
            var written = 0L
            while (source.nextApk()) {
                val length = source.apkLength
                if (length <= 0) throw IOException("APK đã bị xóa hoặc rỗng")
                write("${index++}.apk", length, source)
                written += length
            }
            if (written != size) throw IOException("Kích thước APK đã thay đổi")
        }
    }
}

internal fun ApkSource.writeSplit(output: OutputStream) {
    val expected = apkLength
    val count = openApkInputStream().use { it.copyTo(output) }
    if (count != expected) throw IOException("Ghi APK không đủ dữ liệu")
}
