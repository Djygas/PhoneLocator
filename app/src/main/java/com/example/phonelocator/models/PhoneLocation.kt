package com.example.phonelocator.models

import com.google.gson.annotations.SerializedName

/**
 * Модель данных результата поиска геопозиции по номеру телефона
 */
data class PhoneLocation(
    @SerializedName("phone_number") val phoneNumber: String = "",
    @SerializedName("formatted_number") val formattedNumber: String = "",
    @SerializedName("operator") val operator: String = "",
    @SerializedName("operator_code") val operatorCode: String = "",
    @SerializedName("region") val region: String = "",
    @SerializedName("latitude") val latitude: Double = 0.0,
    @SerializedName("longitude") val longitude: Double = 0.0,
    @SerializedName("address") val address: String = "",
    @SerializedName("country") val country: String = "Россия",
    @SerializedName("city") val city: String = "",
    @SerializedName("time_zone") val timeZone: String = "",
    @SerializedName("search_timestamp") val searchTimestamp: String = "",
    @SerializedName("accuracy") val accuracy: String = "Приблизительная",
    @SerializedName("carrier_type") val carrierType: String = "",
    @SerializedName("portability") val portability: Boolean = false
) {
    fun getFormattedCoordinates(): String =
        String.format("%.6f° N, %.6f° E", latitude, longitude)

    fun isValid(): Boolean =
        latitude != 0.0 && longitude != 0.0 && phoneNumber.isNotEmpty()

    fun getMapUrl(): String = "https://www.google.com/maps?q=$latitude,$longitude"
}

/**
 * Модель ответа API для HLR-запроса
 */
data class HlrResponse(
    @SerializedName("status") val status: String = "",
    @SerializedName("msisdn") val msisdn: String = "",
    @SerializedName("country") val country: String = "",
    @SerializedName("country_code") val countryCode: Int = 0,
    @SerializedName("network") val network: String = "",
    @SerializedName("network_code") val networkCode: Int = 0,
    @SerializedName("portability") val portability: Boolean = false,
    @SerializedName("reachable") val reachable: Boolean = false,
    @SerializedName("roaming") val roaming: Boolean = false,
    @SerializedName("error") val error: String? = null
)

/**
 * Модель ответа API для геолокации
 */
data class GeoLocationResponse(
    @SerializedName("status") val status: String = "",
    @SerializedName("lat") val latitude: Double = 0.0,
    @SerializedName("lng") val longitude: Double = 0.0,
    @SerializedName("address") val address: String = "",
    @SerializedName("city") val city: String = "",
    @SerializedName("region") val region: String = "",
    @SerializedName("country") val country: String = "",
    @SerializedName("postcode") val postcode: String = "",
    @SerializedName("timezone") val timezone: String = "",
    @SerializedName("error") val error: String? = null
)