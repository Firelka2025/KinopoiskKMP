package cinema.android
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.os.Bundle
import cinema.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cinema.configure(applicationContext)
        setContent { App(BuildConfig.KP_API_KEY) }
    }
}
