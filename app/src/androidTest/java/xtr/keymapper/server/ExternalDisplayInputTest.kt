package xtr.keymapper.server

import android.os.Build
import android.os.SystemClock
import android.view.InputDevice
import android.view.InputEvent
import android.view.MotionEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExternalDisplayInputTest {
    @Test
    fun assignsExternalDisplayWithoutChangingTouchSource() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 20f, 30f, 0)
        try {
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            val setDisplay = requireNotNull(Input.resolveMotionEventDisplaySetter())
            setDisplay.invoke(event, 7)
            assertEquals(7, InputEvent::class.java.getMethod("getDisplayId").invoke(event))
            assertEquals(InputDevice.SOURCE_TOUCHSCREEN, event.source)
        } finally {
            event.recycle()
        }
    }
}
