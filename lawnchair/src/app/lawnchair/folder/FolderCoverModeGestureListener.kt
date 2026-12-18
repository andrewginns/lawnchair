package app.lawnchair.folder

import android.view.ViewConfiguration
import app.lawnchair.gestures.DirectionalGestureListener
import com.android.launcher3.folder.FolderIcon

/** Reuse the normal icon gesture rules, keeping short upward flings for imported covers. */
class FolderCoverModeGestureListener(
    folderIcon: FolderIcon,
) : DirectionalGestureListener(folderIcon.context) {

    private val imported = folderIcon.mInfo.coverIntent != null
    private val minimumRise = 2 * ViewConfiguration.get(folderIcon.context).scaledTouchSlop

    override fun shouldReactToSwipeUp(distance: Float, velocity: Float): Boolean {
        return if (imported) distance >= minimumRise else super.shouldReactToSwipeUp(distance, velocity)
    }

    // FolderIcon cancels the pending click and long press before opening the folder.
    override fun onSwipeTop(velocity: Float) = true
    override fun onSwipeDown(velocity: Float) = false
    override fun onSwipeLeft(velocity: Float) = false
    override fun onSwipeRight(velocity: Float) = false
}
