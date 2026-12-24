package com.example.memorina_mp

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // картинки лицевых сторон
    private val faces = listOf(
        R.drawable.card_1, R.drawable.card_2, R.drawable.card_3, R.drawable.card_4,
        R.drawable.card_5, R.drawable.card_6, R.drawable.card_7, R.drawable.card_8
    )
    private val columns = 4

    private var firstCard: ImageView? = null // первая открытая карта
    private var openCardsCount = 0 // открытые карты
    private var pairsLeft = faces.size // пар осталось

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL

        // каждая картинка берется дважды и перемешивается
        val deck = (faces + faces).shuffled()
        val margin = (4 * resources.displayMetrics.density).toInt()

        for (rowCards in deck.chunked(columns)) {
            val row = LinearLayout(this)
            layout.addView(row, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

            for (face in rowCards) {
                val card = ImageView(this).apply {
                    setImageResource(R.drawable.card_back)
                    tag = face
                    setOnClickListener(colorListener)
                }
                // карты делят ширину ряда поровну
                val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                params.setMargins(margin, margin, margin, margin)
                row.addView(card, params)
            }
        }
        setContentView(layout)
    }

    private val colorListener = View.OnClickListener { view ->
        val card = view as ImageView
        when (openCardsCount) {
            0 -> { // первая карта
                openCard(card)
                firstCard = card
                openCardsCount = 1
            }
            1 -> { // вторая карта
                val first = firstCard ?: return@OnClickListener
                openCard(card)
                openCardsCount = 2
                lifecycleScope.launch { checkCards(first, card) }
            }
        }
    }

    // показать лицевую сторону
    private fun openCard(card: ImageView) {
        card.setImageResource(card.tag as Int)
        card.isClickable = false
    }

    // вернуть рубашку
    private fun closeCard(card: ImageView) {
        card.setImageResource(R.drawable.card_back)
        card.isClickable = true
    }

    // одинаковые карты убираются, а разные возвращаются
    private suspend fun checkCards(first: ImageView, second: ImageView) {
        if (first.tag == second.tag) {
            delay(500)
            first.visibility = View.INVISIBLE
            second.visibility = View.INVISIBLE
            pairsLeft--
        } else {
            delay(1000)
            closeCard(first)
            closeCard(second)
        }
        firstCard = null
        openCardsCount = 0

        // победа
        if (pairsLeft == 0) showWinDialog()
    }

    // экран выигрыша
    private fun showWinDialog() {
        AlertDialog.Builder(this)
            .setTitle("ПОБЕДА!")
            .setMessage("Все пары найдены.")
            .setPositiveButton("Играть снова") { _, _ -> recreate() }
            .setCancelable(false)
            .show()
    }
}
