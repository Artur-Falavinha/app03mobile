package com.example.app03mobile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var textoSaldoReais: TextView
    private lateinit var textoSaldoDolares: TextView
    private lateinit var textoSaldoBitcoin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val telaPrincipal = findViewById<android.view.View>(R.id.main)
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

        textoSaldoReais = findViewById(R.id.textoSaldoReais)
        textoSaldoDolares = findViewById(R.id.textoSaldoDolares)
        textoSaldoBitcoin = findViewById(R.id.textoSaldoBitcoin)

        findViewById<Button>(R.id.botaoConverterRecursos).setOnClickListener {
            startActivity(Intent(this, ConverterActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        atualizarSaldos()
    }

    private fun atualizarSaldos() {
        textoSaldoReais.text = "Reais: ${Moeda.REAL.formatar(CarteiraUsuario.obterSaldo(Moeda.REAL))}"
        textoSaldoDolares.text = "Dólares: ${Moeda.DOLAR.formatar(CarteiraUsuario.obterSaldo(Moeda.DOLAR))}"
        textoSaldoBitcoin.text = "Bitcoin: ${Moeda.BITCOIN.formatar(CarteiraUsuario.obterSaldo(Moeda.BITCOIN))}"
    }
}
