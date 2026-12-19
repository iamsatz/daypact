package app.daypact

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/** Photos are copied into the app, made smaller, and never leave the phone. */
object Photos {
    fun load(path: String, maxSide: Int): Bitmap? {
        val f = File(path)
        if (!f.exists()) return null
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, o)
        var sample = 1
        while (o.outWidth / sample > maxSide * 2 || o.outHeight / sample > maxSide * 2) sample *= 2
        return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    /** Copy a picked photo into app storage. Returns the new file path. */
    fun importFrom(ctx: Context, uri: Uri, routineId: Int): String? = try {
        val tmp = File(ctx.cacheDir, "pick.tmp")
        ctx.contentResolver.openInputStream(uri)?.use { input -> FileOutputStream(tmp).use { input.copyTo(it) } }
        val bmp = load(tmp.path, 1200) ?: return null
        val scaled = rotateUpright(scaleDown(bmp, 1600), tmp.path)
        val out = File(ctx.filesDir, "photo_${routineId}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(out).use { scaled.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        tmp.delete()
        out.path
    } catch (_: Exception) { null }

    /** Camera photos are often stored sideways. Turn them upright. */
    private fun rotateUpright(b: Bitmap, path: String): Bitmap {
        val deg = when (ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return b
        }
        val m = Matrix().apply { postRotate(deg) }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    }

    private fun scaleDown(b: Bitmap, maxSide: Int): Bitmap {
        val side = maxOf(b.width, b.height)
        if (side <= maxSide) return b
        val k = maxSide.toFloat() / side
        return Bitmap.createScaledBitmap(b, (b.width * k).toInt(), (b.height * k).toInt(), true)
    }
}
