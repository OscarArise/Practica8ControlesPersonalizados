package com.example.practica7

import android.os.Bundle
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity

import com.example.practica7.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

//Muestra precio
        val unitPrice = binding.qs.getUnitPrice()
        binding.tvUnitPrice.text = getString(R.string.unit_price, unitPrice)

//        Escucha cambios de cantidad

        binding.qs.setOnQuantityChangedListener(
            object : QuantityStepper.OnQuantityChangedListener {
                override fun onChanged(qty: Int) {

                }
            }
        )
//        Escucha cambios del total
        binding.qs.setOnTotalChangedListener(object :
        QuantityStepper.OnTotalChangedListener{
            override fun onTotalChanged(total: Double?) {
                binding.tvTotal.text = getString(R.string.tittle_total,total)
            }
        })

        binding.sliderDemo.apply {
            setOnClickListener {
                Toast.makeText(context, "Valor: $value", Toast.LENGTH_SHORT).show()
            }
        }

    }
}



