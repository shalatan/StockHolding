package com.shalatan.shashanktask.ui.home.presentation

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shalatan.shashanktask.core.utils.formattedIndianRupee
import com.shalatan.shashanktask.core.utils.toIndianCurrencyFormat
import com.shalatan.shashanktask.ui.home.domain.model.Holding
import com.shalatan.shashanktask.ui.home.domain.model.PortfolioSummary
import com.shalatan.shashanktask.ui.theme.ShashankTaskTheme

@Composable
fun HomeRoot(
    viewModel: HomeViewModel = viewModel(), modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Log.e("SHA_DEBUG", "HomeRoot: $state")
    HomeScreen(
        state = state, onAction = viewModel::onAction, modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    state: HomeContract.State,
    onAction: (HomeContract.Action) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.isLoading && state.holdings.isEmpty() -> {
                // Initial loading state
                LoadingScreen()
            }

            state.error != null && state.holdings.isEmpty() -> {
                // Error state with no data
                ErrorScreen(
                    message = state.error, onRetry = { onAction(HomeContract.Action.LoadHoldings) })
            }

            state.holdings.isNotEmpty() -> {
                // Success state with data
                HoldingsContent(
                    holdings = state.holdings,
                    portfolioSummary = state.portfolioSummary,
                    isSummaryExpanded = state.isSummaryExpanded,
                    onToggleSummary = { onAction(HomeContract.Action.ToggleSummaryExpansion) },
                    modifier = modifier
                )
            }
        }
    }
}


@Composable
private fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorScreen(
    message: String, onRetry: () -> Unit, modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Surface(
                onClick = onRetry,
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "Retry",
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun HoldingsContent(
    holdings: List<Holding>,
    portfolioSummary: PortfolioSummary?,
    isSummaryExpanded: Boolean,
    onToggleSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Holdings List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(holdings, key = { it.symbol }) { holding ->
                HoldingItem(
                    holding = holding, modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 16.dp)
                )
                HorizontalDivider()
            }

            item {
                Spacer(modifier = Modifier.height(80.dp)) // Space for bottom summary
            }
        }

        // Portfolio Summary (Bottom Sheet)
        if (portfolioSummary != null) {
            PortfolioSummaryCard(
                summary = portfolioSummary,
                isExpanded = isSummaryExpanded,
                onToggle = onToggleSummary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HoldingItem(
    holding: Holding, modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        // Symbol and LTP
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = holding.symbol,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.W500
            )
            HoldingTextBlock(
                title = "LTP:", value = holding.lastTradedPrice.toIndianCurrencyFormat()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quantity and P&L
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HoldingTextBlock(title = "NET QTY:", value = holding.quantity.toString())

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "P&L",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = holding.profitAndLoss.toIndianCurrencyFormat(),
                    fontWeight = FontWeight.W300,
                    fontSize = 16.sp,
                    color = if (holding.profitAndLoss >= 0) Color(0xFF4CAF50) else Color(
                        0xFFF44336
                    )
                )
            }
        }
    }
}

@Composable
fun HoldingTextBlock(modifier: Modifier = Modifier, title: String, value: String) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title, fontSize = 12.sp, fontWeight = FontWeight.Normal, color = Color.Gray
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value, fontWeight = FontWeight.W400, fontSize = 16.sp
        )
    }
}

@Composable
private fun PortfolioSummaryCard(
    summary: PortfolioSummary,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFFF5F5F5),
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))

    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Expandable content
            AnimatedVisibility(
                visible = isExpanded, enter = expandVertically(), exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    // Current Value
                    SummaryRow(
                        label = "Current Value*",
                        value = summary.currentValue.toIndianCurrencyFormat(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Total Investment
                    SummaryRow(
                        label = "Total Investment*",
                        value = summary.totalInvestment.toIndianCurrencyFormat(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Today's P&L
                    SummaryRow(
                        label = "Today's Profit & Loss*",
                        value = summary.todaysProfitAndLoss.formattedIndianRupee(),
                        color = if (summary.todaysProfitAndLoss >= 0) Color(0xFF4CAF50) else Color(
                            0xFFF44336
                        ),
                        isHighlight = false
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(
                            vertical = 12.dp, horizontal = 16.dp
                        )
                    )
                }
            }
            // Header with toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Profit & Loss*",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Normal
                    )
                    IconButton(onClick = onToggle) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                            contentDescription = if (isExpanded) "Collapse" else "Expand"
                        )
                    }
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = summary.totalProfitAndLoss.formattedIndianRupee(
                            includeSymbol = true, includePlusMinus = true
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (summary.totalProfitAndLoss >= 0) Color(0xFF4CAF50) else Color(
                            0xFFF44336
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(${
                            String.format(
                                "%.2f", summary.profitAndLossPercentage
                            )
                        }%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (summary.totalProfitAndLoss >= 0) Color(0xFF4CAF50) else Color(
                            0xFFF44336
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    color: Color,
    isHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            letterSpacing = TextUnit(value = 0.5f, type = TextUnitType.Sp),
            style = if (isHighlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHighlight) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(
            text = value,
            fontSize = 16.sp,
            letterSpacing = TextUnit(value = 0.5f, type = TextUnitType.Sp),
            style = if (isHighlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Normal,
            color = color
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun HoldingItemPreview() {
//    ShashankTaskTheme {
//        HoldingItem(
//            holding = Holding(
//                symbol = "MAHABANK",
//                quantity = 990,
//                lastTradedPrice = 38.05,
//                averagePrice = 35.0,
//                closePrice = 40.0
//            ), modifier = Modifier.padding(16.dp)
//        )
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//private fun PortfolioSummaryPreview() {
//    ShashankTaskTheme {
//        PortfolioSummaryCard(
//            summary = PortfolioSummary(
//                currentValue = 500000.0,
//                totalInvestment = 450000.0,
//                totalProfitAndLoss = 50000.0,
//                todaysProfitAndLoss = 5000.0
//            ), isExpanded = true, onToggle = {})
//    }
//}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ShashankTaskTheme {
        HomeScreen(
            state = HomeContract.State(
                holdings = listOf(
                    Holding("MAHABANK", 990, 38.05, 35.0, 40.0),
                    Holding("ICICI", 100, 118.25, 110.0, 105.0),
                    Holding("SBI", 150, 550.05, 501.0, 590.0)
                ), portfolioSummary = PortfolioSummary(
                    currentValue = 500000.0,
                    totalInvestment = 450000.0,
                    totalProfitAndLoss = 50000.0,
                    todaysProfitAndLoss = 5000.0
                ), isSummaryExpanded = true
            ), onAction = {})
    }
}