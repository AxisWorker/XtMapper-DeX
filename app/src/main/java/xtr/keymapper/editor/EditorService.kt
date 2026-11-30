package xtr.keymapper.editor

import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import android.view.Display
import androidx.core.app.ActivityOptionsCompat
import androidx.appcompat.view.ContextThemeWrapper
import androidx.compose.ui.platform.ComposeView
import xtr.keymapper.R
import xtr.keymapper.TouchPointer
import xtr.keymapper.keymap.KeymapConfig
import xtr.keymapper.server.RemoteServiceHelper

class EditorService : ComposeLifecycleService() {
    private var editor: EditorUI? = null
    private var composeView: ComposeView? = null

    private fun editorCallback() {
        editor = null
        composeView = null
        stopSelf()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val selectedProfile = intent?.getStringExtra(EditorActivity.PROFILE_NAME)
            ?: TouchPointer.currentSelectedProfile
            ?: "Default"

        val displayId = intent?.getIntExtra(TouchPointer.DISPLAY_ID, Display.DEFAULT_DISPLAY)
            ?: Display.DEFAULT_DISPLAY
        val display = getSystemService(DisplayManager::class.java).getDisplay(displayId)
        if (display == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val keymapConfig = KeymapConfig(this)
        RemoteServiceHelper.useShizuku = keymapConfig.isShizukuMode

        if (keymapConfig.editorOverlay) {

            val context = ContextThemeWrapper(
                createDisplayContext(display),
                R.style.Theme_XtMapper
            )

            composeView = createComposeView(context)

            editor = EditorUI(
                context,
                this::editorCallback,
                selectedProfile,
                EditorUI.START_EDITOR,
                composeView
            )

            RemoteServiceHelper.getInstance(this) { remoteService ->
                if (remoteService == null) {
                    Log.w("EditorService", "Remote input service unavailable; skipping key listener registration")
                    return@getInstance
                }
                try {
                    editor?.registerOnKeyEventListener(remoteService)
                } catch (e: RemoteException) {
                    Log.e("EditorService", e.message, e)
                }
            }

            editor!!.open(true)
        } else {
            val newIntent = Intent(this, EditorActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)

            newIntent.putExtra(
                EditorActivity.PROFILE_NAME,
                selectedProfile
            )

            val options = ActivityOptionsCompat.makeBasic().setLaunchDisplayId(displayId)
            startActivity(newIntent, options.toBundle())
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }
}
