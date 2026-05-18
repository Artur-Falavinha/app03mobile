package com.example.app03mobile

import com.google.gson.annotations.SerializedName

data class CotacaoResposta(
    @SerializedName("bid")
    val compra: String?,
    @SerializedName("ask")
    val venda: String?
)
