package com.example.app03mobile

import java.math.BigDecimal
import java.math.MathContext

class ServicoConversaoMoeda(
    private val api: AwesomeApi
) {
    suspend fun converter(origem: Moeda, destino: Moeda, valor: BigDecimal): BigDecimal {
        val taxa = obterTaxa(origem, destino)
        return valor.multiply(taxa, MathContext.DECIMAL64)
    }

    private suspend fun obterTaxa(origem: Moeda, destino: Moeda): BigDecimal {
        if (origem == destino) {
            return BigDecimal.ONE
        }

        obterTaxaDireta(origem, destino)?.let { return it }

        val moedaAuxiliar = Moeda.REAL
        val taxaOrigemAuxiliar = obterTaxaDireta(origem, moedaAuxiliar)
            ?: throw IllegalStateException("Cotação indisponível para ${origem.codigo}-${moedaAuxiliar.codigo}")
        val taxaAuxiliarDestino = obterTaxaDireta(moedaAuxiliar, destino)
            ?: throw IllegalStateException("Cotação indisponível para ${moedaAuxiliar.codigo}-${destino.codigo}")

        return taxaOrigemAuxiliar.multiply(taxaAuxiliarDestino, MathContext.DECIMAL64)
    }

    private suspend fun obterTaxaDireta(origem: Moeda, destino: Moeda): BigDecimal? {
        if (origem == destino) {
            return BigDecimal.ONE
        }

        buscarCotacao(origem, destino)?.let { return it }
        return buscarCotacao(destino, origem)?.let { BigDecimal.ONE.divide(it, MathContext.DECIMAL64) }
    }

    private suspend fun buscarCotacao(origem: Moeda, destino: Moeda): BigDecimal? {
        return runCatching {
            val resposta = api.buscarCotacao("${origem.codigo}-${destino.codigo}")
            val chave = "${origem.codigo}${destino.codigo}"
            val cotacao = resposta[chave] ?: resposta.values.firstOrNull()
            cotacao?.compra?.toBigDecimalOrNull() ?: cotacao?.venda?.toBigDecimalOrNull()
        }.getOrNull()
    }
}
