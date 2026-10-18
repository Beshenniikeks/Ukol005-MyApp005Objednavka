package com.example.myapp005objednavkav2

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapp005objednavkav2.databinding.ActivitySummaryBinding

class SummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySummaryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.summaryRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Přijetí dat z Intentu
        val bike = intent.getStringExtra(EXTRA_BIKE) ?: "-"
        val price = intent.getStringExtra(EXTRA_PRICE) ?: "0"
        val fork = intent.getBooleanExtra(EXTRA_FORK, false)
        val saddle = intent.getBooleanExtra(EXTRA_SADDLE, false)
        val handlebar = intent.getBooleanExtra(EXTRA_HANDLEBAR, false)

        // Sestavení výsledného textového přehledu
        val options = buildList {
            if (fork) add(getString(R.string.option_fork))
            if (saddle) add(getString(R.string.option_saddle))
            if (handlebar) add(getString(R.string.option_handlebar))
        }

        binding.tvSummary.text = buildString {
            append(getString(R.string.summary_bike, bike)).append("\n\n")
            append(getString(R.string.summary_options)).append("\n")
            if (options.isEmpty()) {
                append("• ").append(getString(R.string.summary_no_options))
            } else {
                options.forEachIndexed { index, option ->
                    append("• ").append(option)
                    if (index < options.size - 1) append("\n")
                }
            }
        }

        // Вывод итоговой цены в отдельное поле
        binding.tvTotalPrice.text = getString(R.string.total_price_format, price)

        // Zpět k úpravě – ukončí aktivitu, výběr na hlavní obrazovce zůstane zachován
        binding.btnBack.setOnClickListener { finish() }
    }

    companion object {
        const val EXTRA_BIKE = "extra_bike"
        const val EXTRA_PRICE = "extra_price"
        const val EXTRA_FORK = "extra_fork"
        const val EXTRA_SADDLE = "extra_saddle"
        const val EXTRA_HANDLEBAR = "extra_handlebar"
    }
}
