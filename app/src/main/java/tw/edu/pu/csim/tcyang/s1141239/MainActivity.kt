package tw.edu.pu.csim.tcyang.s1141239

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // 左側區塊（佔畫面寬度約 30%）
        Column(
            modifier = Modifier
                .weight(0.3f)
                .fillMaxHeight()
        ) {
            Text(text = "動物塗鴉 (劉宥男)", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "上下捲動，點選動物", fontSize = 16.sp)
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
                    modifier = Modifier.size(130.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Image(
                    painter = painterResource(id = R.drawable.sheep),
                    contentDescription = "sheep",
                    modifier = Modifier.size(130.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Image(
                    painter = painterResource(id = R.drawable.dove),
                    contentDescription = "dove",
                    modifier = Modifier.size(130.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 右側區塊（佔畫面寬度約 70%）
        Column(
            modifier = Modifier
                .weight(0.7f)
                .fillMaxHeight()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(onClick = { }) {
                    Text("辨識")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { }) {
                    Text("清除")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "請在畫布塗鴉，再按「辨識」", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, Color.Blue)
            ) {
                // v2 純版面，畫布先留空
            }
        }
    }
}