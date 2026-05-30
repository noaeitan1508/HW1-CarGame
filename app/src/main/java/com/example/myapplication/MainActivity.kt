package com.example.myapplication

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random
import android.widget.TextView
class MainActivity : AppCompatActivity() {

    private lateinit var btnLeft: Button
    private lateinit var btnRight: Button
    private lateinit var gameOverLayout: RelativeLayout
    private lateinit var imgTryAgain: ImageView
    private lateinit var controlsLayout: View
    private lateinit var tvFlashCrash: TextView

    private lateinit var rockMatrix: Array<Array<ImageView>>
    private lateinit var cars: Array<ImageView>
    private lateinit var hearts: Array<ImageView>

    private var carPosition = 1
    private var lives = 3
    private var isGameOver = false

    private val handler = Handler(Looper.getMainLooper())
    private val gameRunnable = object : Runnable {
        override fun run() {
            if (!isGameOver) {
                moveRocksDown()
                checkCrash()
                handler.postDelayed(this, 800)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
        startGame()
    }

    private fun initViews() {
        btnLeft = findViewById(R.id.btn_left)
        btnRight = findViewById(R.id.btn_right)
        gameOverLayout = findViewById(R.id.game_over_layout)
        imgTryAgain = findViewById(R.id.img_try_again)
        controlsLayout = findViewById(R.id.controls_layout)
        tvFlashCrash = findViewById(R.id.tv_flash_crash)

        hearts = arrayOf(
            findViewById(R.id.heart1),
            findViewById(R.id.heart2),
            findViewById(R.id.heart3)
        )

        cars = arrayOf(
            findViewById(R.id.car_0),
            findViewById(R.id.car_1),
            findViewById(R.id.car_2)
        )

        rockMatrix = arrayOf(
            arrayOf(findViewById(R.id.rock_0_0), findViewById(R.id.rock_0_1), findViewById(R.id.rock_0_2)),
            arrayOf(findViewById(R.id.rock_1_0), findViewById(R.id.rock_1_1), findViewById(R.id.rock_1_2)),
            arrayOf(findViewById(R.id.rock_2_0), findViewById(R.id.rock_2_1), findViewById(R.id.rock_2_2)),
            arrayOf(findViewById(R.id.rock_3_0), findViewById(R.id.rock_3_1), findViewById(R.id.rock_3_2))
        )
    }

    private fun setupListeners() {
        btnLeft.setOnClickListener {
            if (carPosition > 0 && !isGameOver) {
                cars[carPosition].visibility = View.INVISIBLE
                carPosition--
                cars[carPosition].visibility = View.VISIBLE
                checkCrash()
            }
        }

        btnRight.setOnClickListener {
            if (carPosition < 2 && !isGameOver) {
                cars[carPosition].visibility = View.INVISIBLE
                carPosition++
                cars[carPosition].visibility = View.VISIBLE
                checkCrash()
            }
        }

        imgTryAgain.setOnClickListener {
            restartGame()
        }
    }

    private fun moveRocksDown() {
        for (row in 3 downTo 1) {
            for (col in 0..2) {
                rockMatrix[row][col].visibility = rockMatrix[row - 1][col].visibility
            }
        }

        for (col in 0..2) {
            rockMatrix[0][col].visibility = View.INVISIBLE
        }

        val randomCol = Random.nextInt(5)
        if (randomCol < 3) {
            rockMatrix[0][randomCol].visibility = View.VISIBLE
        }
    }

    private fun checkCrash() {
        if (rockMatrix[3][carPosition].visibility == View.VISIBLE) {
            rockMatrix[3][carPosition].visibility = View.INVISIBLE
            handleCrash()
        }
    }

    private fun handleCrash() {
        vibrateDevice()

        tvFlashCrash.visibility = View.VISIBLE

        handler.postDelayed({ tvFlashCrash.visibility = View.INVISIBLE }, 500)

        val hitCar = cars[carPosition]
        hitCar.alpha = 0.3f
        handler.postDelayed({ hitCar.alpha = 1.0f }, 200)

        lives--
        if (lives >= 0) {
            hearts[lives].visibility = View.INVISIBLE
        }

        if (lives == 0) {
            gameOver()
        }
    }

    private fun vibrateDevice() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(500)
        }
    }

    private fun gameOver() {
        isGameOver = true
        handler.removeCallbacks(gameRunnable)

        controlsLayout.visibility = View.INVISIBLE
        gameOverLayout.visibility = View.VISIBLE
    }

    private fun restartGame() {
        lives = 3
        for (heart in hearts) {
            heart.visibility = View.VISIBLE
        }

        for (row in 0..3) {
            for (col in 0..2) {
                rockMatrix[row][col].visibility = View.INVISIBLE
            }
        }

        gameOverLayout.visibility = View.INVISIBLE
        controlsLayout.visibility = View.VISIBLE

        isGameOver = false
        startGame()
    }

    private fun startGame() {
        handler.post(gameRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(gameRunnable)
    }
}
