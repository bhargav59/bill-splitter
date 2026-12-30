package com.billsplitter.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.billsplitter.app.R
import com.billsplitter.app.data.local.AppDatabase
import com.billsplitter.app.data.model.SplitHistory
import com.billsplitter.app.util.CurrencyUtils
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.json.JSONArray

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvHistory: RecyclerView
    private val historyList = mutableListOf<SplitHistory>()

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val historyDao by lazy { database.splitHistoryDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        rvHistory = findViewById(R.id.rvHistory)
        rvHistory.layoutManager = LinearLayoutManager(this)

        loadHistory()
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            historyDao.getRecentHistory().collectLatest { histories ->
                historyList.clear()
                historyList.addAll(histories)
                updateAdapter()
            }
        }
    }

    private fun updateAdapter() {
        rvHistory.adapter = HistoryAdapter(historyList, layoutInflater)
    }
}

class HistoryAdapter(private val items: List<SplitHistory>, private val inflater: LayoutInflater) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTotal: TextView = view.findViewById(R.id.tvTotal)
        val tvDetails: TextView = view.findViewById(R.id.tvDetails)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = inflater.inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val symbol = CurrencyUtils.getSymbol(item.currency)
        holder.tvTotal.text = "$symbol${String.format("%.2f", item.totalAmount)}"

        try {
            val splits = JSONArray(item.splitsJson)
            val details = StringBuilder()
            for (i in 0 until splits.length()) {
                val split = splits.getJSONObject(i)
                details.append("${split.getString("name")}: $symbol${String.format("%.2f", split.getDouble("total"))}\n")
            }
            holder.tvDetails.text = details.toString()
        } catch (e: Exception) {
            holder.tvDetails.text = ""
        }
    }

    override fun getItemCount() = items.size
}