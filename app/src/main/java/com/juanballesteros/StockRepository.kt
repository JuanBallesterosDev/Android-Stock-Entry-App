package com.juanballesteros

import kotlinx.coroutines.flow.Flow

class StockRepository(private val stockDao: StockDao) {
    val allStocks: Flow<List<StockInfo>> = stockDao.getAllStocks()

    suspend fun insert(stock: StockInfo){
        stockDao.insertStock(stock)
    }

    suspend fun getStockBySymbol(symbol: String): StockInfo?{
        return stockDao.getStockBySymbol(symbol)
    }
}