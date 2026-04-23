//Juan Ballesteros - 301483145
package com.juanballesteros

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.juanballesteros.ui.theme.JuanBallesteros_COMP304002_Test2Theme

class JuanActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val repository = StockRepository(database.stockDao())
        val factory = StockViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[StockViewModel::class.java]

        setContent {
            StockEntryScreen(viewModel){ stock ->
                val intent = Intent(this, BallesterosActivity::class.java).apply {
                    putExtra("SYMBOL", stock.stockSymbol)
                    putExtra("COMPANY", stock.companyName)
                    putExtra("QUOTE", stock.stockQuote)
                    putExtra("SHARES", stock.sharesSold)
                }
                startActivity(intent)

            }
        }
    }
}

@Composable
fun StockEntryScreen(viewModel: StockViewModel, onDisplayDetails: (StockInfo) -> Unit){

    var symbol by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var quote by remember { mutableStateOf("") }
    var shares by remember { mutableStateOf("") }
    var searchSymbol by remember { mutableStateOf("") }
    var selectedStock by remember { mutableStateOf<StockInfo?>(null) }
    var submitted by remember { mutableStateOf(false) }

    val stockList by viewModel.allStocks.collectAsState()

    val searchResult by viewModel.searchResults.collectAsState()

    LaunchedEffect(searchResult) {
        if(searchResult != null){
            selectedStock = searchResult
        }
    }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("Stock Entry - JuanActivity", style =  MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = symbol,
            onValueChange = { symbol = it },
            label = { Text("Stock Symbol") },
            modifier = Modifier.fillMaxWidth(),
            isError = submitted && symbol.isEmpty(),
            supportingText = { if (submitted && symbol.isEmpty()) Text("Symbol is required") }
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Company Name") },
            modifier = Modifier.fillMaxWidth(),
            isError = submitted && name.isEmpty(),
            supportingText = { if (submitted && name.isEmpty()) Text("Company name is required") }
        )

        OutlinedTextField(
            value = quote,
            onValueChange = { quote = it },
            label = { Text("Stock Quote") },
            modifier = Modifier.fillMaxWidth(),
            isError = submitted && (quote.toDoubleOrNull() == null || quote.toDouble() <= 0),
            supportingText = { if (submitted && quote.isEmpty()) Text("Insert positive values") }
        )

        OutlinedTextField(
            value = shares,
            onValueChange = { shares = it },
            label = { Text("Shares Sold") },
            modifier = Modifier.fillMaxWidth(),
            isError = submitted && shares.isEmpty(),
            supportingText = { if (submitted && shares.isEmpty()) Text("This box is required") }
        )

        Button(
            onClick = {
                submitted = true
                val quoteVal = quote.toDoubleOrNull() ?: 0.0
                if (symbol.isNotEmpty() && name.isNotEmpty() && quoteVal > 0) {
                    viewModel.insertStock(StockInfo(symbol, name, quoteVal, shares.toIntOrNull() ?: 0))
                    submitted = false
                }
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text("Insert Stock")
        }

        Text("Stocks in Database:", modifier = Modifier.padding(top = 8.dp))

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(stockList) { stock ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { selectedStock = stock }
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(stock.stockSymbol, style = MaterialTheme.typography.titleMedium)
                        Text(stock.companyName, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }


        if (selectedStock != null) {
            Text("Selected: ${selectedStock?.stockSymbol} - ${selectedStock?.companyName}")
        }

        OutlinedTextField(
            value = searchSymbol,
            onValueChange = { searchSymbol = it },
            label = { Text("Search Stock Symbol") },
            modifier = Modifier.fillMaxWidth(),
            isError = searchSymbol.isEmpty() && submitted,
            supportingText = { if (searchSymbol.isEmpty() && submitted) Text("Cannot be empty") }
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (searchSymbol.isNotEmpty()) {
                        viewModel.searchStock(searchSymbol)
                    } else {
                        submitted = true
                    }
                },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Search")
            }

            // AHORA ESTE BOTÓN ESTÁ DENTRO DE LA ROW
            Button(
                onClick = { selectedStock?.let { onDisplayDetails(it) } },
                modifier = Modifier.weight(1f),
                enabled = selectedStock != null,
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Display Stock Info")
            }
        }
    }
}
