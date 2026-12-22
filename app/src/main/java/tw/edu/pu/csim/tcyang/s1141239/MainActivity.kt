package tw.edu.pu.csim.tcyang.s1141239

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import tw.edu.pu.csim.tcyang.s1141239.ui.theme.S1141239Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            S1141239Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    var promptText by remember { mutableStateOf("上下捲動，點選動物") }
    var targetAnimal by remember { mutableStateOf("") } // "fish", "sheep", "dove"
    var resultText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    // 塗鴉畫面路徑紀錄
    val paths = remember { mutableStateListOf<Path>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }
    var drawTrigger by remember { mutableIntStateOf(0) }

    // ML Kit 塗鴉筆跡座標紀錄（改成 var 方便清除時歸零）
    var inkBuilder by remember { mutableStateOf(Ink.builder()) }
    var strokeBuilder by remember { mutableStateOf<Ink.Stroke.Builder?>(null) }

    // ML Kit 模型與辨識器設定 (zxx-Zsym-x-autodraw)
    val modelIdentifier = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
    }
    val model = remember {
        modelIdentifier?.let { DigitalInkRecognitionModel.builder(it).build() }
    }
    val recognizer = remember {
        model?.let {
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(it).build()
            )
        }
    }
    var isModelDownloaded by remember { mutableStateOf(false) }

    // App 啟動時自動下載辨識模型
    LaunchedEffect(model) {
        if (model != null) {
            val remoteModelManager = RemoteModelManager.getInstance()
            val conditions = DownloadConditions.Builder().build()
            remoteModelManager.download(model, conditions)
                .addOnSuccessListener {
                    isModelDownloaded = true
                }
                .addOnFailureListener {
                    resultText = "模型下載失敗，請確認網路連線"
                }
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // 左側區塊：標題、題目提示、可捲動動物圖片
        Column(
            modifier = Modifier
                .weight(0.3f)
                .fillMaxHeight()
        ) {
            Text(text = "動物塗鴉 (劉宥男)", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = promptText, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.fish),
                    contentDescription = "fish",
                    modifier = Modifier
                        .size(130.dp)
                        .clickable {
                            promptText = "請畫出 幸福魚 (fish)"
                            targetAnimal = "fish"
                        }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Image(
                    painter = painterResource(id = R.drawable.sheep),
                    contentDescription = "sheep",
                    modifier = Modifier
                        .size(130.dp)
                        .clickable {
                            promptText = "請畫出 喜樂羊 (sheep)"
                            targetAnimal = "sheep"
                        }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Image(
                    painter = painterResource(id = R.drawable.dove),
                    contentDescription = "dove",
                    modifier = Modifier
                        .size(130.dp)
                        .clickable {
                            promptText = "請畫出 平安鴿 (dove)"
                            targetAnimal = "dove"
                        }
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 右側區塊：按鈕列與畫布
        Column(
            modifier = Modifier
                .weight(0.7f)
                .fillMaxHeight()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(onClick = {
                    if (paths.isEmpty() && currentPath == null) {
                        resultText = "請先塗鴉"
                    } else if (!isModelDownloaded || recognizer == null) {
                        resultText = "模型下載中，請稍候再按辨識"
                    } else {
                        val ink = inkBuilder.build()
                        recognizer.recognize(ink)
                            .addOnSuccessListener { result ->
                                val recognizedText = result.candidates.firstOrNull()?.text ?: ""
                                resultText = if (recognizedText.equals(targetAnimal, ignoreCase = true)) {
                                    "辨識結果: $recognizedText，答對了！"
                                } else {
                                    "辨識結果: $recognizedText，與題目不符！"
                                }
                            }
                            .addOnFailureListener { e ->
                                resultText = "辨識失敗: ${e.message}"
                            }
                    }
                }) {
                    Text("辨識")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(onClick = {
                    paths.clear()
                    currentPath = null
                    strokeBuilder = null
                    inkBuilder = Ink.builder() // 清空並重建 ML Kit 筆跡紀錄
                    drawTrigger++
                    resultText = "請在畫布塗鴉，再按「辨識」"
                }) {
                    Text("清除")
                }

                Spacer(modifier = Modifier.width(12.dp))
                Text(text = resultText, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, Color.Blue)
                    .clipToBounds()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val newPath = Path().apply {
                                    moveTo(offset.x, offset.y)
                                }
                                currentPath = newPath
                                paths.add(newPath)

                                strokeBuilder = Ink.Stroke.builder().apply {
                                    addPoint(
                                        Ink.Point.create(
                                            offset.x,
                                            offset.y,
                                            System.currentTimeMillis()
                                        )
                                    )
                                }
                                drawTrigger++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                currentPath?.lineTo(pos.x, pos.y)
                                strokeBuilder?.addPoint(
                                    Ink.Point.create(pos.x, pos.y, System.currentTimeMillis())
                                )
                                drawTrigger++
                            },
                            onDragEnd = {
                                strokeBuilder?.let { inkBuilder.addStroke(it.build()) }
                                strokeBuilder = null
                                currentPath = null
                            }
                        )
                    }
            ) {
                val trigger = drawTrigger
                paths.forEach { path ->
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(
                            width = 8f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}