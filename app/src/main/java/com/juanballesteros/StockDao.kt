package com.juanballesteros

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao{
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStock(stock: StockInfo)

    @Query("SELECT * FROM stock_info")
    fun getAllStocks(): Flow<List<StockInfo>>

    @Query("SELECT * FROM stock_info WHERE stockSymbol = :symbol LIMIT 1")
    suspend fun  getStockBySymbol(symbol: String): StockInfo?
}