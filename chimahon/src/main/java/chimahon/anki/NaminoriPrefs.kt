package chimahon.anki

import android.content.ClipboardManager
import android.content.Context

object NaminoriPrefs {
    private const val FILE = "naminori"
    private const val KEY_TOKEN = "token"

    fun token(context: Context): String {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_TOKEN, "").orEmpty()
        if (saved.isNotBlank()) return saved

        val clip = runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.primaryClip?.getItemAt(0)?.text?.toString()?.trim().orEmpty()
        }.getOrDefault("")

        if (clip.startsWith("nmn_")) {
            prefs.edit().putString(KEY_TOKEN, clip).apply()
            return clip
        }
        return ""
    }

    fun clear(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().remove(KEY_TOKEN).apply()
    }
}
