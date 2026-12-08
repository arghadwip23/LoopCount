package io.github.arghadwip23.loopcount
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.*
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import java.text.SimpleDateFormat
import java.util.*
import io.github.arghadwip23.tracker.CountStore

private val Panel = Color(0xFF141416)
private val Muted = Color(0xFF8E8E93)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent {
            MaterialTheme(darkColorScheme(primary = Color.White, onPrimary = Color.Black)) {
                Surface(Modifier.fillMaxSize(), color = Color.Black, contentColor = Color.White) { App() }
            }
        }
    }
}

@Composable
private fun App() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("loopcount", Context.MODE_PRIVATE) }
    var count by remember { mutableIntStateOf(0) }
    var goal by remember { mutableIntStateOf(prefs.getInt("goal", 60)) }
    var enabled by remember { mutableStateOf(false) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        count = CountStore(context).today()
        enabled = isServiceEnabled(context)
        onPauseOrDispose { }
    }

    fun changeGoal(step: Int) {
        goal = (goal + step).coerceIn(10, 500)
        prefs.edit().putInt("goal", goal).apply()
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Panel, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center) { Text("▶") }
            Text("Loop", Modifier.padding(start = 12.dp), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Count", fontSize = 22.sp, color = Muted, modifier = Modifier.weight(1f))
            IconButton(onClick = { editing = true }) { Text("⚙\uFE0E", fontSize = 24.sp) }
        }

        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (tab) {
                0 -> Home(count, goal, enabled, { editing = true }) { tab = 1 }
                1 -> Stats(context)
                else -> Text("Achievements are coming soon", Modifier.padding(top = 80.dp), color = Muted)
            }
        }

        Row(Modifier.padding(vertical = 12.dp).clip(RoundedCornerShape(32.dp)).background(Panel)) {
            listOf("Home", "Stats", "Achievements").forEachIndexed { i, label ->
                Column(
                    Modifier.weight(1f).clickable { tab = i }.padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.size(32.dp, 3.dp).background(if (tab == i) Color.White else Color.Transparent))
                    Spacer(Modifier.height(17.dp))
                    Text(label, fontSize = 13.sp, color = if (tab == i) Color.White else Muted)
                }
            }
        }
    }

    if (editing) AlertDialog(
        onDismissRequest = { editing = false },
        title = { Text("Daily target: $goal") },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { changeGoal(-10) }) { Text("−10") }
                Button(onClick = { changeGoal(10) }) { Text("+10") }
            }
        },
        confirmButton = { TextButton(onClick = { editing = false }) { Text("Done") } }
    )
}

@Composable
private fun Home(count: Int, goal: Int, enabled: Boolean, editGoal: () -> Unit, openStats: () -> Unit) {
    val context = LocalContext.current
    Spacer(Modifier.height(24.dp))
    Text("Today’s Reel count", color = Muted, fontSize = 18.sp)
    Text("$count", fontSize = 120.sp, fontWeight = FontWeight.Bold)
    TextButton(onClick = editGoal) { Text("◎  Target: $goal  ✎", color = Muted) }
    Text("🧠", fontSize = 110.sp, modifier = Modifier.padding(vertical = 16.dp))

    if (!enabled) {
        Text(
            "LoopCount uses Android's Accessibility service to detect when you swipe to a " +
                    "new Reel in Instagram. It saves only your daily counts and target on your " +
                    "phone. It doesn't collect messages or captions, and sends nothing anywhere. " +
                    "To decline, just leave this off.",
            color = Muted, textAlign = TextAlign.Center, fontSize = 14.sp
        )
        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            modifier = Modifier.padding(top = 12.dp)
        ) { Text("I agree, turn on") }
        return
    }

    Text("●  Counter is on",
        Modifier.border(1.dp, Color(0xFF2C2C2E), CircleShape).padding(24.dp, 12.dp))
    Row(
        Modifier.padding(top = 24.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Panel).clickable(onClick = openStats).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(if (count < goal) "You’re on track" else "Target reached", fontSize = 18.sp)
            Text(if (count < goal) "${goal - count} left before your target." else "Time for a break.",
                color = Muted)
        }
        Text("›", fontSize = 28.sp, color = Muted)
    }
}

@Composable
private fun Stats(context: Context) {
    val prefs = context.getSharedPreferences("loopcount", Context.MODE_PRIVATE)
    val key = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val days = (6 downTo 0).map { ago ->
        val date = Calendar.getInstance().apply { add(Calendar.DATE, -ago) }.time
        SimpleDateFormat("EEE", Locale.getDefault()).format(date) to prefs.getInt(key.format(date), 0)
    }
    val max = days.maxOf { it.second }.coerceAtLeast(1)

    Text("Last 7 days", Modifier.padding(vertical = 32.dp), fontSize = 18.sp)
    Row(Modifier.fillMaxWidth().height(220.dp)) {
        days.forEach { (day, value) ->
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.Bottom, Alignment.CenterHorizontally) {
                Text("$value", fontSize = 12.sp)
                Box(Modifier.padding(vertical = 6.dp)
                    .size(22.dp, (150f * value / max).coerceAtLeast(4f).dp)
                    .background(Color.White, RoundedCornerShape(6.dp)))
                Text(day, fontSize = 12.sp, color = Muted)
            }
        }
    }
}

private fun isServiceEnabled(context: Context): Boolean {
    val services = Settings.Secure.getString(
        context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    return services.contains("${context.packageName}/")
}