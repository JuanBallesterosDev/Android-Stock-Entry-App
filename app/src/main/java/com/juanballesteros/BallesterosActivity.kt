package com.juanballesteros

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class BallesterosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val symbol = intent.getStringExtra("SYMBOL") ?: ""
        val company = intent.getStringExtra("COMPANY") ?: ""
        val quote = intent.getDoubleExtra("QUOTE", 0.0)
        val shares = intent.getIntExtra("SHARES", 0)

        setContent {
            StockDetailsScreen(
                symbol = symbol,
                company = company,
                quote = quote,
                shares = shares,
                onBack = { finish() }
            )
        }
    }
}

@Composable
fun StockDetailsScreen(symbol: String, company: String, quote: Double, shares: Int, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Stock Details", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Symbol: $symbol")
        Text("Company: $company")
        Text("Stock Quote: $quote")
        Text("Shares Sold: $shares")

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onBack) {
            Text("Back")
        }
    }
}
