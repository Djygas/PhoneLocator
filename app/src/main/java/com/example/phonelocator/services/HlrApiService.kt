package com.example.phonelocator.services

import com.example.phonelocator.models.GeoLocationResponse
import com.example.phonelocator.models.HlrResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/**
 * Retrofit API сервис для HLR-запросов и геолокации.
 * Поддерживает несколько провайдеров API.
 */
interface HlrApiService {

    /**
     * HLR-запрос: получить оператора и статус номера
     * @param phoneNumber Номер телефона в формате E.164
     * @param apiKey API ключ провайдера
     */
    @GET("hlr/lookup")
    fun lookupHlr(
        @Query("msisdn") phoneNumber: String,
        @Header("X-API-Key") apiKey: String
    ): Call<HlrResponse>

    /**
     * Геолокация по номеру телефона (приблизительная по коду региона)
     */
    @GET("geo/lookup")
    fun lookupGeo(
        @Query("msisdn") phoneNumber: String,
        @Header("X-API-Key") apiKey: String
    ): Call<GeoLocationResponse>
}