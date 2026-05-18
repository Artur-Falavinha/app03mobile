package com.example.app03mobile

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

enum class Moeda(
    val codigo: String,
    val descricao: String,
    private val casasDecimais: Int
) {
    REAL("BRL", "Real", 2),
    DOLAR("USD", "Dólar", 2),
    BITCOIN("BTC", "Bitcoin", 6);

    fun formatar(valor: BigDecimal): String {
        val valorAjustado = ajustarEscala(valor)

        return when (this) {
            REAL -> NumberFormat.getCurrencyInstance(LOCALIDADE_BRASIL).format(valorAjustado)
            DOLAR -> "$ " + formatarDecimal(valorAjustado, 2)
            BITCOIN -> "BTC " + formatarDecimal(valorAjustado, 6)
        }
    }

    fun ajustarEscala(valor: BigDecimal): BigDecimal {
        return valor.setScale(casasDecimais, RoundingMode.HALF_UP)
    }

    override fun toString(): String {
        return "$descricao ($codigo)"
    }

    private fun formatarDecimal(valor: BigDecimal, casas: Int): String {
        val formato = NumberFormat.getNumberInstance(LOCALIDADE_BRASIL)
        formato.minimumFractionDigits = casas
        formato.maximumFractionDigits = casas
        return formato.format(valor)
    }

    private companion object {
        val LOCALIDADE_BRASIL: Locale = Locale.forLanguageTag("pt-BR")
    }
}
