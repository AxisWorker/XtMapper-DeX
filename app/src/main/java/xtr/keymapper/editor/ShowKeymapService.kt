package xtr.keymapper.editor

import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.IBinder
import android.view.Display
import androidx.appcompat.view.ContextThemeWrapper
import xtr.keymapper.R
import xtr.keymapper.TouchPointer
import xtr.keymapper.keymap.KeymapConfig

class ShowKeymapService : Service() {
    private var editorUi: EditorUI? = null

    /**
     * Cleans up the floating keymap overlay UI upon service destruction.
     */
    override fun onDestroy() {
        editorUi?.closeEditor()
        super.onDestroy()
    }

    /**
     * Initializes and displays the read-only keymap controls overlay for the requested profile.
     */
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        editorUi?.closeEditor()

        val selectedProfile = intent?.getStringExtra(EditorActivity.PROFILE_NAME) ?: "Default"
        val displayId = intent?.getIntExtra(TouchPointer.DISPLAY_ID, Display.DEFAULT_DISPLAY)
            ?: Display.DEFAULT_DISPLAY
        val display = getSystemService(DisplayManager::class.java).getDisplay(displayId)
        if (display == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val keymapConfig = KeymapConfig(this)
        val context = ContextThemeWrapper(createDisplayContext(display), R.style.Theme_XtMapper)
        editorUi = EditorUI(context, editorCallback, selectedProfile, EditorUI.SHOW_KEYMAP_ONLY, null)
        editorUi!!.loadKeymapAndObserveSizeChanges()
        editorUi!!.showControls(keymapConfig.showControlsOpacity)
        return super.onStartCommand(intent, flags, startId)
    }

    private val editorCallback = EditorCallback {
        editorUi = null
    }

    /**
     * Returns null because this service is not bound.
     */
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    companion object {
        /**
         * Starts the ShowKeymapService to display keymap overlays for the selected profile.
         *
         * @param context Application context used to launch the service.
         * @param selectedProfile Profile name whose keys are displayed.
         * @param displayId Display used by the active mapper session.
         */
        fun start(context: Context, selectedProfile: String?, displayId: Int) {
            val intent = Intent(context, ShowKeymapService::class.java)
            intent.putExtra(EditorActivity.PROFILE_NAME, selectedProfile)
            intent.putExtra(TouchPointer.DISPLAY_ID, displayId)
            context.startService(intent)
        }
    }
}
