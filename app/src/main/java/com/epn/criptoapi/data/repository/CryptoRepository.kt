package com.epn.criptoapi.data.repository

import com.epn.criptoapi.data.api.RetrofitClient
import com.epn.criptoapi.data.model.Crypto
import com.epn.criptoapi.data.model.CryptoDetail
import com.epn.criptoapi.data.model.TrendingCoin

class CryptoRepository {

    // 🔑 Reemplaza por tu API key (o deja esta si te funciona)
    private val apiKey = "CG-cwRPrUKgAUQa5DakS1PS7WMV"

    suspend fun getCryptoList(page: Int = 1): Result<List<Crypto>> {
        return try {
            val response = RetrofitClient.api.getCryptoList(
                vsCurrency = "usd",
                order = "market_cap_desc",
                perPage = 50,
                page = page,
                apiKey = apiKey
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchCrypto(ids: String): Result<List<Crypto>> {
        return try {
            val response = RetrofitClient.api.searchCrypto(
                vsCurrency = "usd",
                ids = ids,
                apiKey = apiKey
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTrendingCryptos(): Result<List<TrendingCoin>> {
        return try {
            val response = RetrofitClient.api.getTrendingCryptos(apiKey = apiKey)
            val trendingCoins = response.coins.map { it.item }
            Result.success(trendingCoins)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCryptoDetail(id: String): Result<CryptoDetail> {
        return try {
            val response = RetrofitClient.api.getCryptoDetail(
                id = id,
                apiKey = apiKey
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
