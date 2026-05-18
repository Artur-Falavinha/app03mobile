package com.example.app03mobile

import java.math.BigDecimal

object CarteiraUsuario {
    private val saldos = mutableMapOf(
        Moeda.REAL to BigDecimal("100000.00"),
        Moeda.DOLAR to BigDecimal("50000.00"),
        Moeda.BITCOIN to BigDecimal("0.500000")
    )

    fun obterSaldo(moeda: Moeda): BigDecimal {
        return saldos.getValue(moeda)
    }

    fun possuiSaldo(moeda: Moeda, valor: BigDecimal): Boolean {
        return obterSaldo(moeda) >= valor
    }

    fun movimentar(origem: Moeda, destino: Moeda, valorOrigem: BigDecimal, valorDestino: BigDecimal) {
        saldos[origem] = origem.ajustarEscala(obterSaldo(origem).subtract(valorOrigem))
        saldos[destino] = destino.ajustarEscala(obterSaldo(destino).add(valorDestino))
    }
}
