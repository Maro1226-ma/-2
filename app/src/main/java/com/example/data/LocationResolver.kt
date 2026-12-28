package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val displayName: String,
    val isGpsAccurate: Boolean
)

/**
 * Resolves the user's real device location reliably across Android API 24–37+:
 * 1) Checks best fresh lastKnownLocation across GPS/Network/Passive providers
 * 2) Actively requests a live location fix (LocationManager.getCurrentLocation on API 30+,
 *    requestSingleUpdate on API 24–29) with a safe timeout
 * 3) Reverse-geocodes the coordinates to an Arabic city/region name (with safe coordinate fallback)
 */
object LocationResolver {

    @SuppressLint("MissingPermission")
    suspend fun resolveCurrentLocation(context: Context): ResolvedLocation? {
        val appContext = context.applicationContext
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val lastKnown = getBestLastKnownLocation(lm)
        val isLastFresh = lastKnown != null &&
            (System.currentTimeMillis() - lastKnown.time) < 10 * 60_000L

        val activeLocation = if (isLastFresh) {
            lastKnown
        } else {
            withTimeoutOrNull(12_000L) {
                requestLiveFix(appContext, lm)
            } ?: lastKnown
        } ?: return null

        val label = reverseGeocodeArabic(appContext, activeLocation.latitude, activeLocation.longitude)
            ?: "${"%.3f".format(Locale.US, activeLocation.latitude)}، ${"%.3f".format(Locale.US, activeLocation.longitude)}"

        return ResolvedLocation(
            latitude = activeLocation.latitude,
            longitude = activeLocation.longitude,
            displayName = label,
            isGpsAccurate = activeLocation.accuracy <= 250f
        )
    }

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lm.isLocationEnabled
        } else {
            runCatching {
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }.getOrDefault(false)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.time > best.time + 120_000L ||
                (kotlin.math.abs(loc.time - best.time) <= 120_000L && loc.accuracy < best.accuracy)
            ) {
                best = loc
            }
        }
        return best
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestLiveFix(context: Context, lm: LocationManager): Location? =
        suspendCancellableCoroutine { cont ->
            val enabledProviders = buildList {
                if (runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                    add(LocationManager.NETWORK_PROVIDER)
                }
                if (runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                    add(LocationManager.GPS_PROVIDER)
                }
            }
            if (enabledProviders.isEmpty()) {
                if (cont.isActive) cont.resume(null)
                return@suspendCancellableCoroutine
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val provider = enabledProviders.first()
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(provider, signal, context.mainExecutor) { location ->
                        if (cont.isActive) cont.resume(location)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            } else {
                var finished = false
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (!finished && cont.isActive) {
                            finished = true
                            runCatching { lm.removeUpdates(this) }
                            cont.resume(location)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                cont.invokeOnCancellation {
                    runCatching { lm.removeUpdates(listener) }
                }
                runCatching {
                    lm.requestSingleUpdate(enabledProviders.first(), listener, Looper.getMainLooper())
                }.onFailure {
                    if (!finished && cont.isActive) {
                        finished = true
                        cont.resume(null)
                    }
                }
            }
        }

    private suspend fun reverseGeocodeArabic(context: Context, lat: Double, lon: Double): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!Geocoder.isPresent()) return@runCatching null
                val geocoder = Geocoder(context, Locale("ar"))
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                val first = addresses?.firstOrNull() ?: return@runCatching null
                listOfNotNull(first.locality ?: first.subAdminArea ?: first.adminArea, first.countryName)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .joinToString("، ")
                    .ifBlank { null }
            }.getOrNull()
        }
}
