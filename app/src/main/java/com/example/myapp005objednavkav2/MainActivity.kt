package com.example.myapp005objednavkav2

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapp005objednavkav2.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // ViewBinding místo findViewById
    private lateinit var binding: ActivityMainBinding

    private var totalPrice = 0
    private var currentBikeResId = 0
    private var imageLoadJob: Job? = null

    // Mezipaměť dekódovaných obrázků pro okamžité přepínání bez záseků UI
    private val bitmapCache = HashMap<Int, Bitmap>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Lambda výrazy – dynamický přepočet ceny při každé změně
        binding.rgBikes.setOnCheckedChangeListener { _, _ -> updateOrderSummary() }
        binding.cbFork.setOnCheckedChangeListener { _, _ -> updateOrderSummary() }
        binding.cbSaddle.setOnCheckedChangeListener { _, _ -> updateOrderSummary() }
        binding.cbHandlebar.setOnCheckedChangeListener { _, _ -> updateOrderSummary() }

        // Odeslání výběru a ceny na druhou obrazovku pomocí Intentu
        binding.btnOrder.setOnClickListener {
            updateOrderSummary()
            val intent = Intent(this, SummaryActivity::class.java).apply {
                putExtra(SummaryActivity.EXTRA_BIKE, selectedBikeName())
                putExtra(SummaryActivity.EXTRA_PRICE, formatPrice(totalPrice))
                putExtra(SummaryActivity.EXTRA_FORK, binding.cbFork.isChecked)
                putExtra(SummaryActivity.EXTRA_SADDLE, binding.cbSaddle.isChecked)
                putExtra(SummaryActivity.EXTRA_HANDLEBAR, binding.cbHandlebar.isChecked)
            }
            startActivity(intent)
        }

        updateOrderSummary()
    }

    private fun formatPrice(price: Int): String =
        NumberFormat.getNumberInstance(Locale.getDefault()).format(price)

    private fun selectedBikeName(): String = when (binding.rgBikes.checkedRadioButtonId) {
        binding.rbBike1.id -> getString(R.string.bike_oiz_m10)
        binding.rbBike2.id -> getString(R.string.bike_oiz_m20)
        binding.rbBike3.id -> getString(R.string.bike_oiz_m30)
        else -> "-"
    }

    private fun updateOrderSummary() {
        var price = 0
        val summaryLines = mutableListOf<String>()

        val selectedBikeResId = when (binding.rgBikes.checkedRadioButtonId) {
            binding.rbBike1.id -> {
                price += PRICE_M10
                summaryLines.add(getString(R.string.item_format, getString(R.string.bike_oiz_m10), formatPrice(PRICE_M10)))
                R.drawable.kolo1
            }
            binding.rbBike2.id -> {
                price += PRICE_M20
                summaryLines.add(getString(R.string.item_format, getString(R.string.bike_oiz_m20), formatPrice(PRICE_M20)))
                R.drawable.kolo2
            }
            binding.rbBike3.id -> {
                price += PRICE_M30
                summaryLines.add(getString(R.string.item_format, getString(R.string.bike_oiz_m30), formatPrice(PRICE_M30)))
                R.drawable.kolo3
            }
            else -> 0
        }

        // Načítat obrázek pouze pokud se vybrané kolo skutečně změnilo
        if ((selectedBikeResId != 0) && (selectedBikeResId != currentBikeResId)) {
            currentBikeResId = selectedBikeResId
            loadBikeImageAsync(selectedBikeResId)
        }

        if (binding.cbFork.isChecked) {
            price += PRICE_FORK
            summaryLines.add(getString(R.string.item_format, getString(R.string.option_fork), formatPrice(PRICE_FORK)))
        }
        if (binding.cbSaddle.isChecked) {
            price += PRICE_SADDLE
            summaryLines.add(getString(R.string.item_format, getString(R.string.option_saddle), formatPrice(PRICE_SADDLE)))
        }
        if (binding.cbHandlebar.isChecked) {
            price += PRICE_HANDLEBAR
            summaryLines.add(getString(R.string.item_format, getString(R.string.option_handlebar), formatPrice(PRICE_HANDLEBAR)))
        }

        totalPrice = price

        binding.tvOrder.text = buildString {
            append(getString(R.string.order_summary_title)).append("\n")
            summaryLines.forEach { append(it).append("\n") }
            append("-----------------------------------\n")
            append(getString(R.string.total_price_format, formatPrice(totalPrice)))
        }
    }

    private fun loadBikeImageAsync(resId: Int) {
        val cached = bitmapCache[resId]
        if (cached != null) {
            binding.ivBike.setImageBitmap(cached)
            return
        }

        imageLoadJob?.cancel()
        imageLoadJob = lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                decodeSampledBitmapFromResource(resId)
            }
            if (bitmap != null) {
                bitmapCache[resId] = bitmap
                binding.ivBike.setImageBitmap(bitmap)
            }
        }
    }

    private fun decodeSampledBitmapFromResource(resId: Int): Bitmap? {
        val reqWidth = 1000
        val reqHeight = 1000
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeResource(resources, resId, options)

            var sampleSize = 1
            if ((options.outHeight > reqHeight) || (options.outWidth > reqWidth)) {
                val halfHeight = options.outHeight / 2
                val halfWidth = options.outWidth / 2
                while (((halfHeight / sampleSize) >= reqHeight) && ((halfWidth / sampleSize) >= reqWidth)) {
                    sampleSize *= 2
                }
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            BitmapFactory.decodeResource(resources, resId, decodeOptions)
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val PRICE_M10 = 120000
        const val PRICE_M20 = 95000
        const val PRICE_M30 = 75000
        const val PRICE_FORK = 12000
        const val PRICE_SADDLE = 3500
        const val PRICE_HANDLEBAR = 4500
    }
}
