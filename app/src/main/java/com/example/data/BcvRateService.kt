package com.example.data

import androidx.annotation.Keep
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

@Keep
@JsonClass(generateAdapter = true)
data class BcvDollarResponse(
    val fuente: String? = null,
    val nombre: String? = null,
    val compra: Double? = null,
    val venta: Double? = null,
    val promedio: Double? = null,
    val fechaActualizacion: String? = null
)

interface BcvRateApi {
    @GET("v1/dolares/oficial")
    suspend fun getOfficialDollarRate(): BcvDollarResponse
}

class BcvRateRepository(
    private val api: BcvRateApi = defaultApi
) {
    suspend fun fetchOfficialRate(): Result<Double> = try {
        val response = api.getOfficialDollarRate()
        val rate = response.promedio?.takeIf { it > 0.0 }
            ?: response.venta?.takeIf { it > 0.0 }
            ?: response.compra?.takeIf { it > 0.0 }
            ?: error("Tasa BCV vacía")
        Result.success(rate)
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    companion object {
        private const val BASE_URL = "https://ve.dolarapi.com/"

        private val okHttpClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()
        }

        private val moshi: Moshi by lazy {
            Moshi.Builder().build()
        }

        private val defaultApi: BcvRateApi by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(BcvRateApi::class.java)
        }
    }
}
