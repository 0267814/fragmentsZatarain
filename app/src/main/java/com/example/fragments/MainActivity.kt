package com.example.fragments

import android.Manifest
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import androidx.activity.result.contract.ActivityResultContracts
import android.health.connect.datatypes.ExerciseRoute.Location
import androidx.core.app.ActivityCompat
import android.content.pm.PackageManager



class MainActivity : AppCompatActivity() {

    private val locationPermissionRequest =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            when {
                permissions.getOrDefault(
                    Manifest.permission.ACCESS_FINE_LOCATION,false) -> {
// Precise location access granted.
                }
                permissions.getOrDefault(
                    Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
// Only approximate location access

                }
                else -> {
// No location access granted.
                }
            }
        }
    private lateinit var fusedLocationClient:
            FusedLocationProviderClient

    // Register the launcher and result handler
    private val barcodeLauncher = registerForActivityResult<ScanOptions?, ScanIntentResult?>(
        ScanContract(),
        ActivityResultCallback { result: ScanIntentResult? ->
            if (result!!.getContents() == null) {
                Toast.makeText(this, "Cancelled", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(
                    this,
                    "Scanned: " + result.getContents(),
                    Toast.LENGTH_LONG
                ).show()
            }
        })

    fun leerQR()
    {

        val options = ScanOptions()
        options.setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
        options.setPrompt("Scan a barcode")
        options.setCameraId(0) // Use a specific camera of the device
        options.setBeepEnabled(false)
        options.setBarcodeImageEnabled(true)
        barcodeLauncher.launch(options)
        barcodeLauncher.launch(options)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.BtnInicio)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this
            )

        val inicio = findViewById<Button>(R.id.BtnInicio)
        val calculadora = findViewById<Button>(R.id.calculadora)
        val Imc = findViewById<Button>(R.id.imc)
        inicio.setOnClickListener {
            replaceFragment(inicio())
        }

        calculadora.setOnClickListener {
            replaceFragment(calculadora())

        }
        Imc.setOnClickListener {
            replaceFragment(Imc())
        }



    }

    fun replaceFragment(fragmento: Fragment)
    {
        val fragmentManager = supportFragmentManager
        val transaccion = fragmentManager.beginTransaction()

        transaccion.replace(R.id.fragmentContainerView, fragmento)
        transaccion.commit()
    }

    fun mensaje()
    {
        Toast.makeText(this, "Mensaje desde actividad", Toast.LENGTH_SHORT)
    }

    fun requestPermissions() {
        locationPermissionRequest.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
    fun obtenerUbicacion(callback: (String) -> Unit) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions()
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: android.location.Location? -> // Especificamos el origen
                val ubicacion = location?.toString() ?: "Ubicación no disponible"
                callback(ubicacion)
            }
    }
}