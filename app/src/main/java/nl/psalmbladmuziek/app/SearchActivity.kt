package nl.psalmbladmuziek.app

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.concurrent.CancellationException
import java.util.concurrent.Executors
import java.util.concurrent.Future

class SearchActivity : AppCompatActivity() {

    private val results = ArrayList<SearchResult>()
    private var currentQuery: String = ""
    private val searchExecutor = Executors.newSingleThreadExecutor()
    private var searchTask: Future<*>? = null
    private var searchGeneration = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureReadableSystemBars()
        setContentView(R.layout.activity_search)

        bindStatusBarBackground(findViewById(R.id.searchRoot), findViewById(R.id.statusBarBackground))

        findViewById<View>(R.id.backButton).setOnClickListener { finish() }

        val adapter = object : ArrayAdapter<SearchResult>(this, R.layout.item_search_result, results) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val itemView = convertView ?: layoutInflater.inflate(R.layout.item_search_result, parent, false)
                val result = getItem(position) ?: return itemView
                itemView.findViewById<TextView>(R.id.resultFirstLineTextView).text =
                    highlight(result.displayLine, currentQuery)
                itemView.findViewById<TextView>(R.id.resultLabelTextView).text =
                    getString(R.string.search_result_label, result.verse.type, result.verse.number, result.verse.verse)
                return itemView
            }
        }

        val listView = findViewById<ListView>(R.id.searchListView)
        listView.adapter = adapter
        listView.setOnItemClickListener { _, _, position, _ ->
            val verse = results[position].verse
            startActivity(
                Intent(this, SheetMusicActivity::class.java)
                    .putExtra(SheetMusicActivity.EXTRA_FILE_NAME, verse.fileName)
            )
        }

        fun search(query: String) {
            val generation = ++searchGeneration
            searchTask?.cancel(true)
            searchTask = searchExecutor.submit {
                val found = try {
                    VerseSearchIndex.search(applicationContext, query)
                } catch (_: CancellationException) {
                    return@submit
                } catch (e: RuntimeException) {
                    Log.e("SearchActivity", "Zoeken is mislukt", e)
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed && generation == searchGeneration) {
                            Toast.makeText(this, "Zoeken is mislukt.", Toast.LENGTH_LONG).show()
                        }
                    }
                    return@submit
                }
                if (!Thread.currentThread().isInterrupted) {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed && generation == searchGeneration) {
                            results.clear()
                            results.addAll(found)
                            adapter.notifyDataSetChanged()
                        }
                    }
                }
            }
        }
        search(currentQuery)

        findViewById<EditText>(R.id.searchEditText).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString().orEmpty()
                search(currentQuery)
            }
        })
    }

    override fun onDestroy() {
        searchGeneration++
        searchTask?.cancel(true)
        searchExecutor.shutdownNow()
        super.onDestroy()
    }

    /** Markeert het gezochte woord in de regel (vetgedrukt + accentkleur). */
    private fun highlight(line: String, query: String): CharSequence {
        val q = query.trim()
        if (q.isEmpty()) return line
        val index = line.lowercase().indexOf(q.lowercase())
        if (index < 0) return line
        val spannable = SpannableString(line)
        spannable.setSpan(StyleSpan(Typeface.BOLD), index, index + q.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannable.setSpan(ForegroundColorSpan(ContextCompat.getColor(this, R.color.tab_selected)), index, index + q.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        return spannable
    }
}

