package com.example.domain

import java.time.LocalTime

/**
 * Domain PricingCalculator responsible for calculating upfront delivery fares.
 * Implements distance-based fares, weight-based rate multipliers, and conditional
 * peak-time surge detection based on time input.
 */
class PricingCalculator(
    private val baseBookingFee: Double = 800.0,
    private val peakSurgeAmount: Double = 350.0,
    private val instantExpressFee: Double = 300.0
) {

    /**
     * Result of a pricing calculation breakdown.
     */
    data class FareBreakdown(
        val baseBookingFee: Double,
        val weightKg: Double,
        val distanceKm: Double,
        val pricePerKm: Double,
        val distanceFare: Double,
        val isPeakHour: Boolean,
        val peakSurgeFee: Double,
        val expressSurcharge: Double,
        val totalFare: Double
    )

    /**
     * Determines whether a given hour (0..23) is within peak traffic rush hours.
     * Morning Peak: 7:00 AM - 9:59 AM (hours 7, 8, 9)
     * Evening Peak: 5:00 PM - 7:59 PM (hours 17, 18, 19)
     */
    fun isPeakHour(hourOfDay: Int): Boolean {
        return (hourOfDay in 7..9) || (hourOfDay in 17..19)
    }

    /**
     * Determines whether a given [LocalTime] falls within peak traffic rush hours.
     */
    fun isPeakHour(time: LocalTime): Boolean {
        return isPeakHour(time.hour)
    }

    /**
     * Calculates the rate per kilometer based on package weight brackets.
     * - Under or equal to 5kg: ₦120 / km
     * - 5kg to 20kg: ₦160 / km
     * - 20kg to 50kg: ₦220 / km
     * - Over 50kg: ₦300 / km
     */
    fun getPricePerKm(weightKg: Double): Double {
        val safeWeight = if (weightKg <= 0.0) 5.0 else weightKg
        return when {
            safeWeight <= 5.0 -> 120.0
            safeWeight <= 20.0 -> 160.0
            safeWeight <= 50.0 -> 220.0
            else -> 300.0
        }
    }

    /**
     * Computes the distance-based fare portion (`distanceKm * ratePerKm`).
     */
    fun calculateDistanceFare(distanceKm: Double, weightKg: Double): Double {
        val safeDistance = if (distanceKm <= 0.0) 1.0 else distanceKm
        val ratePerKm = getPricePerKm(weightKg)
        return safeDistance * ratePerKm
    }

    /**
     * Calculates the complete upfront fare breakdown.
     *
     * @param weightKg Payload weight in kg
     * @param distanceKm Route distance in kilometers
     * @param isInstantExpress Whether instant delivery option was chosen
     * @param timeInput Optional [LocalTime] for peak surge check. If null, [isPeakOverride] is used.
     * @param isPeakOverride Fallback boolean for peak time surge if timeInput is null.
     */
    fun calculateFare(
        weightKg: Double,
        distanceKm: Double,
        isInstantExpress: Boolean = false,
        timeInput: LocalTime? = null,
        isPeakOverride: Boolean = false
    ): FareBreakdown {
        val safeWeight = if (weightKg <= 0.0) 5.0 else weightKg
        val safeDistance = if (distanceKm <= 0.0) 1.0 else distanceKm

        val ratePerKm = getPricePerKm(safeWeight)
        val distanceFare = safeDistance * ratePerKm

        val isPeak = timeInput?.let { isPeakHour(it) } ?: isPeakOverride
        val surgeFee = if (isPeak) peakSurgeAmount else 0.0

        val expressFee = if (isInstantExpress) instantExpressFee else 0.0

        val total = baseBookingFee + distanceFare + surgeFee + expressFee

        return FareBreakdown(
            baseBookingFee = baseBookingFee,
            weightKg = safeWeight,
            distanceKm = safeDistance,
            pricePerKm = ratePerKm,
            distanceFare = distanceFare,
            isPeakHour = isPeak,
            peakSurgeFee = surgeFee,
            expressSurcharge = expressFee,
            totalFare = total
        )
    }

    companion object {
        val DEFAULT = PricingCalculator()
    }
}
