package com.trueskill.hrms.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/** A captured GPS fix plus the reverse-geocoded full address (when resolvable). */
data class Coordinates(val lat: Double, val lng: Double, val address: String? = null)

/**
 * Fetches the device's current location for attendance stamping.
 * Returns null when permission is missing or no fix is available — callers
 * should treat location as best-effort and still allow the action to proceed.
 */
@Singleton
class LocationProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun current(): Coordinates? {
        if (!hasPermission()) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        val fix: Pair<Double, Double>? = try {
            // Try a fresh high-accuracy fix first.
            val fresh = suspendCancellableCoroutine<Pair<Double, Double>?> { cont ->
                val cts = CancellationTokenSource()
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                    .addOnSuccessListener { loc -> cont.resume(loc?.let { it.latitude to it.longitude }) }
                    .addOnFailureListener { cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            }
            // Fall back to the last cached fix if a fresh one isn't available.
            fresh ?: suspendCancellableCoroutine { cont ->
                client.lastLocation
                    .addOnSuccessListener { loc -> cont.resume(loc?.let { it.latitude to it.longitude }) }
                    .addOnFailureListener { cont.resume(null) }
            }
        } catch (e: Exception) {
            null
        }
        val (lat, lng) = fix ?: return null
        return Coordinates(lat, lng, reverseGeocode(lat, lng))
    }

    /** Resolves a full, human-readable address for the coordinates (best-effort). */
    @Suppress("DEPRECATION")
    private fun reverseGeocode(lat: Double, lng: Double): String? = try {
        if (!Geocoder.isPresent()) {
            null
        } else {
            Geocoder(context, Locale.getDefault())
                .getFromLocation(lat, lng, 1)
                ?.firstOrNull()
                ?.getAddressLine(0)
        }
    } catch (e: Exception) {
        null
    }
}
