package com.example.unitconverter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.unitconverter.R
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var categorySpinner: Spinner
    private lateinit var fromUnitSpinner: Spinner
    private lateinit var toUnitSpinner: Spinner
    private lateinit var inputEditText: EditText
    private lateinit var resultTextView: TextView
    private lateinit var swapButton: ImageButton
    private lateinit var clearButton: Button

    private val conversionManager = ConversionManager()
    private var currentCategory = ConversionCategory.LENGTH
    private val decimalFormat = DecimalFormat("#.########")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initializeViews()
        setupListeners()
        setupCategorySpinner()
    }

    private fun initializeViews() {
        categorySpinner = findViewById(R.id.categorySpinner)
        fromUnitSpinner = findViewById(R.id.fromUnitSpinner)
        toUnitSpinner = findViewById(R.id.toUnitSpinner)
        inputEditText = findViewById(R.id.inputEditText)
        resultTextView = findViewById(R.id.resultTextView)
        swapButton = findViewById(R.id.swapButton)
        clearButton = findViewById(R.id.clearButton)
    }

    private fun setupListeners() {
        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                handleCategoryChange(position)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        fromUnitSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                performConversion()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        toUnitSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                performConversion()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        inputEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { performConversion() }
            override fun afterTextChanged(s: Editable?) {}
        })

        swapButton.setOnClickListener { swapUnits() }
        clearButton.setOnClickListener { clearInput() }
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf("Length", "Weight", "Temperature", "Volume")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        categorySpinner.adapter = adapter
    }

    private fun handleCategoryChange(position: Int) {
        currentCategory = when (position) {
            0 -> ConversionCategory.LENGTH
            1 -> ConversionCategory.WEIGHT
            2 -> ConversionCategory.TEMPERATURE
            3 -> ConversionCategory.VOLUME
            else -> ConversionCategory.LENGTH
        }
        updateUnitSpinners()
        performConversion()
    }

    private fun updateUnitSpinners() {
        val units = conversionManager.getUnitsForCategory(currentCategory)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, units)
        fromUnitSpinner.adapter = adapter
        toUnitSpinner.adapter = adapter
        if (units.size > 1) { toUnitSpinner.setSelection(1) }
    }

    private fun performConversion() {
        val inputText = inputEditText.text.toString()
        if (inputText.isEmpty()) { resultTextView.text = "0"; return }
        try {
            val inputValue = inputText.toDouble()
            val fromUnit = fromUnitSpinner.selectedItem.toString()
            val toUnit = toUnitSpinner.selectedItem.toString()
            val result = conversionManager.convert(inputValue, fromUnit, toUnit, currentCategory)
            resultTextView.text = decimalFormat.format(result)
        } catch (e: NumberFormatException) {
            resultTextView.text = "Invalid input"
        } catch (e: Exception) {
            resultTextView.text = "Error"
        }
    }

    private fun swapUnits() {
        val fromPosition = fromUnitSpinner.selectedItemPosition
        val toPosition = toUnitSpinner.selectedItemPosition
        fromUnitSpinner.setSelection(toPosition)
        toUnitSpinner.setSelection(fromPosition)
    }

    private fun clearInput() {
        inputEditText.text.clear()
        resultTextView.text = "0"
    }
}

enum class ConversionCategory { LENGTH, WEIGHT, TEMPERATURE, VOLUME }

class ConversionManager {
    fun getUnitsForCategory(category: ConversionCategory): List<String> = when (category) {
        ConversionCategory.LENGTH -> listOf("Millimeter", "Centimeter", "Meter", "Kilometer", "Inch", "Foot", "Yard", "Mile")
        ConversionCategory.WEIGHT -> listOf("Milligram", "Gram", "Kilogram", "Ton", "Ounce", "Pound")
        ConversionCategory.TEMPERATURE -> listOf("Celsius", "Fahrenheit", "Kelvin")
        ConversionCategory.VOLUME -> listOf("Milliliter", "Liter", "Cubic Meter", "Fluid Ounce", "Cup", "Pint", "Quart", "Gallon")
    }

    fun convert(value: Double, fromUnit: String, toUnit: String, category: ConversionCategory): Double {
        if (fromUnit == toUnit) return value
        return when (category) {
            ConversionCategory.LENGTH -> convertLength(value, fromUnit, toUnit)
            ConversionCategory.WEIGHT -> convertWeight(value, fromUnit, toUnit)
            ConversionCategory.TEMPERATURE -> convertTemperature(value, fromUnit, toUnit)
            ConversionCategory.VOLUME -> convertVolume(value, fromUnit, toUnit)
        }
    }

    private fun convertLength(value: Double, fromUnit: String, toUnit: String): Double {
        val meters = when (fromUnit) {
            "Millimeter" -> value / 1000.0
            "Centimeter" -> value / 100.0
            "Meter" -> value
            "Kilometer" -> value * 1000.0
            "Inch" -> value * 0.0254
            "Foot" -> value * 0.3048
            "Yard" -> value * 0.9144
            "Mile" -> value * 1609.344
            else -> value
        }
        return when (toUnit) {
            "Millimeter" -> meters * 1000.0
            "Centimeter" -> meters * 100.0
            "Meter" -> meters
            "Kilometer" -> meters / 1000.0
            "Inch" -> meters / 0.0254
            "Foot" -> meters / 0.3048
            "Yard" -> meters / 0.9144
            "Mile" -> meters / 1609.344
            else -> meters
        }
    }

    private fun convertWeight(value: Double, fromUnit: String, toUnit: String): Double {
        val kilograms = when (fromUnit) {
            "Milligram" -> value / 1_000_000.0
            "Gram" -> value / 1000.0
            "Kilogram" -> value
            "Ton" -> value * 1000.0
            "Ounce" -> value * 0.0283495
            "Pound" -> value * 0.453592
            else -> value
        }
        return when (toUnit) {
            "Milligram" -> kilograms * 1_000_000.0
            "Gram" -> kilograms * 1000.0
            "Kilogram" -> kilograms
            "Ton" -> kilograms / 1000.0
            "Ounce" -> kilograms / 0.0283495
            "Pound" -> kilograms / 0.453592
            else -> kilograms
        }
    }

    private fun convertTemperature(value: Double, fromUnit: String, toUnit: String): Double {
        val celsius = when (fromUnit) {
            "Celsius" -> value
            "Fahrenheit" -> (value - 32.0) * 5.0 / 9.0
            "Kelvin" -> value - 273.15
            else -> value
        }
        return when (toUnit) {
            "Celsius" -> celsius
            "Fahrenheit" -> celsius * 9.0 / 5.0 + 32.0
            "Kelvin" -> celsius + 273.15
            else -> celsius
        }
    }

    private fun convertVolume(value: Double, fromUnit: String, toUnit: String): Double {
        val liters = when (fromUnit) {
            "Milliliter" -> value / 1000.0
            "Liter" -> value
            "Cubic Meter" -> value * 1000.0
            "Fluid Ounce" -> value * 0.0295735
            "Cup" -> value * 0.236588
            "Pint" -> value * 0.473176
            "Quart" -> value * 0.946353
            "Gallon" -> value * 3.78541
            else -> value
        }
        return when (toUnit) {
            "Milliliter" -> liters * 1000.0
            "Liter" -> liters
            "Cubic Meter" -> liters / 1000.0
            "Fluid Ounce" -> liters / 0.0295735
            "Cup" -> liters / 0.236588
            "Pint" -> liters / 0.473176
            "Quart" -> liters / 0.946353
            "Gallon" -> liters / 3.78541
            else -> liters
        }
    }
}


