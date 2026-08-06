package com.example.data

import java.time.LocalTime

/**
 * Backend-side pricing engine for logistics and express delivery fare calculations.
 * Analyzes trip distance, weight-influenced per-km rates, and conditionally applies
 * peak-hour surge charges.
 */
object PricingEngine {

    const val BASE_BOOKING_FEE: Double = 800.0
    const val DEFAULT_DISTANCE_KM: Double = 14.5
    const val INSTANT_EXPRESS_SURCHARGE: Double = 300.0
    const val PEAK_SURGE_AMOUNT: Double = 350.0

    /**
     * Data class holding the complete pricing calculation result.
     */
    data class PricingResult(
        val baseBookingFee: Double,
        val weightKg: Double,
        val distanceKm: Double,
        val pricePerKm: Double,
        val distanceFare: Double,
        val isPeakHour: Boolean,
        val peakSurgeFee: Double,
        val expressSurcharge: Double,
        val totalUpfrontFare: Double
    )

    /**
     * Checks whether a given hour of day (0..23) falls within peak traffic rush hours.
     * Peak hours: Morning rush (7 AM - 10 AM) and Evening rush (5 PM - 8 PM).
     */
    fun isPeakTime(hourOfDay: Int): Boolean {
        return (hourOfDay in 7..9) || (hourOfDay in 17..19)
    }

    /**
     * Overload for [isPeakTime] accepting a [LocalTime] instance.
     */
    fun isPeakTime(time: LocalTime): Boolean {
        return isPeakTime(time.hour)
    }

    /**
     * Calculates the per-kilometer rate influenced directly by package weight class.
     */
    fun calculatePricePerKm(weightKg: Double): Double {
        val weight = if (weightKg <= 0.0) 5.0 else weightKg
        return when {
            weight <= 5.0 -> 120.0   // Light parcel: ₦120 / km
            weight <= 20.0 -> 160.0  // Medium cargo: ₦160 / km
            weight <= 50.0 -> 220.0  // Heavy freight: ₦220 / km
            else -> 300.0            // Extra heavy payload: ₦300 / km
        }
    }

    /**
     * Computes the total upfront fare dynamically on the backend.
     *
     * @param weightKg Package payload weight in kilograms
     * @param distanceKm Route distance in kilometers
     * @param deliveryType Delivery service tier ("INSTANT" or "SAME_DAY")
     * @param hourOfDay Current hour of day (0..23) for automatic peak check, or null
     * @param forcedPeak Manual boolean override for peak surge when hourOfDay is null
     */
    fun calculateUpfrontFare(
        weightKg: Double,
        distanceKm: Double = DEFAULT_DISTANCE_KM,
        deliveryType: String = "SAME_DAY",
        hourOfDay: Int? = null,
        forcedPeak: Boolean = false
    ): PricingResult {
        val effectiveWeight = if (weightKg <= 0.0) 5.0 else weightKg
        val effectiveDistance = if (distanceKm <= 0.0) 1.0 else distanceKm

        // 1. Weight influences price per distance
        val pricePerKm = calculatePricePerKm(effectiveWeight)

        // 2. Distance-based fare calculation
        val distanceFare = effectiveDistance * pricePerKm

        // 3. Conditional peak-time surge check
        val isPeak = hourOfDay?.let { isPeakTime(it) } ?: forcedPeak
        val peakSurgeFee = if (isPeak) PEAK_SURGE_AMOUNT else 0.0

        // 4. Express service tier surcharge
        val expressSurcharge = if (deliveryType.equals("INSTANT", ignoreCase = true)) {
            INSTANT_EXPRESS_SURCHARGE
        } else {
            0.0
        }

        // 5. Guaranteed total upfront fare
        val totalFare = BASE_BOOKING_FEE + distanceFare + peakSurgeFee + expressSurcharge

        return PricingResult(
            baseBookingFee = BASE_BOOKING_FEE,
            weightKg = effectiveWeight,
            distanceKm = effectiveDistance,
            pricePerKm = pricePerKm,
            distanceFare = distanceFare,
            isPeakHour = isPeak,
            peakSurgeFee = peakSurgeFee,
            expressSurcharge = expressSurcharge,
            totalUpfrontFare = totalFare
        )
    }
}
