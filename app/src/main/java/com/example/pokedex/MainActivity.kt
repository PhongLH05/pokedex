package com.example.pokedex

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.SearchView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pokedex.api.PokeApiService
import com.example.pokedex.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var petadapter: Adapter
    private lateinit var sharedPreferences: SharedPreferences

    private var fullList: MutableList<data> = mutableListOf()
    private var currentOffset = 0
    private val pageSize = 20

    companion object {
        private const val PREFS_NAME = "PokeDexPrefs"
        private const val KEY_SORT_TYPE = "sort_type"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        loadSortType()
        initView()
        initButton()
    }

    fun initView(){
        petadapter = Adapter(this) { item ->
            val intent = Intent(this, DetailActivity::class.java)

            intent.putExtra("number", item.number)
            intent.putExtra("name", item.name)
            intent.putExtra("image", item.image)

            startActivity(intent)
        }

        val layoutManager = GridLayoutManager(this, 3)
        binding.rcvPets.apply {
            this.layoutManager = layoutManager
            adapter = petadapter
        }
        
        binding.rcvPets.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 6) {
                    loadPokemonData()
                }
            }
        })

        binding.search.setOnQueryTextListener(object : SearchView.OnQueryTextListener{
            override fun onQueryTextChange(newText: String?): Boolean {
                filter(newText)
                return true
            }

            override fun onQueryTextSubmit(query: String?): Boolean {
                filter(query)
                return true
            }
        })
        loadPokemonData()
    }
    
    private fun loadPokemonData() {
        lifecycleScope.launch {
            try {
                val response = PokeApiService.api.getPokemonList(limit = pageSize, offset = currentOffset)
                if (response.isSuccessful) {
                    val pokemonList = response.body()?.results ?: emptyList()
                    if (pokemonList.isEmpty()) {
                        return@launch
                    }
                    val newPokemonList = pokemonList.mapIndexed { index, pokemon ->
                        val pokemonId = currentOffset + index + 1
                        val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$pokemonId.png"
                        data(
                            number = pokemonId.toString().padStart(3, '0'),
                            image = imageUrl,
                            name = pokemon.name.replaceFirstChar { it.uppercaseChar() }
                        )
                    }
                    fullList.addAll(newPokemonList)
                    currentOffset += pageSize
                    petadapter.submitList(fullList.toList())
                } else {
                    Toast.makeText(this@MainActivity, "error", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun filter(query: String?) {
        if (query.isNullOrBlank()) {
            petadapter.submitList(fullList)
            return
        }
        val keyword = query.trim()
        val result = when (searchType) {
            SearchType.NUMBER -> {
                fullList.filter {
                    it.number.contains(keyword, ignoreCase = true)
                }
            }
            SearchType.NAME -> {
                fullList.filter {
                    it.name.contains(keyword, ignoreCase = true)
                }
            }
        }
        petadapter.submitList(result)
    }

    private fun loadSortType() {
        val savedType = sharedPreferences.getString(KEY_SORT_TYPE, SearchType.NUMBER.name)
        searchType = try {
            SearchType.valueOf(savedType ?: SearchType.NUMBER.name)
        } catch (e: Exception) {
            SearchType.NUMBER
        }
        updateSortButtonIcon()
    }
    
    private fun saveSortType(type: SearchType) {
        sharedPreferences.edit().putString(KEY_SORT_TYPE, type.name).apply()
    }

    private fun updateSortButtonIcon() {
        when (searchType) {
            SearchType.NUMBER -> {
                binding.btnSort.setImageResource(R.drawable.img_sort)
            }
            SearchType.NAME -> {
                binding.btnSort.setImageResource(R.drawable.ic_search_name)
            }
        }
    }

    fun initButton() {
        binding.btnSort.setOnClickListener {
            val view = layoutInflater.inflate(R.layout.popup, null)
            val rodNumber = view.findViewById<LinearLayout>(R.id.rodNumber)
            val rodName = view.findViewById<LinearLayout>(R.id.rodName)
            val imgNumber = view.findViewById<ImageView>(R.id.imgNumber)
            val imgName = view.findViewById<ImageView>(R.id.imgName)

            var selected = when (searchType) {
                SearchType.NUMBER -> 1
                SearchType.NAME -> 2
            }

            fun updateUI() {
                when (selected) {
                    1 -> {
                        imgNumber.setImageResource(R.drawable.dot_choose)
                        imgName.setImageResource(R.drawable.dot_unchoose)
                        binding.btnSort.setImageResource(R.drawable.img_sort)
                    }
                    2 -> {
                        imgName.setImageResource(R.drawable.dot_choose)
                        imgNumber.setImageResource(R.drawable.dot_unchoose)
                        binding.btnSort.setImageResource(R.drawable.ic_search_name)
                    }
                }
            }
            updateUI()

            rodNumber.setOnClickListener {
                searchType = SearchType.NUMBER
                selected = 1
                saveSortType(SearchType.NUMBER)
                updateUI()
            }

            rodName.setOnClickListener {
                searchType = SearchType.NAME
                selected = 2
                saveSortType(SearchType.NAME)
                updateUI()
            }

            val popupWindow = PopupWindow(view, 600, ViewGroup.LayoutParams.WRAP_CONTENT, true)
            popupWindow.elevation = 20f
            popupWindow.isOutsideTouchable = true
            popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            popupWindow.isClippingEnabled = false
            popupWindow.overlapAnchor = true
            popupWindow.showAsDropDown(binding.btnSort, 12, 18)
        }
    }

}
