package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.PortfolioState
import com.example.data.TransactionEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun InvestmentScreen(
    viewModel: InvestmentViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.portfolioState.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val balanceHistory by viewModel.balanceHistory.collectAsState()
    val isSimulating by viewModel.isSimulating.collectAsState()

    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Header bar
            InvestmentHeader(
                isSimulating = isSimulating,
                onToggleSim = { viewModel.toggleSimulation() }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Large balance card
                item {
                    BalanceOverviewCard(
                        state = state,
                        isSimulating = isSimulating,
                        onDepositClick = { showDepositDialog = true },
                        onWithdrawClick = { showWithdrawDialog = true }
                    )
                }

                // Balance history performance chart
                item {
                    ChartCard(
                        history = balanceHistory,
                        currentBalance = state.balance
                    )
                }

                // System controls
                item {
                    SettingsControlRow(
                        isSimulating = isSimulating,
                        onToggleSim = { viewModel.toggleSimulation() },
                        onResetPortfolio = { viewModel.resetPortfolio() }
                    )
                }

                // Header for transactions list
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Recent Transactions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSimulating) Color(0xFF00C853) else Color(0xFFFF9100)
                                    )
                            )
                            Text(
                                text = if (isSimulating) "Live Updates Active" else "Live Updates Paused",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Transaction items
                if (transactions.isEmpty()) {
                    item {
                        EmptyTransactionsView()
                    }
                } else {
                    items(transactions, key = { it.id }) { transaction ->
                        TransactionItem(transaction = transaction)
                    }
                }
            }
        }
    }

    // Modal forms
    if (showDepositDialog) {
        DepositMoneyDialog(
            onDismiss = { showDepositDialog = false },
            onConfirm = { amount, note ->
                viewModel.deposit(amount, note)
                showDepositDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawMoneyDialog(
            activeBalance = state.balance,
            onDismiss = { showWithdrawDialog = false },
            onConfirm = { amount, note, onSuccess, onError ->
                viewModel.withdraw(
                    amount = amount,
                    note = note,
                    onSuccess = {
                        showWithdrawDialog = false
                        onSuccess()
                    },
                    onError = { error ->
                        onError(error)
                    }
                )
            }
        )
    }
}

@Composable
fun InvestmentHeader(
    isSimulating: Boolean,
    onToggleSim: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Custom mini glowing logo icon
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF00C853), Color(0xFF00E676))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info, // Placeholder inside container
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "AURA INVEST",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    color = Color(0xFF00C853)
                )
            }

            // Quick sim status chip clickable to play/pause
            Surface(
                onClick = onToggleSim,
                shape = RoundedCornerShape(16.dp),
                color = if (isSimulating) Color(0xFF00C853).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (isSimulating) Color(0xFF00C853) else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isSimulating) Color(0xFF00C853) else Color(0xFFE53935))
                    )
                    Text(
                        text = if (isSimulating) "LIVE" else "PAUSED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSimulating) Color(0xFF00C853) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun BalanceOverviewCard(
    state: PortfolioState,
    isSimulating: Boolean,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("balance_overview_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            // Background Image hero image
            Image(
                painter = painterResource(id = R.drawable.img_investment_hero),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.5f
            )

            // Dark radial/vertical gradient over background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                            startY = 0f
                        )
                    )
            )

            // Foreground Text and Actions
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "TOTAL PORTFOLIO VALUE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.LightGray,
                            letterSpacing = 1.sp
                        )
                        if (isSimulating) {
                            Text(
                                text = "• Real-time Ticking",
                                fontSize = 11.sp,
                                color = Color(0xFF00C853)
                            )
                        }
                    }
                    
                    // Large currency string formatting
                    Text(
                        text = "$${String.format("%,.2f", state.balance)}",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp).testTag("total_balance_text")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val profit = state.totalEarnings >= 0
                        Text(
                            text = (if (profit) "+" else "") + "$${String.format("%,.2f", state.totalEarnings)} total ROI",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (profit) Color(0xFF00C853) else Color(0xFFFF3D00)
                        )
                    }
                }

                // Balance Deposit / Withdraw Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDepositClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00C853),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("deposit_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Deposit", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Button(
                        onClick = onWithdrawClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("withdraw_button")
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Withdraw", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ChartCard(
    history: List<Double>,
    currentBalance: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Real-Time Balance Graph",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Graph Custom Canvas Component
            RealTimeBalanceChart(
                history = history,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "High: $${String.format("%,.2f", history.maxOrNull() ?: currentBalance)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                Text(
                    text = "Low: $${String.format("%,.2f", history.minOrNull() ?: currentBalance)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun RealTimeBalanceChart(
    history: List<Double>,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF00C853))
        }
        return
    }

    val primaryColor = Color(0xFF00C853)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val maxVal = (history.maxOrNull() ?: 1.0) * 1.0005
        val minVal = (history.minOrNull() ?: 0.0) * 0.9995
        val delta = maxVal - minVal

        val points = history.mapIndexed { index, value ->
            val x = if (history.size > 1) {
                index * (width / (history.size - 1))
            } else {
                width / 2f
            }
            val y = if (delta != 0.0) {
                height - ((value - minVal) / delta * height).toFloat()
            } else {
                height / 2f
            }
            Offset(x, y)
        }

        // Draw horizontal grid lines
        val gridLines = 3
        for (i in 0..gridLines) {
            val y = i * (height / gridLines)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f
            )
        }

        // Draw bezier path connected beautifully
        if (points.size > 1) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val pPrev = points[i - 1]
                    val pCurr = points[i]
                    val controlX = (pPrev.x + pCurr.x) / 2f
                    cubicTo(controlX, pPrev.y, controlX, pCurr.y, pCurr.x, pCurr.y)
                }
            }

            // Draw translucent shadow path underneath
            val fillPath = Path().apply {
                addPath(path)
                lineTo(points.last().x, height)
                lineTo(points.first().x, height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.2f), Color.Transparent),
                    startY = points.map { it.y }.minOrNull() ?: 0f,
                    endY = height
                )
            )

            // Draw line
            drawPath(
                path = path,
                color = primaryColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Draw pulsing dynamic highlight on the last point
            val lastPoint = points.last()
            drawCircle(
                color = primaryColor.copy(alpha = 0.3f),
                radius = 12.dp.toPx(),
                center = lastPoint
            )
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = lastPoint
            )
            drawCircle(
                color = primaryColor,
                radius = 4.dp.toPx(),
                center = lastPoint
            )
        }
    }
}

@Composable
fun SettingsControlRow(
    isSimulating: Boolean,
    onToggleSim: () -> Unit,
    onResetPortfolio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Market Live Engine",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Updates balance live in database",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = isSimulating,
                    onCheckedChange = { onToggleSim() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF00C853),
                        checkedTrackColor = Color(0xFF00C853).copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.testTag("simulator_switch")
                )
            }

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            OutlinedButton(
                onClick = onResetPortfolio,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_demo_button")
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset Demo Portfolio to $5,000", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: TransactionEntity,
    modifier: Modifier = Modifier
) {
    val formatter = remember { SimpleDateFormat("hh:mm:ss a • MMM dd, yyyy", Locale.US) }
    val formattedTime = remember(transaction.timestamp) { formatter.format(Date(transaction.timestamp)) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transaction_item_${transaction.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Colored Circle icon container based on Transaction type
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            when (transaction.type) {
                                "DEPOSIT" -> Color(0xFF00C853).copy(alpha = 0.15f)
                                "WITHDRAWAL" -> Color(0xFFE53935).copy(alpha = 0.15f)
                                "YIELD" -> Color(0xFF00B0FF).copy(alpha = 0.15f)
                                else -> Color(0xFFFF9100).copy(alpha = 0.15f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (transaction.type) {
                            "DEPOSIT" -> Icons.Default.Add
                            "WITHDRAWAL" -> Icons.Default.Share // representing out/away
                            "YIELD" -> Icons.Default.Star
                            else -> Icons.Default.Warning // representing slip
                        },
                        contentDescription = null,
                        tint = when (transaction.type) {
                            "DEPOSIT" -> Color(0xFF00C853)
                            "WITHDRAWAL" -> Color(0xFFE53935)
                            "YIELD" -> Color(0xFF00B0FF)
                            else -> Color(0xFFFF9100)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Title and note details
                Column {
                    Text(
                        text = when (transaction.type) {
                            "DEPOSIT" -> "Deposit Success"
                            "WITHDRAWAL" -> "Withdrawal Success"
                            "YIELD" -> "Market Growth Yield"
                            else -> "Market Fluctuation"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = transaction.note,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formattedTime,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Amount details
            Text(
                text = (if (transaction.type == "DEPOSIT" || transaction.type == "YIELD") "+" else "-") +
                        "$${String.format("%,.2f", transaction.amount)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = when (transaction.type) {
                    "DEPOSIT" -> Color(0xFF00C853)
                    "YIELD" -> Color(0xFF00C853)
                    "WITHDRAWAL" -> Color(0xFFE53935)
                    else -> Color(0xFFFF9100)
                },
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun EmptyTransactionsView(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No Transaction History",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Deposit funds to begin investing.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DepositMoneyDialog(
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, note: String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("deposit_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Deposit Cash",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { input ->
                        amount = input
                        error = null
                    },
                    label = { Text("Deposit Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = error != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_amount_field")
                )

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional references)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_note_field")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val doubleAmount = amount.toDoubleOrNull()
                            if (doubleAmount == null || doubleAmount <= 0) {
                                error = "Please enter a valid amount greater than $0"
                            } else {
                                onConfirm(doubleAmount, note)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853), contentColor = Color.Black),
                        modifier = Modifier.testTag("confirm_deposit_button")
                    ) {
                        Text("Deposit", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun WithdrawMoneyDialog(
    activeBalance: Double,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, note: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("withdraw_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Withdraw Cash",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Available Balance: $${String.format("%,.2f", activeBalance)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { input ->
                        amount = input
                        error = null
                    },
                    label = { Text("Withdrawal Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = error != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_field")
                )

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Target accounts)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_note_field")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val doubleAmount = amount.toDoubleOrNull()
                            if (doubleAmount == null || doubleAmount <= 0) {
                                error = "Please enter a valid amount greater than $0"
                            } else if (doubleAmount > activeBalance) {
                                error = "Insufficient funds. Maximum available is $${String.format("%,.2f", activeBalance)}"
                            } else {
                                onConfirm(
                                    doubleAmount,
                                    note,
                                    {
                                        // Success
                                    },
                                    { errMessage ->
                                        error = errMessage
                                    }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("confirm_withdraw_button")
                    ) {
                        Text("Withdraw", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
