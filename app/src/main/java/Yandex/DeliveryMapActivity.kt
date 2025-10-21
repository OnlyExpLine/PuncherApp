package Yandex

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.diplomproject.R
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.mapkit.search.ToponymObjectMetadata
import com.yandex.mapkit.map.TextStyle
import com.yandex.mapkit.search.SearchFactory
import com.yandex.mapkit.search.SearchManager
import com.yandex.mapkit.search.SearchManagerType
import com.yandex.mapkit.search.SearchOptions
import com.yandex.mapkit.search.Session
import com.yandex.runtime.Error
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.search.BusinessObjectMetadata
import com.yandex.mapkit.search.Response
import com.yandex.runtime.image.ImageProvider
import com.yandex.runtime.network.NetworkError
import com.yandex.runtime.network.RemoteError

class DeliveryMapActivity : AppCompatActivity() {
    private var mapView: MapView? = null
    private var searchManager: SearchManager? = null
    private var selectedPlacemark: PlacemarkMapObject? = null

    companion object {
        const val REQUEST_CODE_SELECT_ADDRESS = 1001
        const val EXTRA_SELECTED_ADDRESS = "selected_address"
        const val EXTRA_SELECTED_LAT = "selected_lat"
        const val EXTRA_SELECTED_LON = "selected_lon"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MapKitFactory.initialize(this)
        setContentView(R.layout.activity_delivery_map)

        mapView?.map?.mapObjects?.clear()
        // Инициализация SearchManager
        searchManager = SearchFactory.getInstance().createSearchManager(SearchManagerType.ONLINE)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Инициализация карты
        mapView = findViewById(R.id.mapview)

        // Центр карты — Юургу
        val map = mapView?.mapWindow?.map
        map?.move(
            CameraPosition(
                Point(55.160519, 61.370259), // Юургу
                15.0f, 0.0f, 0.0f
            )
        )

        // Обработчик нажатий на карту
        map?.addInputListener(object : InputListener {
            override fun onMapTap(map: Map, point: Point) {
                handleMapTap(point)
            }

            override fun onMapLongTap(map: Map, point: Point) {
                // Дополнительная логика для долгого нажатия
            }
        })
    }

    private fun handleMapTap(point: Point) {
        // Удаляем предыдущую метку
        selectedPlacemark?.let { mapView?.map?.mapObjects?.remove(it) }

        // Добавляем новую метку
        selectedPlacemark = mapView?.map?.mapObjects?.addPlacemark(point).apply {
            this?.setIcon(ImageProvider.fromResource(this@DeliveryMapActivity, R.drawable.location))
        }

        // Геокодирование и автоматический возврат
        reverseGeocode(point) { address ->
            address?.let {
                selectedPlacemark?.setText(it)

                val resultIntent = Intent().apply {
                    putExtra(EXTRA_SELECTED_ADDRESS, it)
                    putExtra(EXTRA_SELECTED_LAT, point.latitude)
                    putExtra(EXTRA_SELECTED_LON, point.longitude)
                }
                setResult(RESULT_OK, resultIntent)
                finish()
            } ?: run {
                Toast.makeText(this, "Адрес не найден", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun reverseGeocode(point: Point, callback: (String?) -> Unit) {
        val searchOptions = SearchOptions().apply {
            resultPageSize = 1
        }

        val geometry = Geometry.fromPoint(point)

        searchManager?.submit(
            "",
            geometry,
            searchOptions,
            object : Session.SearchListener {
                override fun onSearchResponse(response: Response) {
                    val item = response.collection.children.firstOrNull()?.obj
                    val address = when {
                        item == null -> null
                        item.metadataContainer.getItem(ToponymObjectMetadata::class.java) != null ->
                            item.metadataContainer.getItem(ToponymObjectMetadata::class.java).address.formattedAddress
                        item.metadataContainer.getItem(BusinessObjectMetadata::class.java) != null ->
                            item.metadataContainer.getItem(BusinessObjectMetadata::class.java).name
                        !item.name.isNullOrEmpty() -> item.name
                        !item.descriptionText.isNullOrEmpty() -> item.descriptionText
                        else -> "Координаты: ${point.latitude}, ${point.longitude}"
                    }

                    runOnUiThread {
                        callback(address)
                    }
                }

                override fun onSearchError(error: Error) {
                    runOnUiThread {
                        callback(null)
                    }
                }
            }
        )
    }





    override fun onStart() {
        super.onStart()
        mapView?.onStart()
        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        mapView?.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }
}
