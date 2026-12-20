package com.example.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

sealed interface GpsTrackingState {
    data object Idle : GpsTrackingState
    data object Acquiring : GpsTrackingState
    data class Tracking(
        val latitude: Double,
        val longitude: Double,
        val accuracyMeters: Float,
        val speedKmh: Int,
        val updatedAt: String
    ) : GpsTrackingState
    data object PermissionDenied : GpsTrackingState
    data object LocationDisabled : GpsTrackingState
    data class Error(val message: String) : GpsTrackingState
}

/**
 * Streams real foreground GPS fixes using Google Play Services FusedLocationProviderClient.
 * Respects least-privilege permissions (no background location) and always reports actual hardware
 * coordinates — never generates synthetic coordinates when GPS is unavailable.
 */
class DeviceLocationTracker(context: Context) {
    private val appContext = context.applicationContext
    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    private val _state = MutableStateFlow<GpsTrackingState>(GpsTrackingState.Idle)
    val state: StateFlow<GpsTrackingState> = _state.asStateFlow()

    private var activeCallback: LocationCallback? = null
    private var onFixListener: ((GpsTrackingState.Tracking) -> Unit)? = null

    fun hasLocationPermission(): Boolean = hasForegroundLocationPermission(appContext)

    fun isLocationEnabled(): Boolean = isDeviceLocationEnabled(appContext)

    fun markPermissionDenied() {
        stop()
        _state.value = GpsTrackingState.PermissionDenied
    }

    @SuppressLint("MissingPermission")
    fun start(onFix: (GpsTrackingState.Tracking) -> Unit): Boolean {
        if (!hasLocationPermission()) {
            _state.value = GpsTrackingState.PermissionDenied
            return false
        }
        if (!isLocationEnabled()) {
            _state.value = GpsTrackingState.LocationDisabled
            return false
        }

        stop()
        onFixListener = onFix
        _state.value = GpsTrackingState.Acquiring

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3_000L)
            .setMinUpdateIntervalMillis(1_500L)
            .setMinUpdateDistanceMeters(2f)
            .setWaitForAccurateLocation(false)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                emitLocation(loc)
            }
        }
        activeCallback = callback

        return try {
            fusedClient.lastLocation
                .addOnSuccessListener { cached ->
                    if (cached != null && activeCallback === callback) {
                        emitLocation(cached)
                    }
                }
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
                .addOnFailureListener { err ->
                    _state.value = GpsTrackingState.Error(
                        err.localizedMessage ?: "Unable to start GPS location updates."
                    )
                }
            true
        } catch (sec: SecurityException) {
            _state.value = GpsTrackingState.PermissionDenied
            false
        } catch (err: Exception) {
            _state.value = GpsTrackingState.Error(
                err.localizedMessage ?: "GPS tracking error."
            )
            false
        }
    }

    fun stop() {
        activeCallback?.let { cb ->
            try {
                fusedClient.removeLocationUpdates(cb)
            } catch (_: Exception) {
                // Ignore if Play Services disconnected
            }
        }
        activeCallback = null
        onFixListener = null
        if (_state.value is GpsTrackingState.Acquiring || _state.value is GpsTrackingState.Tracking) {
            _state.value = GpsTrackingState.Idle
        }
    }

    private fun emitLocation(loc: Location) {
        val speedKmh = if (loc.hasSpeed()) (loc.speed * 3.6f).roundToInt().coerceAtLeast(0) else 0
        val fix = GpsTrackingState.Tracking(
            latitude = loc.latitude,
            longitude = loc.longitude,
            accuracyMeters = if (loc.hasAccuracy()) loc.accuracy else 0f,
            speedKmh = speedKmh,
            updatedAt = currentTimeLabel()
        )
        _state.value = fix
        onFixListener?.invoke(fix)
    }

    companion object {
        val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        fun hasForegroundLocationPermission(context: Context): Boolean {
            val fine = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            return fine || coarse
        }

        fun isDeviceLocationEnabled(context: Context): Boolean {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return false
            return manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }
    }
}
