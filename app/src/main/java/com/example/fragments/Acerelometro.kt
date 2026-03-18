package com.example.fragments

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import android.view.GestureDetector
import kotlin.math.abs
import kotlin.math.sqrt

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [Acerelometro.newInstance] factory method to
 * create an instance of this fragment.
 */
class Acerelometro : Fragment(), SensorEventListener {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private var sensorManager: SensorManager? = null
    private var acelerometro: Sensor? = null
    private lateinit var progressBar: ProgressBar

    private lateinit var mDetector: GestureDetector

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_acerelometro,container,false)
        progressBar = view.findViewById(R.id.progressBarAcc)
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        acelerometro = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        mDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                Toast.makeText(requireContext(), "Doble toque!", Toast.LENGTH_SHORT).show()
                Log.d("DOBLE","asd")
                return true
            }
        })
        view.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                v.performClick()
            }
            mDetector.onTouchEvent(event)
        }

        // Inflate the layout for this fragment
        return view
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        //nothing
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {


            activity?.runOnUiThread {
                val x = event.values?.get(0) ?: 0f
                val y = event.values?.get(1) ?: 0f
                val z = event.values?.get(2) ?: 0f

                // Fórmula del vector resultante (Pitágoras 3D)
                val magnitud = sqrt((x * x + y * y + z * z).toDouble()).toFloat()


                // Restamos 9.8 para ignorar la gravedad y que empiece en 0 estando quieto
                val aceleracionNeta = abs(magnitud - 9.8f)

                progressBar.progress = aceleracionNeta.toInt()
            }
        }
    }
    override fun onResume() {
        super.onResume()
        acelerometro?.let {
            sensorManager?.registerListener(this@Acerelometro, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this@Acerelometro)
    }
    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment Acerelometro.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            Acerelometro().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}