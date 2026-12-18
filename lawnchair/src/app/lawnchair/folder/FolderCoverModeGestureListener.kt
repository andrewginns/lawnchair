package app.lawnchair.folder

import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewConfiguration
import com.android.launcher3.folder.FolderIcon
import kotlin.math.abs

/**
 * Recognize only upward flings. FolderIcon cancels the pending click and long press before
 * opening the folder, and cancels this detector when a second pointer joins the gesture.
 */
class FolderCoverModeGestureListener(
    folderIcon: FolderIcon,
) : GestureDetector.SimpleOnGestureListener() {

    private val imported = folderIcon.mInfo.coverIntent != null
    private val distance = if (imported) 2 * ViewConfiguration.get(folderIcon.context).scaledTouchSlop else 100

    override fun onDown(e: MotionEvent) = true

    override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
        if (e1 == null) return false
        val rise = e1.y - e2.y
        if (rise < abs(e2.x - e1.x)) return false
        // Keep the shorter threshold for compact Nova docks and the standard icon gesture otherwise.
        return if (imported) rise >= distance else rise > distance && abs(velocityY) > 100f
    }
}
