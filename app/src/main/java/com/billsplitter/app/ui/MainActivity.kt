package com.billsplitter.app.ui

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.billsplitter.app.R
import com.billsplitter.app.data.local.AppDatabase
import com.billsplitter.app.data.model.BilledItem
import com.billsplitter.app.data.model.Person
import com.billsplitter.app.data.model.SplitHistory
import com.billsplitter.app.util.BillCalculator
import com.billsplitter.app.util.CurrencyUtils
import com.billsplitter.app.util.QRCodeGenerator
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var etBillAmount: TextInputEditText
    private lateinit var etNumberOfPeople: TextInputEditText
    private lateinit var etTaxRate: TextInputEditText
    private lateinit var etTipPercentage: TextInputEditText
    private lateinit var actvCurrency: AutoCompleteTextView
    private lateinit var tabLayout: com.google.android.material.tabs.TabLayout
    private lateinit var contentContainer: FrameLayout
    private lateinit var btnCalculate: MaterialButton
    private lateinit var cardResult: MaterialCardView
    private lateinit var tvResult: TextView
    private lateinit var ivQRCode: ImageView
    private lateinit var btnShare: MaterialButton
    private lateinit var btnSave: MaterialButton
    private lateinit var btnHistory: MaterialButton

    private var currentCurrency = "USD"
    private var isSimpleMode = true
    private var people = mutableListOf<Person>()
    private var items = mutableListOf<BilledItem>()
    private var calculatedResults: List<Person>? = null

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val historyDao by lazy { database.splitHistoryDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initViews()
        setupCurrencyDropdown()
        setupListeners()
    }

    private fun initViews() {
        etBillAmount = findViewById(R.id.etBillAmount)
        etNumberOfPeople = findViewById(R.id.etNumberOfPeople)
        etTaxRate = findViewById(R.id.etTaxRate)
        etTipPercentage = findViewById(R.id.etTipPercentage)
        actvCurrency = findViewById(R.id.actvCurrency)
        tabLayout = findViewById(R.id.tabLayout)
        contentContainer = findViewById(R.id.contentContainer)
        btnCalculate = findViewById(R.id.btnCalculate)
        cardResult = findViewById(R.id.cardResult)
        tvResult = findViewById(R.id.tvResult)
        ivQRCode = findViewById(R.id.ivQRCode)
        btnShare = findViewById(R.id.btnShare)
        btnSave = findViewById(R.id.btnSave)
        btnHistory = findViewById(R.id.btnHistory)

        etTaxRate.setText("8.0")
        etTipPercentage.setText("15.0")
    }

    private fun setupCurrencyDropdown() {
        val currencyNames = CurrencyUtils.currencies.map { "${it.code} - ${it.name}" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, currencyNames)
        actvCurrency.setAdapter(adapter)
        actvCurrency.setText("USD - US Dollar", false)
        actvCurrency.setOnItemClickListener { _, _, position, _ ->
            currentCurrency = CurrencyUtils.currencies[position].code
        }
    }

    private fun setupListeners() {
        tabLayout.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                isSimpleMode = tab?.position == 0
                updateContentView()
            }
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        btnCalculate.setOnClickListener { calculate() }
        btnShare.setOnClickListener { shareResult() }
        btnSave.setOnClickListener { saveToHistory() }
        btnHistory.setOnClickListener { showHistory() }

        updateContentView()
    }

    private fun updateContentView() {
        contentContainer.removeAllViews()
        if (isSimpleMode) {
            people.clear()
            items.clear()
        } else {
            showItemizedInput()
        }
    }

    private fun showItemizedInput() {
        val view = layoutInflater.inflate(R.layout.layout_itemized, contentContainer, false)
        contentContainer.addView(view)

        val rvPeople = view.findViewById<RecyclerView>(R.id.rvPeople)
        val rvItems = view.findViewById<RecyclerView>(R.id.rvItems)
        val btnAddPerson = view.findViewById<MaterialButton>(R.id.btnAddPerson)
        val btnAddItem = view.findViewById<MaterialButton>(R.id.btnAddItem)

        rvPeople.layoutManager = LinearLayoutManager(this)
        rvItems.layoutManager = LinearLayoutManager(this)

        btnAddPerson.setOnClickListener { showAddPersonDialog() }
        btnAddItem.setOnClickListener { showAddItemDialog() }
    }

    private fun showAddPersonDialog() {
        val inputLayout = TextInputLayout(this)
        inputLayout.hint = getString(R.string.person_name)
        val editText = TextInputEditText(this)
        inputLayout.addView(editText)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
            addView(inputLayout)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Add Person")
            .setView(container)
            .setPositiveButton("Add") { _, _ ->
                val name = editText.text.toString().ifEmpty { "Person ${people.size + 1}" }
                people.add(Person(people.size + 1, name))
                refreshPeopleList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddItemDialog() {
        if (people.isEmpty()) {
            Toast.makeText(this, "Add people first", Toast.LENGTH_SHORT).show()
            return
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
        }

        val nameInput = TextInputLayout(this).apply { hint = getString(R.string.item_name) }
        val nameEdit = TextInputEditText(this)
        nameInput.addView(nameEdit)
        container.addView(nameInput)

        val priceInput = TextInputLayout(this).apply { hint = getString(R.string.item_price) }
        val priceEdit = TextInputEditText(this)
        priceInput.addView(priceEdit)
        container.addView(priceInput)

        val personInput = TextInputLayout(this).apply {
            hint = getString(R.string.assigned_to)
            setPadding(0, 16, 0, 0)
        }
        val personEdit = AutoCompleteTextView(this)
        val personNames = people.map { it.name }
        personEdit.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, personNames))
        personInput.addView(personEdit)
        container.addView(personInput)

        MaterialAlertDialogBuilder(this)
            .setTitle("Add Item")
            .setView(container)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEdit.text.toString()
                val price = priceEdit.text.toString().toDoubleOrNull() ?: 0.0
                val personName = personEdit.text.toString()
                val person = people.find { it.name == personName }
                if (name.isNotEmpty() && price > 0 && person != null) {
                    items.add(BilledItem(items.size + 1, name, price, person.id))
                    refreshItemsList()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun refreshPeopleList() {
        contentContainer.findViewById<RecyclerView>(R.id.rvPeople)?.adapter = SimpleAdapter(people.map { it.name }, layoutInflater)
    }

    private fun refreshItemsList() {
        val displayItems = items.map { "${it.name} (${CurrencyUtils.getSymbol(currentCurrency)}${String.format("%.2f", it.price)}) - ${people.find { p -> p.id == it.assignedPersonId }?.name}" }
        contentContainer.findViewById<RecyclerView>(R.id.rvItems)?.adapter = SimpleAdapter(displayItems, layoutInflater)
    }

    private fun calculate() {
        val totalAmount = etBillAmount.text.toString().toDoubleOrNull()
        val numberOfPeople = etNumberOfPeople.text.toString().toIntOrNull()
        val taxRate = etTaxRate.text.toString().toDoubleOrNull() ?: 0.0
        val tipPercentage = etTipPercentage.text.toString().toDoubleOrNull() ?: 0.0

        if (totalAmount == null || totalAmount <= 0) {
            Toast.makeText(this, "Please enter a valid bill amount", Toast.LENGTH_SHORT).show()
            return
        }

        if (isSimpleMode) {
            if (numberOfPeople == null || numberOfPeople <= 0) {
                Toast.makeText(this, "Please enter a valid number of people", Toast.LENGTH_SHORT).show()
                return
            }
            calculatedResults = BillCalculator.calculateSimpleSplit(
                totalAmount,
                numberOfPeople,
                taxRate,
                tipPercentage
            )
        } else {
            if (people.isEmpty() || items.isEmpty()) {
                Toast.makeText(this, "Add people and items first", Toast.LENGTH_SHORT).show()
                return
            }
            calculatedResults = BillCalculator.calculateItemizedSplit(
                items,
                people,
                taxRate,
                tipPercentage
            )
        }

        showResults()
    }

    private fun showResults() {
        val results = calculatedResults ?: return
        val summary = BillCalculator.formatSplitSummary(results, currentCurrency)
        tvResult.text = summary
        cardResult.visibility = View.VISIBLE

        val splitsArray = StringBuilder().apply {
            results.forEachIndexed { index, person ->
                append("{")
                append("\"name\":\"${person.name}\",")
                append("\"total\":${person.total}")
                append("}")
                if (index < results.size - 1) append(",")
            }
        }.toString()

        val json = "{\"total\":\"${etBillAmount.text}\",\"currency\":\"$currentCurrency\",\"splits\":[$splitsArray]}"

        QRCodeGenerator.generateQRCode(json)?.let { bitmap ->
            ivQRCode.setImageBitmap(bitmap)
        }
    }

    private fun shareResult() {
        val results = calculatedResults ?: return
        val summary = BillCalculator.formatSplitSummary(results, currentCurrency)
        val oweSummary = BillCalculator.getOweSummary(results, currentCurrency)

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "$summary\n\n$oweSummary")
            type = "text/plain"
        }
        startActivity(Intent.createChooser(shareIntent, "Share Split"))
    }

    private fun saveToHistory() {
        val totalAmount = etBillAmount.text.toString().toDoubleOrNull() ?: return
        val taxRate = etTaxRate.text.toString().toDoubleOrNull() ?: 0.0
        val tipPercentage = etTipPercentage.text.toString().toDoubleOrNull() ?: 0.0

        val splitsJson = StringBuilder().apply {
            calculatedResults?.forEach { person ->
                append("{")
                append("\"name\":\"${person.name}\",")
                append("\"total\":${person.total}")
                append("}")
            }
        }.toString()

        val history = SplitHistory(
            totalAmount = totalAmount,
            taxRate = taxRate,
            tipPercentage = tipPercentage,
            numberOfPeople = calculatedResults?.size ?: 0,
            splitsJson = splitsJson,
            currency = currentCurrency
        )

        CoroutineScope(Dispatchers.IO).launch {
            historyDao.insert(history)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, "Saved to history", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showHistory() {
        val intent = Intent(this, HistoryActivity::class.java)
        startActivity(intent)
    }
}

class SimpleAdapter(private val items: List<String>, private val inflater: LayoutInflater) : RecyclerView.Adapter<SimpleAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int) = ViewHolder(
        inflater.inflate(android.R.layout.simple_list_item_1, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.textView.text = items[position]
    }

    override fun getItemCount() = items.size
}