package com.example.phonelocator

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.phonelocator.adapters.LocationHistoryAdapter
import com.example.phonelocator.databinding.ActivityMainBinding
import com.example.phonelocator.models.PhoneLocation
import com.example.phonelocator.services.LocationService
import com.example.phonelocator.utils.PhoneFormatter
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import kotlinx.coroutines.*

/**
 * Главный экран приложения PhoneLocator.
 * 
 * Позволяет:
 * - Ввести номер телефона и найти его примерное местоположение
 * - Показать результат на Google Maps
 * - Определить оператора связи и регион
 * - Сохранять историю поиска
 * - Получить текущую геопозицию устройства
 */
class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding
    private lateinit var locationService: LocationService
    private lateinit var historyAdapter: LocationHistoryAdapter

    private var googleMap: GoogleMap? = null
    private var currentMarker: Marker? = null
    private var currentCircle: Circle? = null

    private val activityScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // Запрос разрешений
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            performLocationSearch()
        } else {
            Toast.makeText(this, "Для работы приложения нужны разрешения", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationService = LocationService(this)
        setupUI()
        setupMap()
        loadHistory()
    }

    private fun setupUI() {
        // Настройка поля ввода телефона
        binding.etPhoneNumber.hint = PhoneFormatter.formatForDisplay("+79001234567")

        // Кнопка поиска
        binding.btnSearch.setOnClickListener {
            val phoneNumber = binding.etPhoneNumber.text.toString()
            if (PhoneFormatter.isValid(phoneNumber)) {
                checkPermissionsAndSearch(phoneNumber)
            } else {
                binding.tilPhoneNumber.error = "Введите корректный номер телефона"
                binding.tilPhoneNumber.requestFocus()
            }
        }

        // Кнопка очистки
        binding.btnClear.setOnClickListener {
            clearSearch()
        }

        // Кнопка "Моё местоположение"
        binding.btnMyLocation.setOnClickListener {
            showMyLocation()
        }

        // Кнопка "Текущая геопозиция" на карте
        binding.fabCurrentLocation.setOnClickListener {
            showMyLocation()
        }

        // Очистка ошибки при вводе
        binding.etPhoneNumber.setOnFocusChangeListener { _, _ ->
            binding.tilPhoneNumber.error = null
        }

        // Настройка истории поиска
        historyAdapter = LocationHistoryAdapter { location ->
            showLocationOnMap(location)
        }
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = historyAdapter
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map_fragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Настройки карты
        map.uiSettings.apply {
            isZoomControlsEnabled = true
            isCompassEnabled = true
            isMyLocationButtonEnabled = false
            mapToolbarEnabled = true
        }

        // Начальная позиция — центр России
        map.moveCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(55.7558, 37.6173), // Москва
                4f
            )
        )

        // Стилизация карты
        val darkMapStyle = """[
            {
                "elementType": "geometry",
                "stylers": [{"color": "#242f3e"}]
            },
            {
                "elementType": "labels.text.fill",
                "stylers": [{"color": "#746855"}]
            },
            {
                "elementType": "labels.text.stroke",
                "stylers": [{"color": "#242f3e"}]
            }
        ]"""

        try {
            map.setMapStyle(MapStyleOptions(darkMapStyle))
        } catch (e: Exception) {
            // Если стиль не загрузился — используем стандартный
        }
    }

    private fun checkPermissionsAndSearch(phoneNumber: String) {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        } else {
            performLocationSearch()
        }
    }

    private fun performLocationSearch() {
        val phoneNumber = binding.etPhoneNumber.text.toString().trim()
        if (!PhoneFormatter.isValid(phoneNumber)) return

        showLoading(true)
        hideError()

        activityScope.launch {
            try {
                val location = withContext(Dispatchers.IO) {
                    locationService.searchByPhoneNumber(phoneNumber)
                }

                if (location.isValid()) {
                    showLocationOnMap(location)
                    saveToHistory(location)
                } else {
                    showError("Не удалось определить местоположение для номера $phoneNumber")
                }
            } catch (e: Exception) {
                showError("Ошибка при поиске: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }

    private fun showLocationOnMap(location: PhoneLocation) {
        googleMap?.let { map ->
            // Удаляем предыдущие маркеры
            currentMarker?.remove()
            currentCircle?.remove()

            val position = LatLng(location.latitude, location.longitude)

            // Добавляем маркер
            val markerOptions = MarkerOptions()
                .position(position)
                .title(location.formattedNumber)
                .snippet("${location.operator} • ${location.region}")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))

            currentMarker = map.addMarker(markerOptions)

            // Добавляем круг радиусом ~5 км (приблизительная точность)
            val circleOptions = CircleOptions()
                .center(position)
                .radius(5000.0) // 5 км
                .fillColor(Color.argb(60, 0, 150, 255))
                .strokeColor(Color.argb(150, 0, 150, 255))
                .strokeWidth(2f)

            currentCircle = map.addCircle(circleOptions)

            // Анимация камеры к позиции
            map.animateCamera(
                CameraUpdateFactory.newLatLngZoom(position, 12f),
                1500, null
            )

            // Показываем информацию о местоположении
            showLocationInfo(location)

            // Показываем карточку с деталями
            showDetailsCard(location)
        }
    }

    private fun showLocationInfo(location: PhoneLocation) {
        binding.apply {
            tvResultNumber.text = location.formattedNumber
            tvResultOperator.text = location.operator
            tvResultRegion.text = location.region
            tvResultCoordinates.text = location.getFormattedCoordinates()
            tvResultAddress.text = location.address.ifEmpty { "Адрес не определён" }
            tvResultAccuracy.text = "Точность: ${location.accuracy}"

            cardResult.visibility = View.VISIBLE
            cardHistory.visibility = View.GONE
        }
    }

    private fun showDetailsCard(location: PhoneLocation) {
        binding.apply {
            tvDetailNumber.text = location.formattedNumber
            tvDetailOperator.text = "${location.operator} (${location.operatorCode})"
            tvDetailRegion.text = location.region
            tvDetailCity.text = location.city.ifEmpty { "Город не определён" }
            tvDetailCountry.text = location.country
            tvDetailTimeZone.text = location.timeZone
            tvDetailCarrierType.text = location.carrierType.ifEmpty { "Мобильный" }
            tvDetailPortability.text = if (location.portability) "Да" else "Нет"
            tvDetailAccuracy.text = location.accuracy

            cardDetails.visibility = View.VISIBLE
        }
    }

    private fun showMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
            return
        }

        activityScope.launch {
            try {
                val location = withContext(Dispatchers.IO) {
                    locationService.getCurrentLocation()
                }

                if (location != null) {
                    googleMap?.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(location.latitude, location.longitude), 15f
                        ), 1000, null
                    )

                    googleMap?.addMarker(
                        MarkerOptions()
                            .position(LatLng(location.latitude, location.longitude))
                            .title("Моё местоположение")
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                    )

                    Toast.makeText(
                        this@MainActivity,
                        "Показано моё местоположение",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Не удалось определить геопозицию",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Ошибка геолокации: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveToHistory(location: PhoneLocation) {
        val history = locationService.getSearchHistory().toMutableList()
        history.add(0, location)
        // Ограничиваем историю 50 записями
        while (history.size > 50) {
            history.removeAt(history.size - 1)
        }
        locationService.saveSearchHistory(history)

        // Обновляем адаптер истории
        historyAdapter.updateHistory(history)
        binding.cardHistory.visibility = View.VISIBLE
    }

    private fun loadHistory() {
        val history = locationService.getSearchHistory()
        if (history.isNotEmpty()) {
            historyAdapter.updateHistory(history)
            binding.cardHistory.visibility = View.VISIBLE
        } else {
            binding.cardHistory.visibility = View.GONE
        }
    }

    private fun clearSearch() {
        binding.apply {
            etPhoneNumber.text?.clear()
            cardResult.visibility = View.GONE
            cardDetails.visibility = View.GONE
            tilPhoneNumber.error = null
        }

        currentMarker?.remove()
        currentCircle?.remove()
        currentMarker = null
        currentCircle = null

        googleMap?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(55.7558, 37.6173), 4f),
            1000, null
        )

        hideKeyboard()
    }

    private fun showLoading(show: Boolean) {
        binding.apply {
            progressBar.visibility = if (show) View.VISIBLE else View.GONE
            btnSearch.isEnabled = !show
            btnSearch.text = if (show) "Поиск..." else "Найти"
        }
    }

    private fun showError(message: String) {
        binding.apply {
            tvError.text = message
            tvError.visibility = View.VISIBLE
            cardResult.visibility = View.GONE
            cardDetails.visibility = View.GONE
        }
    }

    private fun hideError() {
        binding.tvError.visibility = View.GONE
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etPhoneNumber.windowToken, 0)
    }

    override fun onDestroy() {
        super.onDestroy()
        activityScope.cancel()
    }
}