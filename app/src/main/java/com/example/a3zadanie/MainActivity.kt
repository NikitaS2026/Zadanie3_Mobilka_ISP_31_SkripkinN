package com.example.a3zadanie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MaterialTheme {
                var currentScreen by rememberSaveable { mutableStateOf(1) }

                when (currentScreen) {
                    1 -> MainSplashScreen(onNavigate = { currentScreen = 2 })
                    2 -> MyCalculatorScreen(onNext = { currentScreen = 3 })
                    3 -> ConverterScreen(onBack = { currentScreen = 2 })
                }
            }
        }
    }
}

@Composable
fun MainSplashScreen(onNavigate: () -> Unit) {
    val mainGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFA5F1BB),
            Color(0xFF81D4FA)
        )
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            //Ради утяжеления задания решил написаить калькулятор кодом
            CalculatorVectorIcon()

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "SIMPLE CALCULATOR",
                color = Color.White,
                fontSize = 20.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.labelLarge
            )

            //кнопка для перехода на экран калькулятора
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = onNavigate,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Приступить к работе", color = Color.White)
            }
        }
    }
}

@Composable
fun CalculatorVectorIcon() {
    //внешность калькулятора и границы
    Column(
        modifier = Modifier
            .size(120.dp)
            .border(5.dp, Color.White, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(25.dp)
                .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                .border(2.dp, Color.White, RoundedCornerShape(4.dp))
        )

        //  типо кнопки на калькуляторе
        repeat(3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 14.dp)
                            .background(Color.White, RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}

//задание 3
@Composable
fun MyCalculatorScreen(onNext: () -> Unit) {
    // Состояния калькулятора (сохраняются при повороте)
    var display by rememberSaveable { mutableStateOf("0") }
    var operand by rememberSaveable { mutableStateOf(0.0) }
    var operator by rememberSaveable { mutableStateOf("") }
    var isNewInput by rememberSaveable { mutableStateOf(true) }

    val mainGradient = Brush.verticalGradient(listOf(Color(0xFFA5F1BB), Color(0xFF81D4FA)))

    Box(modifier = Modifier.fillMaxSize().background(mainGradient), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.padding(20.dp),
            color = Color.White,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(2.dp, Color(0xFF81D4FA))
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {

                // Табло калькулятора
                Box(modifier = Modifier.fillMaxWidth().height(70.dp).border(1.dp, Color.Black).padding(8.dp)) {
                    Text(text = operator, modifier = Modifier.align(Alignment.TopStart), fontSize = 24.sp)
                    Text(text = display, modifier = Modifier.align(Alignment.BottomEnd), fontSize = 36.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                //кнопки операций
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("+", "-", "/", "X").forEach { op ->
                        Button(onClick = {
                            operand = display.toDoubleOrNull() ?: 0.0
                            operator = op
                            isNewInput = true
                        }, modifier = Modifier.weight(1f).padding(2.dp)) { Text(op) }
                    }
                }

                //кнопки цифр и управления
                val buttons = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "=")
                )

                buttons.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        row.forEach { label ->
                            Button(
                                onClick = {
                                    when (label) {
                                        "C" -> { display = "0"; operand = 0.0; operator = ""; isNewInput = true }
                                        "=" -> {
                                            val current = display.toDoubleOrNull() ?: 0.0
                                            val result = when (operator) {
                                                "+" -> operand + current
                                                "-" -> operand - current
                                                "X" -> operand * current
                                                "/" -> if (current != 0.0) operand / current else 0.0
                                                else -> current
                                            }
                                            display = if (result % 1 == 0.0) result.toInt().toString() else result.toString()
                                            operator = ""
                                            isNewInput = true
                                        }
                                        else -> {
                                            if (isNewInput) { display = label; isNewInput = false }
                                            else display += label
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).padding(2.dp),
                                shape = RoundedCornerShape(4.dp)
                            ) { Text(label) }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Кнопка перехода к переводам
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                    Text("Перейти к переводу")
                }
            }
        }
    }
}

//задание 2
@Composable
fun ConverterScreen(onBack: () -> Unit) {
    val mainGradient = Brush.verticalGradient(colors = listOf(Color(0xFFA5F1BB), Color(0xFF81D4FA)))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(mainGradient)
            .verticalScroll(rememberScrollState())
            .padding(top = 60.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ЭКРАН ПЕРЕВОДОВ", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        ConversionItem("Градусы в Радианы (a*π/180)") { (it.toDoubleOrNull() ?: 0.0) * Math.PI / 180.0 }
        ConversionItem("Километры в Мили (1 км = 0.62)") { (it.toDoubleOrNull() ?: 0.0) * 0.62 }
        ConversionItem("Метры в Футы (1 м = 3.28)") { (it.toDoubleOrNull() ?: 0.0) * 3.28 }

        ConversionItem("Dec в HEX (Шестнадцатеричное)") {
            val num = it.toIntOrNull() ?: 0
            Integer.toHexString(num).uppercase()
        }
        ConversionItem("Dec в BIN (Двоичное)") {
            val num = it.toIntOrNull() ?: 0
            Integer.toBinaryString(num).uppercase()
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад", color = Color(0xFF5D9CEC))
        }
    }
}

@Composable
fun ConversionItem(title: String, formula: (String) -> Any) {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("0") }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
    ) {
        Column(modifier = Modifier.padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                //ввод
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ввод") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Text(" → ", fontSize = 20.sp, modifier = Modifier.padding(horizontal = 8.dp))

                // результат
                Box(
                    modifier = Modifier.weight(1f).height(56.dp).background(Color.LightGray.copy(0.2f), RoundedCornerShape(4.dp)).border(1.dp, Color.Gray, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(result.toString(), fontWeight = FontWeight.Bold)
                }
            }

            //кнопка рассчитать
            Button(
                onClick = { result = formula(input).toString() },
                modifier = Modifier.padding(top = 10.dp).height(35.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
            ) {
                Text("Рассчитать", fontSize = 12.sp)
            }
        }
    }
}