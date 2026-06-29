package com.kuis.kuisapp

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import coil.load
import coil.transform.RoundedCornersTransformation
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var questions: List<Question>
    private var currentQuestionIndex = 0
    private var score = 0

    // UI Components
    private lateinit var tvQuestion: TextView
    private lateinit var ivQuestion: ImageView
    private lateinit var tvScore: TextView
    private lateinit var tvProgress: TextView
    private lateinit var btnRestart: MaterialButton
    private lateinit var layoutOptions: View
    private lateinit var cardQuestion: MaterialCardView
    private lateinit var cardFeedback: MaterialCardView
    private lateinit var tvFeedbackEmoji: TextView
    private lateinit var tvFeedbackText: TextView
    private lateinit var buttons: List<MaterialButton>

    // Pool Pertanyaan Umum
    private val generalQuestions = listOf(
        Question("Siapa presiden pertama Indonesia?", listOf("Soekarno", "Hatta", "Soeharto", "Jokowi"), 0, "soekarno"),
        Question("Apa nama samudera terluas di dunia?", listOf("Hindia", "Atlantik", "Pasifik", "Arktik"), 2, "ocean"),
        Question("Negara mana yang terkenal dengan Menara Eiffel?", listOf("Italia", "Jerman", "Inggris", "Prancis"), 3, "eiffel"),
        Question("Hewan apa yang dikenal sebagai Raja Hutan?", listOf("Singa", "Gajah", "Harimau", "Beruang"), 0, "lion"),
        Question("Planet manakah yang dijuluki Planet Merah?", listOf("Venus", "Mars", "Jupiter", "Saturnus"), 1, "mars"),
        Question("Ibu kota dari negara Jepang adalah?", listOf("Seoul", "Beijing", "Tokyo", "Bangkok"), 2, "tokyo"),
        Question("Menara miring ini berada di negara?", listOf("Spanyol", "Yunani", "Italia", "Mesir"), 2, "pisa"),
        Question("Buah apakah ini?", listOf("Apel", "Jeruk", "Mangga", "Pisang"), 0, "apple"),
        Question("Bangunan bersejarah di India ini bernama?", listOf("Taj Mahal", "Borobudur", "Pyramida", "Colosseum"), 0, "tajmahal"),
        Question("Alat musik tradisional Jawa ini bernama?", listOf("Angklung", "Gamelan", "Suling", "Sasando"), 1, "gamelan"),
        Question("Ikan tercepat di laut adalah?", listOf("Hiu", "Lumba-lumba", "Sailfish", "Paus"), 2, "sailfish"),
        Question("Benua terkecil di dunia adalah?", listOf("Asia", "Eropa", "Australia", "Afrika"), 2, "australia"),
        Question("Gunung tertinggi di dunia?", listOf("Everest", "Fuji", "Semeru", "Kilimanjaro"), 0, "everest"),
        Question("Mata uang negara Amerika Serikat?", listOf("Euro", "Yen", "Dollar", "Rupiah"), 2, "dollar"),
        Question("Siapa penemu lampu pijar?", listOf("Einstein", "Tesla", "Edison", "Newton"), 2, "bulb")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi Views
        tvQuestion = findViewById(R.id.tvQuestion)
        ivQuestion = findViewById(R.id.ivQuestion)
        tvScore = findViewById(R.id.tvScore)
        tvProgress = findViewById(R.id.tvProgress)
        btnRestart = findViewById(R.id.btnRestart)
        layoutOptions = findViewById(R.id.layoutOptions)
        cardQuestion = findViewById(R.id.cardQuestion)
        cardFeedback = findViewById(R.id.cardFeedback)
        tvFeedbackEmoji = findViewById(R.id.tvFeedbackEmoji)
        tvFeedbackText = findViewById(R.id.tvFeedbackText)

        buttons = listOf(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3),
            findViewById(R.id.btnOption4)
        )

        setupGame()

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener { checkAnswer(index) }
        }

        btnRestart.setOnClickListener { setupGame() }
    }

    private fun setupGame() {
        score = 0
        currentQuestionIndex = 0
        questions = (generalQuestions.shuffled().take(7) + generateMathQuestions(3)).shuffled()
        
        layoutOptions.visibility = View.VISIBLE
        cardQuestion.visibility = View.VISIBLE
        btnRestart.visibility = View.GONE
        cardFeedback.visibility = View.GONE
        
        updateScoreUI()
        displayQuestion()
    }

    private fun generateMathQuestions(count: Int): List<Question> {
        val list = mutableListOf<Question>()
        repeat(count) {
            val a = Random.nextInt(10, 50)
            val b = Random.nextInt(10, 50)
            val result = a + b
            val options = mutableListOf(result.toString())
            while (options.size < 4) {
                val wrong = result + Random.nextInt(-15, 15)
                if (wrong.toString() !in options && wrong >= 0) {
                    options.add(wrong.toString())
                }
            }
            options.shuffle()
            // Memberikan keyword "math" agar soal matematika memiliki gambar otomatis
            list.add(Question("Berapakah hasil dari $a + $b?", options, options.indexOf(result.toString()), "math"))
        }
        return list
    }

    private fun displayQuestion() {
        val q = questions[currentQuestionIndex]
        tvQuestion.text = q.text
        tvProgress.text = "${currentQuestionIndex + 1} / ${questions.size}"
        
        if (q.keyword != null) {
            ivQuestion.visibility = View.VISIBLE
            
            // Tambahkan lock acak agar gambar selalu baru dan tidak cache
            val randomSeed = Random.nextInt(1000)
            val autoUrl = "https://loremflickr.com/600/400/${q.keyword}?lock=$randomSeed"
            
            ivQuestion.load(autoUrl) {
                crossfade(true)
                crossfade(800)
                placeholder(android.R.color.transparent)
                error(android.R.drawable.stat_notify_error)
                transformations(RoundedCornersTransformation(24f))
            }
        } else if (q.imageResId != null) {
            ivQuestion.visibility = View.VISIBLE
            ivQuestion.setImageResource(q.imageResId)
        } else {
            ivQuestion.visibility = View.GONE
        }
        
        buttons.forEachIndexed { index, button ->
            button.text = q.options[index]
            button.isEnabled = true
            button.alpha = 1.0f
        }
    }

    private fun checkAnswer(selectedIndex: Int) {
        val correctIndex = questions[currentQuestionIndex].correctAnswer
        val isCorrect = selectedIndex == correctIndex

        buttons.forEach { it.isEnabled = false }

        if (isCorrect) score++
        
        showFeedbackAnimation(isCorrect)

        Handler(Looper.getMainLooper()).postDelayed({
            hideFeedbackAnimation {
                currentQuestionIndex++
                if (currentQuestionIndex < questions.size) {
                    displayQuestion()
                } else {
                    showResult()
                }
            }
        }, 1600)
    }

    private fun showFeedbackAnimation(isCorrect: Boolean) {
        cardFeedback.visibility = View.VISIBLE
        cardFeedback.alpha = 0f
        cardFeedback.scaleX = 0f
        cardFeedback.scaleY = 0f

        if (isCorrect) {
            tvFeedbackEmoji.text = "✅"
            tvFeedbackText.text = "MANTAP!\nBENAR"
            tvFeedbackText.setTextColor(Color.parseColor("#2ECC71"))
            cardFeedback.setCardBackgroundColor(Color.WHITE)
            cardFeedback.cardElevation = 200f 
        } else {
            tvFeedbackEmoji.text = "❌"
            tvFeedbackText.text = "YAH...\nSALAH"
            tvFeedbackText.setTextColor(Color.parseColor("#E74C3C"))
            cardFeedback.setCardBackgroundColor(Color.parseColor("#FDF2F2"))
            cardFeedback.cardElevation = 50f 
        }

        cardFeedback.animate()
            .alpha(1f)
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(400)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                cardFeedback.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
            }
            .start()
    }

    private fun hideFeedbackAnimation(onEnd: () -> Unit) {
        cardFeedback.animate()
            .alpha(0f)
            .scaleX(0f)
            .scaleY(0f)
            .setDuration(250)
            .withEndAction {
                cardFeedback.visibility = View.GONE
                onEnd()
            }
            .start()
    }

    private fun updateScoreUI() {
        tvScore.text = "Skor: $score"
    }

    private fun showResult() {
        tvQuestion.text = "Kuis Selesai!\nTotal Skor: $score / ${questions.size}"
        ivQuestion.visibility = View.GONE
        layoutOptions.visibility = View.GONE
        btnRestart.visibility = View.VISIBLE
    }
}
