package com.gemwallet.android.ui.components.image

import android.content.Context
import androidx.compose.runtime.Immutable
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.CRC32

private const val METADATA_KEYWORD = "GemAvatar"
private const val PNG_HEADER_LENGTH = 8
private const val CHUNK_HEADER_LENGTH = 8
private const val CHUNK_CRC_LENGTH = 4
private const val CHUNK_OVERHEAD_LENGTH = CHUNK_HEADER_LENGTH + CHUNK_CRC_LENGTH
private const val PREFIX_PRESET = "preset:"
private const val PREFIX_BORING = "boring:"

private val pngSignature = byteArrayOf(
    0x89.toByte(),
    0x50,
    0x4E,
    0x47,
    0x0D,
    0x0A,
    0x1A,
    0x0A,
)
private val chunkTypeText = byteArrayOf('t'.code.toByte(), 'E'.code.toByte(), 'X'.code.toByte(), 't'.code.toByte())
private val chunkTypeEnd = byteArrayOf('I'.code.toByte(), 'E'.code.toByte(), 'N'.code.toByte(), 'D'.code.toByte())

@Immutable
sealed interface StoredAvatarSelection {
    data class Preset(val preset: AvatarPreset) : StoredAvatarSelection
    data class Boring(
        val variant: BoringAvatarVariant,
        val palette: BoringAvatarPalette,
        val paletteMode: BoringPaletteMode,
    ) : StoredAvatarSelection
}

@Immutable
data class StoredAvatarInfo(
    val selection: StoredAvatarSelection?,
)

internal fun ByteArray.withAvatarSelectionMetadata(selection: StoredAvatarSelection): ByteArray {
    if (!hasPngSignature(this)) return this
    val iendOffset = findChunkOffset(this, chunkTypeEnd) ?: return this
    val payload = selection.encode()
    val data = "$METADATA_KEYWORD\u0000$payload".toByteArray(Charsets.ISO_8859_1)
    val crc = CRC32().apply {
        update(chunkTypeText)
        update(data)
    }.value.toInt()

    val out = ByteArrayOutputStream(size + data.size + CHUNK_OVERHEAD_LENGTH)
    out.write(this, 0, iendOffset)
    out.writeIntBe(data.size)
    out.write(chunkTypeText)
    out.write(data)
    out.writeIntBe(crc)
    out.write(this, iendOffset, size - iendOffset)
    return out.toByteArray()
}

internal fun readAvatarSelectionMetadata(bytes: ByteArray): StoredAvatarSelection? {
    if (!hasPngSignature(bytes)) return null
    val keywordPrefix = "$METADATA_KEYWORD\u0000".toByteArray(Charsets.ISO_8859_1)
    var offset = PNG_HEADER_LENGTH
    while (offset + CHUNK_OVERHEAD_LENGTH <= bytes.size) {
        val length = readIntBe(bytes, offset)
        if (length < 0) return null
        val dataStart = offset + CHUNK_HEADER_LENGTH
        val nextOffset = dataStart.toLong() + length.toLong() + CHUNK_CRC_LENGTH.toLong()
        if (nextOffset > bytes.size.toLong()) return null

        if (matchesBytes(bytes, offset + 4, chunkTypeText) &&
            length > keywordPrefix.size &&
            matchesBytes(bytes, dataStart, keywordPrefix)
        ) {
            val payload = String(
                bytes,
                dataStart + keywordPrefix.size,
                length - keywordPrefix.size,
                Charsets.ISO_8859_1,
            )
            return decodeAvatarSelection(payload)
        }
        if (matchesBytes(bytes, offset + 4, chunkTypeEnd)) return null
        offset = nextOffset.toInt()
    }
    return null
}

fun inspectStoredAvatar(context: Context, imageName: String?): StoredAvatarInfo? {
    val name = imageName?.takeIf { it.isNotBlank() } ?: return null
    return inspectStoredAvatar(File(context.filesDir, name))
}

fun inspectStoredAvatar(file: File): StoredAvatarInfo {
    if (!file.isFile) return StoredAvatarInfo(selection = null)
    val bytes = runCatching { file.readBytes() }.getOrNull() ?: return StoredAvatarInfo(selection = null)
    return StoredAvatarInfo(selection = readAvatarSelectionMetadata(bytes))
}

private fun StoredAvatarSelection.encode(): String = when (this) {
    is StoredAvatarSelection.Preset -> "$PREFIX_PRESET${preset.name}"
    is StoredAvatarSelection.Boring -> "$PREFIX_BORING${variant.name}:${palette.name}:${paletteMode.name}"
}

private fun decodeAvatarSelection(payload: String): StoredAvatarSelection? = when {
    payload.startsWith(PREFIX_PRESET) -> {
        val name = payload.removePrefix(PREFIX_PRESET)
        AvatarPreset.entries.firstOrNull { it.name == name }?.let(StoredAvatarSelection::Preset)
    }

    payload.startsWith(PREFIX_BORING) -> {
        val parts = payload.removePrefix(PREFIX_BORING).split(":")
        val variant = parts.getOrNull(0)?.let { name -> BoringAvatarVariant.entries.firstOrNull { it.name == name } }
        val palette = parts.getOrNull(1)?.let { name -> BoringAvatarPalette.entries.firstOrNull { it.name == name } }
        if (variant != null && palette != null) {
            val mode = parts.getOrNull(2)?.let { name -> BoringPaletteMode.entries.firstOrNull { it.name == name } }
                ?: BoringPaletteMode.fromPalette(palette)
            StoredAvatarSelection.Boring(variant = variant, palette = palette, paletteMode = mode)
        } else {
            null
        }
    }

    else -> null
}

private fun hasPngSignature(bytes: ByteArray): Boolean = bytes.size >= PNG_HEADER_LENGTH && matchesBytes(bytes, 0, pngSignature)

private fun findChunkOffset(bytes: ByteArray, targetType: ByteArray): Int? {
    var offset = PNG_HEADER_LENGTH
    while (offset + CHUNK_OVERHEAD_LENGTH <= bytes.size) {
        val length = readIntBe(bytes, offset)
        if (length < 0) return null
        val nextOffset = offset.toLong() + CHUNK_OVERHEAD_LENGTH.toLong() + length.toLong()
        if (nextOffset > bytes.size.toLong()) return null
        if (matchesBytes(bytes, offset + 4, targetType)) return offset
        offset = nextOffset.toInt()
    }
    return null
}

private fun matchesBytes(source: ByteArray, offset: Int, expected: ByteArray): Boolean {
    if (offset + expected.size > source.size) return false
    for (i in expected.indices) {
        if (source[offset + i] != expected[i]) return false
    }
    return true
}

private fun readIntBe(bytes: ByteArray, offset: Int): Int = ((bytes[offset].toInt() and 0xFF) shl 24) or
    ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
    ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
    (bytes[offset + 3].toInt() and 0xFF)

private fun ByteArrayOutputStream.writeIntBe(value: Int) {
    write((value ushr 24) and 0xFF)
    write((value ushr 16) and 0xFF)
    write((value ushr 8) and 0xFF)
    write(value and 0xFF)
}
