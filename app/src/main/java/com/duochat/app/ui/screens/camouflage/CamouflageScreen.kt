package com.duochat.app.ui.screens.camouflage

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

@Composable
fun CamouflageScreen(
    onUnlock: () -> Unit,
    secretPin: String = "1234"
) {
    val context = LocalContext.current
    var expression by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }
    var showHint by remember { mutableStateOf(false) }

    fun evaluate() {
        if (expression == secretPin || expression.endsWith(secretPin)) {
            Toast.makeText(context, "DuoChat Terbuka 🔓", Toast.LENGTH_SHORT).show()
            onUnlock()
            return
        }

        try {
            val sanitized = expression
                .replace("×", "*")
                .replace("÷", "/")

            val result = simpleEvaluate(sanitized)
            resultText = if (result % 1.0 == 0.0) {
                result.toLong().toString()
            } else {
                String.format("%.4f", result).trimEnd('0').trimEnd('.')
            }
        } catch (_: Exception) {
            resultText = "Error"
        }
    }

    fun onButtonClick(label: String) {
        when (label) {
            "C" -> {
                expression = ""
                resultText = "0"
            }
            "DEL" -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                }
            }
            "=" -> {
                evaluate()
            }
            "+", "-", "×", "÷", "%" -> {
                if (expression.isNotEmpty() && !expression.last().isOperator()) {
                    expression += label
                }
            }
            else -> {
                expression += label
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(AccentEmerald, CircleShape)
                            .border(1.dp, InkBlack, CircleShape)
                    )
                    Spacer(modifier = Modifier.padding(start = 6.dp))
                    Text(
                        text = "Kalkulator Sistem",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }

                NeubrutalistIconButton(
                    onClick = { showHint = !showHint },
                    size = 36.dp,
                    backgroundColor = SurfaceCrisp
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Bantuan",
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (showHint) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .background(AccentYellow, RoundedCornerShape(10.dp))
                        .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "💡 Petunjuk Kamuflase: Ketik '$secretPin' lalu tekan '=' untuk membuka DuoChat.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                }
            }

            // Display Screen (Neubrutalist Display Card)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.dp)
                        .background(InkBlack, RoundedCornerShape(18.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCrisp, RoundedCornerShape(18.dp))
                        .border(2.5.dp, InkBlack, RoundedCornerShape(18.dp))
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = expression.ifEmpty { " " },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.End,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = resultText,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }

            // Keypad Grid
            val buttons = listOf(
                listOf("C", "DEL", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "=", "🔓")
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                buttons.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { label ->
                            val isOperator = label in listOf("+", "-", "×", "÷", "%")
                            val isAction = label in listOf("C", "DEL")
                            val isEquals = label == "="
                            val isSecret = label == "🔓"

                            val bg = when {
                                isEquals -> PrimaryPink
                                isOperator -> AccentYellow
                                isAction -> AccentCoral
                                isSecret -> AccentEmerald
                                else -> SurfaceCrisp
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                CalculatorKey(
                                    label = label,
                                    backgroundColor = bg,
                                    onClick = {
                                        if (isSecret) {
                                            evaluate()
                                        } else {
                                            onButtonClick(label)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CalculatorKey(
    label: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        // Shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = 2.5.dp)
                .background(InkBlack, RoundedCornerShape(14.dp))
        )

        // Key Surface
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(backgroundColor, RoundedCornerShape(14.dp))
                .border(2.dp, InkBlack, RoundedCornerShape(14.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (label == "DEL") {
                Icon(
                    imageVector = Icons.Default.Backspace,
                    contentDescription = "Delete",
                    tint = InkBlack,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = label,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBlack
                )
            }
        }
    }
}

private fun Char.isOperator(): Boolean {
    return this == '+' || this == '-' || this == '×' || this == '÷' || this == '%' || this == '*' || this == '/'
}

// Simple mathematical evaluation helper
private fun simpleEvaluate(str: String): Double {
    val tokens = mutableListOf<String>()
    var current = ""
    for (ch in str) {
        if (ch in "+-*/%") {
            if (current.isNotEmpty()) {
                tokens.add(current)
                current = ""
            }
            tokens.add(ch.toString())
        } else {
            current += ch
        }
    }
    if (current.isNotEmpty()) tokens.add(current)

    if (tokens.isEmpty()) return 0.0

    // Multiply, divide, modulo pass
    val intermediate = mutableListOf<String>()
    var i = 0
    while (i < tokens.size) {
        val t = tokens[i]
        if (t == "*" || t == "/" || t == "%") {
            val left = intermediate.removeAt(intermediate.size - 1).toDouble()
            val right = tokens[i + 1].toDouble()
            val res = when (t) {
                "*" -> left * right
                "/" -> if (right == 0.0) 0.0 else left / right
                "%" -> left % right
                else -> 0.0
            }
            intermediate.add(res.toString())
            i += 2
        } else {
            intermediate.add(t)
            i++
        }
    }

    // Add, subtract pass
    var total = intermediate[0].toDouble()
    var j = 1
    while (j < intermediate.size) {
        val op = intermediate[j]
        val right = intermediate[j + 1].toDouble()
        if (op == "+") total += right
        if (op == "-") total -= right
        j += 2
    }
    return total
}
