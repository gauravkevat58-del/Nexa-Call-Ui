package com.nexa.callui.telecom

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.nexa.callui.ui.call.CompactIncomingGlassOverlay
import com.nexa.callui.ui.call.FloatingReturnToCallPill
import com.nexa.callui.ui.theme.NexaCallUiTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

private class OverlayLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    fun onCreate() {
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(Bundle())
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    }
}

/**
 * Manages lightweight WindowManager overlays (Compact Incoming Glass Card and
 * Floating Return-to-Call Pill) when SYSTEM_ALERT_WINDOW is granted.
 * Falls back silently to CallStyle notifications if overlay permission is unavailable
 * or restricted by HyperOS 1 Game Turbo.
 */
object CallOverlayManager {

    private var incomingView: ComposeView? = null
    private var incomingOwner: OverlayLifecycleOwner? = null

    private var pillView: ComposeView? = null
    private var pillOwner: OverlayLifecycleOwner? = null
    private var pillParams: WindowManager.LayoutParams? = null

    private val _isInCallActivityVisible = MutableStateFlow(false)
    val isInCallActivityVisible: StateFlow<Boolean> = _isInCallActivityVisible.asStateFlow()

    fun setInCallActivityVisible(visible: Boolean) {
        _isInCallActivityVisible.value = visible
    }

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun showIncomingCard(context: Context, onOpenFullScreen: () -> Unit) {
        if (!canDrawOverlays(context)) return
        if (incomingView != null) return

        dismissReturnPill(context)

        val windowManager = context.getSystemService(WindowManager::class.java) ?: return
        val density = context.resources.displayMetrics.density
        val topMarginPx = (44f * density).roundToInt()
        val horizontalMarginPx = (16f * density).roundToInt()
        val maxWidthPx = (context.resources.displayMetrics.widthPixels - horizontalMarginPx * 2)
            .coerceAtMost((440f * density).roundToInt())

        val params = WindowManager.LayoutParams(
            maxWidthPx,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = topMarginPx
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val owner = OverlayLifecycleOwner().apply { onCreate() }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                NexaCallUiTheme {
                    CompactIncomingGlassOverlay(
                        onAccept = {
                            CallController.answerCall()
                        },
                        onReject = {
                            CallController.rejectCall()
                        },
                        onExpand = onOpenFullScreen
                    )
                }
            }
        }

        val added = runCatching {
            windowManager.addView(composeView, params)
        }.isSuccess

        if (added) {
            incomingView = composeView
            incomingOwner = owner
        } else {
            owner.onDestroy()
        }
    }

    fun dismissIncomingCard(context: Context) {
        val view = incomingView ?: return
        val windowManager = context.getSystemService(WindowManager::class.java)
        runCatching { windowManager?.removeViewImmediate(view) }
        incomingOwner?.onDestroy()
        incomingView = null
        incomingOwner = null
    }

    fun showReturnPill(context: Context, onReturnToCall: () -> Unit) {
        if (!canDrawOverlays(context)) return
        if (pillView != null) return

        dismissIncomingCard(context)

        val windowManager = context.getSystemService(WindowManager::class.java) ?: return
        val density = context.resources.displayMetrics.density
        val initialX = (16f * density).roundToInt()
        val initialY = (110f * density).roundToInt()

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val owner = OverlayLifecycleOwner().apply { onCreate() }
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                NexaCallUiTheme {
                    FloatingReturnToCallPill(
                        onReturnToCall = onReturnToCall,
                        onToggleMute = { CallController.toggleMute() },
                        onEndCall = { CallController.endCall() },
                        onDragDelta = { dx, dy ->
                            val currentParams = pillParams ?: return@FloatingReturnToCallPill
                            currentParams.x += dx.roundToInt()
                            currentParams.y += dy.roundToInt()
                            runCatching {
                                windowManager.updateViewLayout(this, currentParams)
                            }
                        }
                    )
                }
            }
        }

        val added = runCatching {
            windowManager.addView(composeView, params)
        }.isSuccess

        if (added) {
            pillView = composeView
            pillOwner = owner
            pillParams = params
        } else {
            owner.onDestroy()
        }
    }

    fun dismissReturnPill(context: Context) {
        val view = pillView ?: return
        val windowManager = context.getSystemService(WindowManager::class.java)
        runCatching { windowManager?.removeViewImmediate(view) }
        pillOwner?.onDestroy()
        pillView = null
        pillOwner = null
        pillParams = null
    }

    fun dismissAll(context: Context) {
        dismissIncomingCard(context)
        dismissReturnPill(context)
    }
}
