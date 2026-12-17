package com.akxop.games

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.akxop.games.data.ScoreStore
import com.akxop.games.engine.SoundSynth
import com.akxop.games.games.GameMeta
import com.akxop.games.games.GameRegistry

class MainActivity : AppCompatActivity() {

    private lateinit var store: ScoreStore
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GameCardAdapter
    private lateinit var searchInput: EditText

    private var selectedCategory = "All"
    private var searchQuery = ""
    private val categoryButtons = mutableMapOf<String, TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = ScoreStore(this)
        SoundSynth.enabled = store.soundEnabled

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0D17"))
            setPadding(32, 48, 32, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Top Header Row
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val appTitle = TextView(this).apply {
            text = "AKxOP GAMES"
            setTextColor(Color.parseColor("#00F0FF"))
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "Offline Neon Arcade • 70/30 Gamepad"
            setTextColor(Color.parseColor("#8B95B8"))
            textSize = 12f
        }

        titleCol.addView(appTitle)
        titleCol.addView(subtitle)

        val settingsBtn = TextView(this).apply {
            text = "⚙"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(24, 12, 24, 12)
            background = makeRoundedBg("#191D32", "#353C63", 24f)
            setOnClickListener { showSettingsDialog() }
        }

        header.addView(titleCol)
        header.addView(settingsBtn)
        root.addView(header)

        // Search Bar
        searchInput = EditText(this).apply {
            hint = "Search games..."
            setHintTextColor(Color.parseColor("#6B7496"))
            setTextColor(Color.WHITE)
            textSize = 14f
            isSingleLine = true
            setPadding(36, 24, 36, 24)
            background = makeRoundedBg("#15192B", "#2A3152", 32f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    searchQuery = s?.toString()?.trim()?.lowercase() ?: ""
                    refreshList()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        root.addView(searchInput)

        // Category Filter Pills
        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        val pillRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val categories = listOf("All", "Favs", "Arcade", "Action", "Classic")
        for (cat in categories) {
            val pill = TextView(this).apply {
                text = cat
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(34, 16, 34, 16)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 16 }
                setOnClickListener {
                    selectedCategory = cat
                    updatePillStyles()
                    refreshList()
                }
            }
            categoryButtons[cat] = pill
            pillRow.addView(pill)
        }
        scroll.addView(pillRow)
        root.addView(scroll)
        updatePillStyles()

        // Games Grid
        adapter = GameCardAdapter(
            onPlay = { meta ->
                val intent = Intent(this, GameActivity::class.java)
                intent.putExtra("GAME_ID", meta.id)
                startActivity(intent)
            },
            onToggleFav = { meta ->
                store.toggleFavourite(meta.id)
                refreshList()
            }
        )

        recyclerView = RecyclerView(this).apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            this.adapter = this@MainActivity.adapter
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        root.addView(recyclerView)

        setContentView(root)
        refreshList()
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun updatePillStyles() {
        for ((cat, tv) in categoryButtons) {
            val active = cat == selectedCategory
            tv.background = makeRoundedBg(
                if (active) "#00F0FF" else "#161A2E",
                if (active) "#00F0FF" else "#2A3152",
                40f
            )
            tv.setTextColor(if (active) Color.parseColor("#0B0D17") else Color.parseColor("#C7D2FE"))
        }
    }

    private fun refreshList() {
        val filtered = GameRegistry.allGames.filter { meta ->
            val matchesCat = when (selectedCategory) {
                "All" -> true
                "Favs" -> store.isFavourite(meta.id)
                else -> meta.category.equals(selectedCategory, ignoreCase = true)
            }
            val matchesQuery = searchQuery.isEmpty() ||
                meta.title.lowercase().contains(searchQuery) ||
                meta.category.lowercase().contains(searchQuery)
            matchesCat && matchesQuery
        }
        adapter.submitList(filtered)
    }

    private fun showSettingsDialog() {
        val items = arrayOf(
            "Sound: ${if (store.soundEnabled) "ON" else "OFF"}",
            "Vibration: ${if (store.vibrationEnabled) "ON" else "OFF"}",
            "Controls: ${if (store.leftHanded) "Left-Handed" else "Right-Handed"}"
        )
        AlertDialog.Builder(this)
            .setTitle("⚙ Settings")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
                        store.soundEnabled = !store.soundEnabled
                        SoundSynth.enabled = store.soundEnabled
                    }
                    1 -> store.vibrationEnabled = !store.vibrationEnabled
                    2 -> store.leftHanded = !store.leftHanded
                }
                showSettingsDialog()
            }
            .setPositiveButton("Close", null)
            .show()
    }

    private fun makeRoundedBg(fillHex: String, strokeHex: String, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            setStroke(3, Color.parseColor(strokeHex))
            cornerRadius = radius
        }
    }

    private inner class GameCardAdapter(
        private val onPlay: (GameMeta) -> Unit,
        private val onToggleFav: (GameMeta) -> Unit
    ) : RecyclerView.Adapter<GameCardAdapter.CardVH>() {

        private var items: List<GameMeta> = emptyList()

        fun submitList(newItems: List<GameMeta>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardVH {
            val card = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(28, 28, 28, 28)
                layoutParams = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(12, 12, 12, 12)
                }
            }

            val topRow = LinearLayout(parent.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val emojiView = TextView(parent.context).apply {
                textSize = 30f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val favBtn = TextView(parent.context).apply {
                textSize = 20f
                setPadding(12, 4, 4, 4)
            }

            topRow.addView(emojiView)
            topRow.addView(favBtn)

            val titleView = TextView(parent.context).apply {
                setTextColor(Color.WHITE)
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, 18, 0, 4)
            }

            val catView = TextView(parent.context).apply {
                setTextColor(Color.parseColor("#8B95B8"))
                textSize = 12f
            }

            val scoreView = TextView(parent.context).apply {
                setTextColor(Color.parseColor("#00F0FF"))
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, 14, 0, 0)
            }

            card.addView(topRow)
            card.addView(titleView)
            card.addView(catView)
            card.addView(scoreView)

            return CardVH(card, emojiView, favBtn, titleView, catView, scoreView)
        }

        override fun onBindViewHolder(holder: CardVH, position: Int) {
            val meta = items[position]
            val fav = store.isFavourite(meta.id)
            val best = store.getHighScore(meta.id)

            holder.card.background = makeRoundedBg("#161A2E", meta.accentColor, 28f)
            holder.emojiView.text = meta.emoji
            holder.favBtn.text = if (fav) "❤️" else "🤍"
            holder.titleView.text = meta.title
            holder.catView.text = meta.category
            holder.scoreView.text = "BEST: $best"

            holder.card.setOnClickListener { onPlay(meta) }
            holder.favBtn.setOnClickListener { onToggleFav(meta) }
        }

        override fun getItemCount(): Int = items.size

        inner class CardVH(
            val card: LinearLayout,
            val emojiView: TextView,
            val favBtn: TextView,
            val titleView: TextView,
            val catView: TextView,
            val scoreView: TextView
        ) : RecyclerView.ViewHolder(card)
    }
}
