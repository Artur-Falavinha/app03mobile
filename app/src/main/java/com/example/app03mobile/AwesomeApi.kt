package com.example.app03mobile

import retrofit2.http.GET
import retrofit2.http.Path

interface AwesomeApi {
    @GET("last/{parMoedas}")
    suspend fun buscarCotacao(@Path("parMoedas") parMoedas: String): Map<String, CotacaoResposta>
}
