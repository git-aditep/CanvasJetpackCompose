package com.example.canvasjetpackcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.io.OutputStream
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // เรียกหน้าจอหลักของแอป
                MainScreen()
            }
        }
    }

    @Composable
    fun MainScreen() {
        val graphicsLayer = rememberGraphicsLayer()
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        var textInput by remember { mutableStateOf("LOVE") }

        // ✅ 1. เพิ่มตัวแปรเก็บ FontFamily ที่อัปโหลด
        var customFontFamily by remember { mutableStateOf<FontFamily?>(null) }

        // ✅ 2. สร้าง Launcher สำหรับเลือกไฟล์ (.ttf, .otf)
        val fontPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
            contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                val file = copyUriToCache(context, it)
                if (file != null && file.exists()) {
                    // สร้าง FontFamily จากไฟล์ในเครื่อง
                    customFontFamily = FontFamily(
                        androidx.compose.ui.text.font.Font(file)
                    )
                    Toast.makeText(context, "Font Uploaded Successfully!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val styles = listOf("Classic", "Tag", "Throw-up", "Blockbuster", "Wildstyle", "Character", "Neon", "Shadow")
        var selectedStyle by remember { mutableStateOf(styles[0]) }

        // 1. เพิ่มรายการ Background
        val backgrounds = listOf("White", "Black", "Grid", "Dots", "Sunset", "Brick Wall")
        var selectedBg by remember { mutableStateOf(backgrounds[0]) }

        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    scope.launch {
                        if (graphicsLayer.size.width > 0 && graphicsLayer.size.height > 0) {
                            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            saveBitmapToGallery(context, bitmap)
                        }
                    }
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Export Image")
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // ส่วนรับข้อความ
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    label = { Text("Enter Graffiti Text") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )

                // ✅ 3. เพิ่มปุ่ม Upload Font
                androidx.compose.material3.Button(
                    onClick = { fontPickerLauncher.launch("font/*") },
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                ) {
                    Text("Upload Custom Font (.otf, .ttf)")
                }

                // 2. แถบเมนูเลือก Text Style
                Text("Text Style:", Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.labelMedium)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(styles) { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = { selectedStyle = style },
                            label = { Text(style) }
                        )
                    }
                }

                // 1. คำนวณข้อความอธิบาย (โค้ดเดิม)
                val styleDescription = when (selectedStyle) {
                    "Tag" -> "สไตล์การเขียนด้วยปากกาหัวตัด เน้นความเร็วและลายเส้นที่เรียบง่าย"
                    "Throw-up" -> "ตัวอักษรทรงฟองสบู่ (Bubble letters) มีเส้นขอบหนาและดูนูนเด่น"
                    "Blockbuster" -> "เน้นความแข็งแรงด้วยมิติแบบ 3D ดูเหมือนก้อนอิฐขนาดใหญ่"
                    "Wildstyle" -> "สไตล์ที่ซับซ้อน มีการใช้สีไล่เฉดและเส้นสายฟ้าพาดผ่าน"
                    "Character" -> "เน้นสีสันสดใสแบบการ์ตูน ดูสนุกสนานและมีชีวิตชีวา"
                    "Neon" -> "เลียนแบบหลอดไฟนีออน มีแสงฟุ้งกระจายรอบตัวอักษร"
                    "Shadow" -> "เน้นมิติด้วยเงาซ้อน ให้ลุคเหมือนสติกเกอร์ที่แปะบนกำแพง"
                    else -> "สไตล์ดั้งเดิม เน้นสีไล่ระดับที่ดูสะอาดตาและทันสมัย"
                }

                // ✅ 2. เปลี่ยน UI คำอธิบายให้ชัดเจนขึ้นด้วย Card
                androidx.compose.material3.Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = styleDescription,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. แถบเมนูเลือก Background
                Text("Background:", Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.labelMedium)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(backgrounds) { bg ->
                        FilterChip(
                            selected = selectedBg == bg,
                            onClick = { selectedBg = bg },
                            label = { Text(bg) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))


                // ✅ 4. ส่ง customFontFamily เข้าไปใน Canvas
                GraffitiLoveWindStyleCanvas(
                    text = textInput,
                    selectedStyle = selectedStyle,
                    selectedBg = selectedBg,
                    customFont = customFontFamily, // เพิ่ม parameter นี้
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(graphicsLayer)
                        }
                )
            }
        }
    }


    @Composable
    fun GraffitiLoveWindStyleCanvas(
        text: String,
        selectedStyle: String,
        selectedBg: String,
        modifier: Modifier = Modifier,
        customFont: FontFamily?
    ) {
        val textMeasurer = rememberTextMeasurer()

        // 1. นิยาม TextStyle พื้นฐานสำหรับแต่ละสไตล์
        val textStyle = when (selectedStyle) {
            "Tag" -> TextStyle(
                fontSize = 90.sp,
                fontFamily = customFont, // ✅ นำไปใช้งาน
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
                brush = SolidColor(Color.Black),
                letterSpacing = (-5).sp
            )
            "Throw-up" -> TextStyle(
                fontSize = 110.sp,
                fontWeight = FontWeight.ExtraBold,
                brush = SolidColor(Color.White),
            )
            "Blockbuster" -> TextStyle(
                fontSize = 95.sp,
                fontWeight = FontWeight.Black,
                brush = SolidColor(Color(0xFFEEEEEE)),
            )
            "Wildstyle" -> TextStyle(
                fontSize = 90.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                brush = Brush.horizontalGradient(listOf(Color.Red, Color.Yellow, Color.Magenta)),
            )
            "Character" -> TextStyle(
                fontSize = 90.sp,
                fontWeight = FontWeight.Bold,
                brush = SolidColor(Color(0xFFFFEB3B)),
            )
            "Neon" -> TextStyle(
                fontSize = 90.sp,
                fontWeight = FontWeight.ExtraBold,
                brush = SolidColor(Color.White),
            )
            "Shadow" -> TextStyle(
                fontSize = 90.sp,
                fontWeight = FontWeight.Black,
                brush = SolidColor(Color.White),
            )
            // ... เพิ่ม fontFamily = customFont ให้กับทุก Case ใน when ...
            else -> TextStyle(
                fontSize = 90.sp,
                fontFamily = customFont, // ✅ นำไปใช้งาน
                fontWeight = FontWeight.Black,
                brush = Brush.verticalGradient(listOf(Color.Cyan, Color.Blue))
            )
        }

        Canvas(modifier = modifier) {
            // --- ส่วนวาด Background (คงเดิมตามที่คุณเลือก) ---
            drawBackground(selectedBg, size) // แยกฟังก์ชันเพื่อความสะอาด

            val textLayoutResult = textMeasurer.measure(text, textStyle)
            val xPos = (size.width - textLayoutResult.size.width) / 2
            val yPos = (size.height - textLayoutResult.size.height) / 2
            val center = Offset(xPos + textLayoutResult.size.width / 2, yPos + textLayoutResult.size.height / 2)

            // --- 2. เพิ่มลูกเล่นพิเศษตามสไตล์ (Special Effects) ---
            when (selectedStyle) {
                "Throw-up" -> {
                    // วาดเส้นขอบหนาๆ (Outline) สีดำรอบตัวอักษรสีขาว
                    drawText(
                        textMeasurer = textMeasurer, text = text, topLeft = Offset(xPos, yPos),
                        style = textStyle.copy(
                            brush = SolidColor(Color.Black),
                            drawStyle = Stroke(width = 15f, join = StrokeJoin.Round)
                        )
                    )
                }
                "Blockbuster" -> {
                    // วาดเงา 3D แบบหนา (Extruded Effect)
                    for (i in 1..10) {
                        drawText(
                            textMeasurer = textMeasurer, text = text,
                            topLeft = Offset(xPos + i * 2, yPos + i * 2),
                            style = textStyle.copy(brush = SolidColor(Color.DarkGray))
                        )
                    }
                }
                "Neon" -> {
                    // วาดแสงฟุ้ง (Glow) หลายชั้น
                    val neonColor = Color.Green
                    for (blur in listOf(10f, 20f, 40f)) {
                        drawText(
                            textMeasurer = textMeasurer, text = text, topLeft = Offset(xPos, yPos),
                            style = textStyle.copy(
                                brush = SolidColor(neonColor),
                                shadow = Shadow(neonColor, Offset.Zero, blur)
                            )
                        )
                    }
                }
                "Wildstyle" -> {
                    // เพิ่มเส้นสายฟ้าหรือหนาม (Spikes)
                    for (i in 0 until 5) {
                        val yLine = yPos + (textLayoutResult.size.height / 6) * (i + 1)
                        drawLine(
                            color = Color.Yellow,
                            start = Offset(xPos - 40f, yLine),
                            end = Offset(xPos + textLayoutResult.size.width + 40f, yLine),
                            strokeWidth = 4f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                        )
                    }
                }
                "Tag" -> {
                    // วาดรอยหยดหมึก (Drip effect) จางๆ
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color.Black, Color.Transparent)),
                        topLeft = Offset(xPos + 20f, yPos + textLayoutResult.size.height - 10f),
                        size = Size(10f, 100f),
                        alpha = 0.5f
                    )
                }
                "Shadow" -> {
                    // วาดเงาซ้อนขอบขาว (Sticker Look)
                    drawText(
                        textMeasurer = textMeasurer, text = text, topLeft = Offset(xPos + 10f, yPos + 10f),
                        style = textStyle.copy(brush = SolidColor(Color.Black.copy(alpha = 0.3f)))
                    )
                }
            }

            // 3. วาดตัวอักษรหลัก (Main Text) ทับด้านบนสุด
            drawText(textLayoutResult = textLayoutResult, topLeft = Offset(xPos, yPos))
        }
    }

    // ฟังก์ชันช่วยวาดพื้นหลัง
    fun DrawScope.drawBackground(selectedBg: String, size: Size) {
        when (selectedBg) {
            "White" -> drawRect(Color.White)
            "Black" -> drawRect(Color.Black)
            "Sunset" -> drawRect(Brush.verticalGradient(listOf(Color(0xFFFF5F6D), Color(0xFFFFC371))))
            "Grid" -> {
                drawRect(Color.White)
                val step = 30.dp.toPx()
                for (x in 0 until size.width.toInt() step step.toInt()) {
                    drawLine(Color.LightGray.copy(0.5f), Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height))
                }
                for (y in 0 until size.height.toInt() step step.toInt()) {
                    drawLine(Color.LightGray.copy(0.5f), Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()))
                }
            }
            "Dots" -> {
                drawRect(Color(0xFFF5F5F5))
                val step = 25.dp.toPx()
                for (x in 0 until size.width.toInt() step step.toInt()) {
                    for (y in 0 until size.height.toInt() step step.toInt()) {
                        drawCircle(Color.LightGray, radius = 2.dp.toPx(), center = Offset(x.toFloat(), y.toFloat()))
                    }
                }
            }
            "Brick Wall" -> {
                drawRect(Color(0xFF8D6E63))
                val brickW = 60.dp.toPx()
                val brickH = 30.dp.toPx()
                for (y in 0 until size.height.toInt() step brickH.toInt()) {
                    val offset = if ((y / brickH.toInt()) % 2 == 0) -brickW / 2 else 0f
                    for (x in offset.toInt() until size.width.toInt() + brickW.toInt() step brickW.toInt()) {
                        drawRect(Color(0xFFA52A2A), Offset(x.toFloat() + 2f, y.toFloat() + 2f),
                            Size(brickW - 4f, brickH - 4f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * ฟังก์ชันสำหรับบันทึก Bitmap ลงในแกลเลอรี่ของเครื่อง
 */
fun saveBitmapToGallery(context: Context, bitmap: Bitmap) {
    val appContext = context.applicationContext
    val filename = "Graffiti_${System.currentTimeMillis()}.jpg"
    var fos: OutputStream? = null

    // ตั้งค่า Metadata สำหรับไฟล์ที่จะบันทึก
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        // สำหรับ Android 10 ขึ้นไป กำหนดโฟลเดอร์ Pictures/GraffitiCanvas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/GraffitiCanvas")
            put(MediaStore.MediaColumns.IS_PENDING, 1) // แจ้งว่ากำลังเขียนไฟล์
        }
    }

    val contentResolver = context.contentResolver
    val imageUri =
        contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

    imageUri?.let { uri ->
        try {
            // เปิด stream เพื่อเขียนข้อมูล Bitmap ลงในไฟล์
            fos = appContext.contentResolver.openOutputStream(uri)
            fos?.use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
            }
            // ปิดสถานะ IS_PENDING เมื่อเขียนเสร็จ (Android 10+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                contentResolver.update(uri, contentValues, null, null)
            }
            Toast.makeText(context, "บันทึกรูปภาพเรียบร้อยแล้ว!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun copyUriToCache(context: Context, uri: android.net.Uri): java.io.File? {
    val inputStream = context.contentResolver.openInputStream(uri) ?: return null
    val file = java.io.File(context.cacheDir, "custom_font.ttf") // ตั้งชื่อไฟล์ชั่วคราว
    file.outputStream().use { outputStream ->
        inputStream.copyTo(outputStream)
    }
    return file
}