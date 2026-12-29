package digital.tripolskiy.opshade

import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.annotation.RequiresApi

/** Isolates API 31+ blur-behind calls so pre-S devices don't verify missing WindowManager members. */
@RequiresApi(Build.VERSION_CODES.S)
internal object BlurCompat {
    fun isCrossWindowBlurEnabled(wm: WindowManager): Boolean = wm.isCrossWindowBlurEnabled

    fun enable(params: WindowManager.LayoutParams) {
        params.flags = params.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
        params.blurBehindRadius = 0
    }

    fun clear(params: WindowManager.LayoutParams) {
        params.blurBehindRadius = 0
    }

    fun radius(params: WindowManager.LayoutParams): Int = params.blurBehindRadius

    fun setRadius(params: WindowManager.LayoutParams, radius: Int) {
        params.blurBehindRadius = radius
    }
}

/** Isolates API 35 frame-rate calls so older devices don't verify missing View members. */
internal object FrameRateCompat {
    fun set(v: View, rate: Float) {
        if (Build.VERSION.SDK_INT >= 35) {
            v.requestedFrameRate = rate
            if (v is android.view.ViewGroup) {
                for (i in 0 until v.childCount) set(v.getChildAt(i), rate)
            }
        }
    }
}

/** Isolates API 34 pending-intent background-start mode to avoid verifier issues on older devices. */
internal object PendingIntentCompat {
    fun allowBackgroundStart(options: android.app.ActivityOptions) {
        if (Build.VERSION.SDK_INT >= 34) {
            @Suppress("DEPRECATION")
            options.setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
        }
    }
}
