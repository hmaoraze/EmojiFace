package top.maary.emojiface.domain.usecase

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import top.maary.emojiface.R
import top.maary.emojiface.datastore.PreferenceRepository
import top.maary.emojiface.util.Constants
import top.maary.emojiface.util.generateShortUniqueId
import java.io.File
import java.io.IOException
import javax.inject.Inject

class ManageFontUseCase @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val preferenceRepository: PreferenceRepository
) {
    suspend fun addFont(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val contentResolver = context.contentResolver

            val displayName = contentResolver.query(
                uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
            }
            val originalFileName = displayName.orEmpty().substringAfterLast('/')
            val extension = originalFileName.substringAfterLast('.', "").lowercase()
            require(extension == "ttf" || extension == "otf") {
                context.getString(R.string.unsupported_font_file)
            }

            val fileName = "${originalFileName.substringBeforeLast('.')}_${generateShortUniqueId()}.$extension"
            val destFile = File(context.filesDir, fileName)
            try {
                val inputStream = contentResolver.openInputStream(uri)
                    ?: throw IOException("Could not open the selected font file.")
                inputStream.use { input ->
                    destFile.outputStream().use { output -> input.copyTo(output) }
                }
                preferenceRepository.addFont(destFile.absolutePath)
            } catch (exception: Exception) {
                destFile.delete()
                throw exception
            }
        }
    }

    suspend fun removeFont(fontPath: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (fontPath == Constants.DEFAULT_FONT_MARKER) {
                throw IllegalArgumentException("Cannot remove the default font marker.")
            }
            val file = File(fontPath)
            if (file.exists()) {
                val deleted = file.delete()
                if (!deleted) {
                    throw RuntimeException("Failed to delete font file: $fontPath")
                }
            }
            // 从 Preferences 中移除
            preferenceRepository.removeFont(fontPath)

            // 如果移除的是当前选中的字体，需要重置为默认字体
            val currentSelected = preferenceRepository.selectedFont.first()
            if (currentSelected == fontPath) {
                preferenceRepository.setSelectedFont(Constants.DEFAULT_FONT_MARKER)
            }
        }
    }

    suspend fun selectFont(fontPath: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // 可以在这里添加校验，检查 fontPath 是否在可用列表中
            preferenceRepository.setSelectedFont(fontPath)
        }
    }
}
