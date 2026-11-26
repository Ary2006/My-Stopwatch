package com.example.practical4

import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.text.method.ScrollingMovementMethod
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import kotlin.text.format
import com.example.practical4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
 
        binding.markTime.movementMethod = ScrollingMovementMethod()
        val markTimeList = mutableListOf<String>()
        var flag = false
        var currTime = 0L

        var startTime = 0L
        val handler = android.os.Handler(Looper.getMainLooper())
        val updateTime = object : Runnable
        {
            override fun run()
            {
                val elapsed = SystemClock.elapsedRealtime() - startTime
                val totalTime = currTime + elapsed
                val seconds = (totalTime / 1000) % 60
                val minutes = (totalTime / 1000) / 60
                val miliseconds = (totalTime % 1000) / 10
                val hours = (totalTime / (1000 * 60 * 60))

                binding.timer.text = String.format("%02d:%02d:%02d.%02d", hours, minutes, seconds, miliseconds)
                handler.postDelayed(this, 10)
            }
        }

        binding.startBtn.setOnClickListener {
            if(flag == true)
            {
                currTime += SystemClock.elapsedRealtime() - startTime
                handler.removeCallbacks(updateTime)
                binding.startBtn.setImageResource(R.drawable.arrow_right_48dp_e3e3e3_fill0_wght400_grad0_opsz48)
                flag = false
            }
            else
            {
                startTime = SystemClock.elapsedRealtime()
                handler.post(updateTime)
                binding.startBtn.setImageResource(R.drawable.pause_48dp_e3e3e3_fill0_wght400_grad0_opsz48)
                flag = true

            }

        }

        fun updateMarkedTimeDisplay() {
            val allMarks = markTimeList.joinToString(separator = "\n") // Display each mark on a new line
            binding.markTime.text = allMarks
            if (binding.markTime.movementMethod == null)
            {
                binding.markTime.movementMethod = ScrollingMovementMethod()
            }

            binding.markTime.post {
                if (binding.markTime.layout == null) {
                    Log.e("StopwatchApp", "markTime.layout is null in post. Cannot scroll yet.")
                    return@post
                }
                val scrollAmount = binding.markTime.layout.getLineTop(binding.markTime.lineCount) - binding.markTime.height
                if (scrollAmount > 0) {
                    binding.markTime.scrollTo(0, scrollAmount)
                } else {
                    binding.markTime.scrollTo(0, 0) // Keep at top if content is less than view height
                }
            }
        }

        binding.markBtn.setOnClickListener {
            val totalTime = if (flag) {
                currTime + (SystemClock.elapsedRealtime() - startTime)
            } else {
                currTime
            }

            if (totalTime > 0) {
                val seconds = (totalTime / 1000) % 60
                val minutes = (totalTime / 1000) / 60
                val miliseconds = (totalTime % 1000) / 10
                val hours = (totalTime / (1000 * 60 * 60))

                val markTimeListString = String.format("%02d:%02d:%02d.%02d", hours, minutes, seconds, miliseconds)
                markTimeList.add(markTimeListString)
                updateMarkedTimeDisplay()
                Log.d("StopwatchApp", "Mark added. List size: ${markTimeList.size}")
            } else {
                Log.d("StopwatchApp", "MarkBtn: No valid time recorded. Skipping mark.")
            }
        }


        binding.resetBtn.setOnClickListener {
            handler.removeCallbacks(updateTime)
            binding.timer.text = "00:00:00.00"
            currTime = 0L
            flag = false
            markTimeList.clear()
            updateMarkedTimeDisplay()
            binding.startBtn.setImageResource(R.drawable.arrow_right_48dp_e3e3e3_fill0_wght400_grad0_opsz48)
        }

    }
}