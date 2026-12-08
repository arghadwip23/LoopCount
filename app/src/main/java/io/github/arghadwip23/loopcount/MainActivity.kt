package io.github.arghadwip23.loopcount
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.arghadwip23.tracker.CountStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme(
                primary = Color(0xFFA5A0FF), background = Color(0xFF101014),
                surfaceVariant = Color(0xFF24242C)
            ) else lightColorScheme(
                primary = Color(0xFF4F46C8), background = Color(0xFFFAFAFC),
                surfaceVariant = Color(0xFFECEBF3)
            )
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize(), color = colors.background) { HomeScreen() }
            }
        }
    }
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("loopcount", Context.MODE_PRIVATE) }
    var count by remember { mutableIntStateOf(0) }
    var goal by remember { mutableIntStateOf(prefs.getInt("goal", 50)) }
    var enabled by remember { mutableStateOf(false) }
    var declined by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        count = CountStore(context).today()
        enabled = isServiceEnabled(context)
        onPauseOrDispose { }
    }

    fun changeGoal(step: Int) {
        goal = (goal + step).coerceIn(10, 500)
        prefs.edit().putInt("goal", goal).apply()
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("LoopCount", Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(56.dp))

        LoopRing(count, goal)
        Spacer(Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { changeGoal(-10) }) { Text("−", fontSize = 22.sp) }
            Text("Daily limit $goal", Modifier.padding(horizontal = 20.dp))
            FilledTonalIconButton(onClick = { changeGoal(10) }) { Text("+", fontSize = 22.sp) }
        }
        Spacer(Modifier.height(40.dp))

        when {
            enabled -> Text("● Counting is on", color = MaterialTheme.colorScheme.primary)
            declined -> TextButton(onClick = { declined = false }) { Text("Set up counting") }
            else -> Column(
                Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Text(
                    "LoopCount uses Android's Accessibility service to detect when you " +
                            "swipe to a new Reel in Instagram. It saves only your daily counts " +
                            "and limit on your phone. It doesn't collect messages or captions, " +
                            "and sends nothing anywhere.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("I agree") }
                TextButton(onClick = { declined = true }, Modifier.fillMaxWidth()) { Text("No thanks") }
            }
        }
    }
}

@Composable
private fun LoopRing(count: Int, goal: Int) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val fill = if (count >= goal) Color(0xFFE5604D) else MaterialTheme.colorScheme.primary

    Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = Stroke(14.dp.toPx(), cap = StrokeCap.Round)
            drawArc(track, 0f, 360f, false, style = stroke)
            drawArc(fill, -90f, 360f * (count.toFloat() / goal).coerceAtMost(1f), false, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$count", fontSize = 84.sp, fontWeight = FontWeight.Light)
            Text("Reels today")
        }
    }
}

private fun isServiceEnabled(context: Context): Boolean {
    val services = Settings.Secure.getString(
        context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    return services.contains("${context.packageName}/")
}