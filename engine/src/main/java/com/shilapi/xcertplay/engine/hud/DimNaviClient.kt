package com.shilapi.xcertplay.engine.hud
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Bitmap
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import com.autolink.adapterbinder.IDimNaviInteractioncService

/**
 * Pushes CarPlay turn-by-turn data into the head unit's DIM navigation channel.
 *
 * On the 博越L (FX11) the instrument cluster is not an Android display: the nav card in the cluster
 * is filled by the DIM interaction service (`com.autolink.diminteraction/.DIMNaviInteractioncService`),
 * which the stock 高德 (`com.geely.map`) binds for the same purpose. A Presentation on the external
 * HDMI display does not reach the cluster, so this channel is the only way in.
 *
 * The service is exported without a permission, so a normal app can bind it. Values are the ones
 * the ECARX adapt API reads back on the cluster side (`getNavigationStatus`,
 * `getDistanceToNextGuidancePoint`, `getNextGuidancePointName`, `getDistanceToDestination`,
 * `getETA`), so distances are metres and ETA is seconds.
 */
object DimNaviClient {
    private const val TAG = "DiPlay-DimNavi"
    private const val PACKAGE = "com.autolink.diminteraction"
    private const val SERVICE = "com.autolink.diminteraction.DIMNaviInteractioncService"

    /** Navigation status values, from `NaviInteraction.NAVIGATION_STATUS_*`. */
    const val STATUS_UNNAVI = 0
    const val STATUS_SUCCEED = 1
    const val STATUS_START = 2
    const val STATUS_END = 3
    const val STATUS_REROUTING = 4

    private var appContext: Context? = null
    private var service: IDimNaviInteractioncService? = null
    private var binding = false
    private var status = STATUS_UNNAVI
    private var pending: Frame? = null
    private var lastSummary: String? = null

    private data class Frame(
        val arrow: Bitmap?,
        val turnId: Int,
        val distanceMeters: Int,
        val road: String,
        val remainingMeters: Long?,
        val remainingSeconds: Long?,
    )

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            binding = false
            service = binder?.let { IDimNaviInteractioncService.Stub.asInterface(it) }
            Log.i(TAG, "DIM navi service ${if (service == null) "missing binder" else "connected"}")
            pending?.let { frame ->
                pending = null
                push(frame)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            binding = false
            service = null
            Log.i(TAG, "DIM navi service disconnected")
        }
    }

    /** Binds the DIM channel; safe to call repeatedly. */
    fun attach(context: Context) {
        appContext = context.applicationContext
        if (service != null || binding) return
        val intent = Intent().apply {
            setComponent(ComponentName(PACKAGE, SERVICE))
        }
        binding = runCatching {
            appContext?.bindService(intent, connection, Context.BIND_AUTO_CREATE) == true
        }.getOrElse { error ->
            Log.w(TAG, "DIM navi bind failed: $error")
            false
        }
        Log.i(TAG, "DIM navi bind requested (service=$PACKAGE/$SERVICE bound=$binding)")
    }

    /** Ends the cluster route and drops the binding. */
    fun detach() {
        clear()
        val context = appContext
        if (context != null && (binding || service != null)) {
            runCatching { context.unbindService(connection) }
        }
        binding = false
        service = null
        pending = null
        appContext = null
        status = STATUS_UNNAVI
    }

    /** Publishes the current guidance, or ends the route when [guidance] is null. */
    fun show(guidance: ClusterTurnGuidance?, arrow: Bitmap?) {
        if (guidance == null) {
            clear()
            return
        }
        push(
            Frame(
                arrow = arrow,
                turnId = guidance.icon,
                distanceMeters = guidance.distanceMeters,
                road = guidance.road,
                remainingMeters = guidance.remainingMeters,
                remainingSeconds = guidance.remainingSeconds,
            ),
        )
    }

    /** True when the DIM service binder is currently connected. */
    fun serviceReady(): Boolean = service != null

    /** True while a bind request is in flight. */
    fun bindingInFlight(): Boolean = binding

    /** One-line description of the last successfully pushed frame, for diagnostics. */
    fun lastPushSummary(): String? = lastSummary

    /** Sends a synthetic card so the channel can be checked without a live CarPlay route. */
    fun pushTest(
        context: Context,
        road: String = "前方路口左转",
        distanceMeters: Int = 300,
        icon: Int = 2,
        remainingMeters: Long = 5200,
        remainingSeconds: Long = 600,
    ) {
        attach(context)
        show(
            ClusterTurnGuidance(
                icon = icon,
                roundaboutExit = 0,
                distanceMeters = distanceMeters,
                road = road,
                remainingSeconds = remainingSeconds,
                remainingMeters = remainingMeters,
            ),
            null,
        )
    }

    /** Tells the cluster the route is over. */
    fun clear() {
        val target = service
        if (target == null) {
            pending = null
            return
        }
        if (status == STATUS_UNNAVI || status == STATUS_END) return
        status = STATUS_END
        runCatching { target.notifyNavigationStatus(STATUS_END) }
            .onFailure { Log.w(TAG, "DIM navi end failed: $it") }
        Log.i(TAG, "DIM navi route ended")
    }

    private fun push(frame: Frame) {
        val target = service
        if (target == null) {
            pending = frame
            attach(appContext ?: return)
            return
        }
        runCatching {
            if (status != STATUS_START && status != STATUS_SUCCEED) {
                target.notifyNavigationStatus(STATUS_START)
                status = STATUS_START
            }
            target.updateDistanceToNextGuidancePoint(frame.distanceMeters)
            target.updateNextGuidancePointName(frame.road)
            val arrow = frame.arrow
            if (arrow != null && !arrow.isRecycled) {
                target.updateTurnByTurnArrowBitmap(arrow)
            } else if (frame.turnId != 0) {
                target.updateTurnByTurnArrowInt(frame.turnId)
            }
            frame.remainingMeters?.takeIf { it > 0 }?.let { target.updateDistanceToDestination(it.toInt()) }
            frame.remainingSeconds?.takeIf { it > 0 }?.let { target.updateETA(it.toInt()) }
            lastSummary =
                "${frame.road} · ${frame.distanceMeters}m · turn=${frame.turnId}" +
                    (frame.remainingMeters?.let { " · ${it / 1000}km" } ?: "")
            Log.i(
                TAG,
                "DIM navi push road=${frame.road} dist=${frame.distanceMeters}m " +
                    "turn=${frame.turnId} arrow=${arrow != null} " +
                    "remain=${frame.remainingMeters}m/${frame.remainingSeconds}s",
            )
        }.onFailure { error ->
            Log.w(TAG, "DIM navi push failed: $error")
            if (error is RemoteException) service = null
        }
    }
}
