package Yandex

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class YandexApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MapKitFactory.setApiKey("2b7c5b89-9f26-4902-b3d0-efd30eb91ffa")
        MapKitFactory.initialize(this)
    }
}