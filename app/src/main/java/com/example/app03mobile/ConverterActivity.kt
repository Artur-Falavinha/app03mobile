package com.example.app03mobile

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.lifecycleScope
import java.math.BigDecimal

class ConverterActivity : AppCompatActivity() {
    private val servicoConversao = ServicoConversaoMoeda(RetrofitFactory.awesomeApi)

    private lateinit var spinnerMoedaOrigem: Spinner
    private lateinit var spinnerMoedaDestino: Spinner
    private lateinit var campoValor: EditText
    private lateinit var barraProgresso: ProgressBar
    private lateinit var botaoConverter: Button
    private lateinit var botaoVoltar: Button
    private lateinit var textoResultado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_converter)
        val telaPrincipal = findViewById<View>(R.id.main)
        val paddingEsquerdo = telaPrincipal.paddingLeft
        val paddingSuperior = telaPrincipal.paddingTop
        val paddingDireito = telaPrincipal.paddingRight
        val paddingInferior = telaPrincipal.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(telaPrincipal) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                paddingEsquerdo + systemBars.left,
                paddingSuperior + systemBars.top,
                paddingDireito + systemBars.right,
                paddingInferior + systemBars.bottom
            )
            insets
        }

        vincularComponentes()
        configurarSpinners()
        configurarAcoes()
    }

    private fun vincularComponentes() {
        spinnerMoedaOrigem = findViewById(R.id.spinnerMoedaOrigem)
        spinnerMoedaDestino = findViewById(R.id.spinnerMoedaDestino)
        campoValor = findViewById(R.id.campoValor)
        barraProgresso = findViewById(R.id.barraProgresso)
        botaoConverter = findViewById(R.id.botaoConverter)
        botaoVoltar = findViewById(R.id.botaoVoltar)
        textoResultado = findViewById(R.id.textoResultado)
    }

    private fun configurarSpinners() {
        val moedas = Moeda.entries.toList()
        val adaptador = ArrayAdapter(this, android.R.layout.simple_spinner_item, moedas)
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerMoedaOrigem.adapter = adaptador
        spinnerMoedaDestino.adapter = adaptador
        spinnerMoedaDestino.setSelection(1)
    }

    private fun configurarAcoes() {
        botaoConverter.setOnClickListener {
            converter()
        }

        botaoVoltar.setOnClickListener {
            finish()
        }
    }

    private fun converter() {
        val origem = spinnerMoedaOrigem.selectedItem as Moeda
        val destino = spinnerMoedaDestino.selectedItem as Moeda
        val valor = lerValorInformado()

        if (origem == destino) {
            mostrarErro("Selecione moedas diferentes.")
            return
        }

        if (valor == null || valor <= BigDecimal.ZERO) {
            mostrarErro("Informe um valor maior que zero.")
            return
        }

        if (!CarteiraUsuario.possuiSaldo(origem, valor)) {
            mostrarErro("Saldo insuficiente em ${origem.descricao}.")
            return
        }

        executarConversao(origem, destino, origem.ajustarEscala(valor))
    }

    private fun executarConversao(origem: Moeda, destino: Moeda, valorOrigem: BigDecimal) {
        lifecycleScope.launch(Dispatchers.Main) {
            definirCarregamento(true)

            runCatching {
                withContext(Dispatchers.IO) {
                    servicoConversao.converter(origem, destino, valorOrigem)
                }
            }.onSuccess { valorConvertido ->
                val valorDestino = destino.ajustarEscala(valorConvertido)
                CarteiraUsuario.movimentar(origem, destino, valorOrigem, valorDestino)
                textoResultado.text = "${origem.formatar(valorOrigem)} = ${destino.formatar(valorDestino)}"
            }.onFailure {
                mostrarErro("Não foi possível obter a cotação atual.")
            }

            definirCarregamento(false)
        }
    }

    private fun lerValorInformado(): BigDecimal? {
        val texto = campoValor.text.toString().trim()
        if (texto.isBlank()) {
            return null
        }

        val valorNormalizado = if (texto.contains(",")) {
            texto.replace(".", "").replace(",", ".")
        } else {
            texto
        }

        return valorNormalizado.toBigDecimalOrNull()
    }

    private fun definirCarregamento(carregando: Boolean) {
        barraProgresso.visibility = if (carregando) View.VISIBLE else View.GONE
        botaoConverter.isEnabled = !carregando
        botaoVoltar.isEnabled = !carregando
        spinnerMoedaOrigem.isEnabled = !carregando
        spinnerMoedaDestino.isEnabled = !carregando
        campoValor.isEnabled = !carregando
    }

    private fun mostrarErro(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
    }
}
