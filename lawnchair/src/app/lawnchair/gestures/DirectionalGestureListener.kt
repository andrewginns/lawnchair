package app.lawnchair.gestures

import android.annotation.SuppressLint
import android.content.Context
import android.view.GestureDetector
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import kotlin.math.abs

abstract class DirectionalGestureListener(ctx: Context?) : OnTouchListener {
    private val mGestureDetector = GestureDetector(ctx, GestureListener())
    private var handledGesture = false

    fun onTouchEvent(event: MotionEvent): Boolean {
        handledGesture = false
        mGestureDetector.onTouchEvent(event)

        val action = event.actionMasked
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            onActionUp(handledGesture)
        }

        return handledGesture
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(v: View, event: MotionEvent): Boolean {
        return onTouchEvent(event)
    }

    inner class GestureListener : SimpleOnGestureListener() {

        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float,
        ): Boolean {
            val diffX = e2.x - (e1?.x ?: 0f)
            val diffY = e2.y - (e1?.y ?: 0f)
            onScroll(diffX, diffY)
            return false
        }

        override fun onDown(e: MotionEvent): Boolean {
            return true
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float,
        ): Boolean {
            val diffY = e2.y - (e1?.y ?: 0f)
            val diffX = e2.x - (e1?.x ?: 0f)
            handledGesture = if (abs(diffY) >= abs(diffX)) {
                if (diffY < 0) {
                    shouldReactToSwipeUp(-diffY, velocityY) && onSwipeTop(velocityY)
                } else {
                    shouldReactToSwipe(diffY, velocityY, swipeDownDistanceThreshold) && onSwipeDown(velocityY)
                }
            } else {
                shouldReactToSwipe(diffX, velocityX) &&
                    if (diffX > 0) onSwipeRight(velocityX) else onSwipeLeft(velocityX)
            }
            return handledGesture
        }
    }

    abstract fun onSwipeRight(velocity: Float): Boolean
    abstract fun onSwipeLeft(velocity: Float): Boolean
    abstract fun onSwipeTop(velocity: Float): Boolean
    abstract fun onSwipeDown(velocity: Float): Boolean

    private fun shouldReactToSwipe(diff: Float, velocity: Float, distanceThreshold: Int = SWIPE_THRESHOLD): Boolean = abs(diff) > distanceThreshold && abs(velocity) > SWIPE_VELOCITY_THRESHOLD

    protected open fun shouldReactToSwipeUp(distance: Float, velocity: Float): Boolean = shouldReactToSwipe(distance, velocity)

    protected open val swipeDownDistanceThreshold: Int get() = SWIPE_THRESHOLD

    open fun onScroll(diffX: Float, diffY: Float) {}
    open fun onActionUp(handled: Boolean) {}

    companion object {
        /**  We dampen the velocity slightly so the icon doesn't fly off-screen */
        const val VELOCITY_FACTOR = 0.5f

        const val TRANSLATION_FACTOR = 0.05f

        private const val SWIPE_THRESHOLD = 100
        private const val SWIPE_VELOCITY_THRESHOLD = 100
    }
}
