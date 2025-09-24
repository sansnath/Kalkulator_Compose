package com.example.kalkulator_compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorApp()
        }
    }
}

@Composable
fun CalculatorApp() {
    var currentInput by remember { mutableStateOf("") }
    var history by remember { mutableStateOf("") }
    val numbers = remember { mutableStateListOf<Double>() }
    val operators = remember { mutableStateListOf<String>() }
    var isNewOp by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(8.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .statusBarsPadding()
                .background(Color(0xFFEEEEEE), shape = RoundedCornerShape(8.dp))
                .padding(16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = if (history.isEmpty()) currentInput.ifEmpty { "0" } else "$history $currentInput",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.End
            )
        }

        val buttonRows = listOf(
            listOf("(", ")", "C", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=", "")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            buttonRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { label ->
                        if (label.isNotEmpty()) {
                            CalculatorButton(
                                label = label,
                                modifier = Modifier.weight(1f)
                            ) {
                                when (label) {
                                    in "0".."9", "." -> {
                                        if (isNewOp) {
                                            currentInput = ""
                                            isNewOp = false
                                        }
                                        currentInput += label
                                    }
                                    "-" -> {
                                        if (currentInput.isEmpty() || isNewOp) {
                                            currentInput = "(-"
                                            isNewOp = false
                                        } else {

                                            if (currentInput.startsWith("(-") && !currentInput.endsWith(")")) {
                                                currentInput += ")"
                                            }
                                            val value = currentInput.replace("(", "")
                                                .replace(")", "")
                                                .toDoubleOrNull()
                                            if (value != null) {
                                                numbers.add(value)
                                                operators.add("-")
                                                history =
                                                    if (history.isEmpty()) formatNumber(value) + " -"
                                                    else "$history $currentInput -"
                                                currentInput = ""
                                                isNewOp = true
                                            }
                                        }
                                    }
                                    "+", "*", "/" -> {
                                        if (currentInput.startsWith("(-") && !currentInput.endsWith(")")) {
                                            currentInput += ")"
                                        }
                                        val value = currentInput.replace("(", "")
                                            .replace(")", "")
                                            .toDoubleOrNull() ?: return@CalculatorButton
                                        numbers.add(value)
                                        operators.add(label)
                                        history =
                                            if (history.isEmpty()) formatNumber(value) + " $label"
                                            else "$history $currentInput $label"
                                        currentInput = ""
                                        isNewOp = true
                                    }
                                    "=" -> {
                                        if (currentInput.startsWith("(-") && !currentInput.endsWith(")")) {
                                            currentInput += ")"
                                        }
                                        val value = currentInput.replace("(", "")
                                            .replace(")", "")
                                            .toDoubleOrNull() ?: return@CalculatorButton
                                        numbers.add(value)

                                        val nums = numbers.toMutableList()
                                        val ops = operators.toMutableList()

                                        var i = 0
                                        while (i < ops.size) {
                                            if (ops[i] == "*" || ops[i] == "/") {
                                                val result =
                                                    if (ops[i] == "*") nums[i] * nums[i + 1]
                                                    else if (nums[i + 1] != 0.0) nums[i] / nums[i + 1]
                                                    else Double.NaN
                                                nums[i] = result
                                                nums.removeAt(i + 1)
                                                ops.removeAt(i)
                                            } else {
                                                i++
                                            }
                                        }

                                        var result = nums[0]
                                        for (j in ops.indices) {
                                            result = when (ops[j]) {
                                                "+" -> result + nums[j + 1]
                                                "-" -> result - nums[j + 1]
                                                else -> result
                                            }
                                        }

                                        currentInput =
                                            if (!result.isNaN() && result % 1.0 == 0.0)
                                                result.toInt().toString()
                                            else result.toString()

                                        numbers.clear()
                                        operators.clear()
                                        history = ""
                                        isNewOp = true
                                    }
                                    "C" -> {
                                        currentInput = ""
                                        history = ""
                                        numbers.clear()
                                        operators.clear()
                                        isNewOp = true
                                    }
                                    "(", ")" -> {
                                        if (label == "(") {
                                            if (currentInput.isEmpty() || isNewOp) {
                                                currentInput = "("
                                                isNewOp = false
                                            } else {
                                                currentInput += "("
                                            }
                                        } else if (label == ")") {
                                            if (currentInput.isNotEmpty() && !currentInput.endsWith("(")) {
                                                currentInput += ")"
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(80.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun formatNumber(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}
