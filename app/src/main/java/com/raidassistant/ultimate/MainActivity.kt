package com.raidassistant.ultimate

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RaidApp() }
    }
}

@Composable
fun RaidApp() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("Dashboard") }
    var ocrText by remember { mutableStateOf("") }
    var ocrStatus by remember { mutableStateOf("اختار Screenshot من اللعبة لتحليل النص الظاهر.") }
    var selectedTasks by remember { mutableStateOf(setOf<String>()) }
    var champion by remember { mutableStateOf("Kael / starter damage dealer") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            ocrStatus = "جاري قراءة الصورة..."
            try {
                val image = InputImage.fromFilePath(context, uri)
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image)
                    .addOnSuccessListener { result ->
                        ocrText = result.text
                        ocrStatus = if (result.text.isBlank()) "لم يتم العثور على نص واضح. جرّب Screenshot أوضح." else "تم استخراج النص. التحليل مساعد وليس تحكمًا باللعبة."
                    }.addOnFailureListener { ocrStatus = "فشل OCR: ${it.localizedMessage}" }
            } catch (e: Exception) { ocrStatus = "تعذر فتح الصورة: ${e.localizedMessage}" }
        }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFFFFC247), background = androidx.compose.ui.graphics.Color(0xFF071827), surface = androidx.compose.ui.graphics.Color(0xFF12334A))) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("RAID AI ASSISTANT", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Text("Ultimate • Strategy, roster & progression planner")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Dashboard","Champions","Gear","Missions","Screenshot").forEach { label ->
                        FilterChip(selected = tab == label, onClick = { tab = label }, label = { Text(label) })
                    }
                }
                when(tab) {
                    "Dashboard" -> {
                        Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("حسابك: خطة التطوير", style = MaterialTheme.typography.titleLarge)
                            Text("1) ركّز مواردك على بطل رئيسي واحد حتى 6★.")
                            Text("2) لا تستهلك الأبطال النادرين قبل مراجعة مهاراتهم واستخداماتهم.")
                            Text("3) ارفع السرعة والدقة حسب دور البطل ومتطلبات المرحلة.")
                            Text("4) اجمع المهام اليومية والمكافآت يدويًا من داخل اللعبة.")
                        } }
                        Card { Column(Modifier.padding(16.dp)) { Text("مساعد آمن", style = MaterialTheme.typography.titleMedium); Text("التطبيق يخطط ويحلل صور الشاشة، ولا ينفذ نقرات تلقائية أو يتخطى الإعلانات أو يدخل مباريات نيابة عنك.") } }
                    }
                    "Champions" -> {
                        Text("Champion Advisor", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(champion, { champion = it }, label = { Text("اسم البطل / معلوماته") }, modifier = Modifier.fillMaxWidth())
                        Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("توصية عامة للبطل")
                            Text("• حدّد الدور: Nuker / Support / Control / Healer / Boss specialist.")
                            Text("• الأولوية للمبتدئ: بطل حملة قادر على إنهاء Stage 12-3 Brutal بكفاءة.")
                            Text("• 6★ ورفع المستوى قبل صرف الكتب النادرة.")
                            Text("• احتفظ بأبطال الفاكشن وورز والـDoom Tower المتخصصين.")
                            Text("• التوصية تتغير حسب مهارات البطل ومرحلة حسابك.")
                        } }
                    }
                    "Gear" -> {
                        Text("Gear & Artifact Optimizer", style = MaterialTheme.typography.titleLarge)
                        listOf("Campaign farmer" to "SPD + CRIT RATE + ATK/CRIT DMG حسب الوصول للضربات الحرجة",
                            "Support / Controller" to "SPD + HP% / DEF% + ACC عند الحاجة لتطبيق Debuffs",
                            "Clan Boss" to "SPD tuning + survivability + ACC + أبطال بقدرات مفيدة للبوس",
                            "Arena Nuker" to "سرعة الفريق + CRIT RATE 100% + CRIT DMG + ATK").forEach { (a,b) ->
                            Card { Column(Modifier.padding(14.dp)) { Text(a, style = MaterialTheme.typography.titleMedium); Text(b) } }
                        }
                        Text("لا يوجد اختيار تلقائي للعتاد داخل اللعبة؛ استخدم هذه الأولويات كخطة تجهيز.")
                    }
                    "Missions" -> {
                        Text("Daily checklist & rewards", style = MaterialTheme.typography.titleLarge)
                        val tasks = listOf("Daily quests: إنهاء جميع المهام","Arena: استخدام محاولات الأرينا","Campaign / Dungeon: صرف الطاقة","Clan Boss: استخدام مفاتيح البوس","Claim: جمع المكافآت المكتملة","Advanced / Weekly quests: مراجعة التقدم")
                        tasks.forEach { task -> Row { Checkbox(checked = task in selectedTasks, onCheckedChange = { selectedTasks = if(it) selectedTasks + task else selectedTasks - task }); Text(task, Modifier.padding(top=12.dp)) } }
                        Text("إنجاز: ${selectedTasks.size}/${tasks.size}")
                        Button(onClick = { selectedTasks = emptySet() }) { Text("Reset checklist") }
                    }
                    else -> {
                        Text("Screenshot OCR Analyzer", style = MaterialTheme.typography.titleLarge)
                        Button(onClick = { picker.launch("image/*") }) { Text("اختيار صورة من الهاتف") }
                        Text(ocrStatus)
                        if (ocrText.isNotBlank()) Card { Text(ocrText, Modifier.padding(14.dp)) }
                        Text("القراءة تعتمد على وضوح الصورة واللغة الظاهرة، ولا تستنتج تلقائيًا بيانات غير موجودة فيها.")
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("نسخة 1.0 • Offline strategy helper • No game automation", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
