package com.example.pokedex

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.pokedex.api.PokeApiService
import com.example.pokedex.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private var pokemonId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pokemonId = intent.getStringExtra("number")?.toIntOrNull() ?: 0
        if (pokemonId == 0) {
            Toast.makeText(this, "Invalid Pokemon ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.linearLayout.setOnClickListener {
            finish()
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnNext.setOnClickListener {
            if (pokemonId < 151) {
                pokemonId++
                loadPokemonDetail()
            }
        }

        binding.btnBackward.setOnClickListener {
            if (pokemonId > 1) {
                pokemonId--
                loadPokemonDetail()
            }
        }

        loadPokemonDetail()
    }

    private fun loadPokemonDetail() {
        lifecycleScope.launch {
            try {
                val detailResponse = PokeApiService.api.getPokemonDetail(pokemonId)
                val speciesResponse = PokeApiService.api.getPokemonSpecies(pokemonId)

                if (detailResponse.isSuccessful && speciesResponse.isSuccessful) {
                    val pokemon = detailResponse.body()!!
                    val species = speciesResponse.body()!!

                    displayPokemonData(pokemon, species)
                } else {
                    Toast.makeText(this@DetailActivity, "Error", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    private fun displayPokemonData(
        pokemon: com.example.pokedex.api.PokemonDetailResponse,
        species: com.example.pokedex.api.PokemonSpeciesResponse
    ) {
        binding.tvPokemonName.text = pokemon.name.replaceFirstChar { it.uppercaseChar() }
        binding.tvPokemonNumber.text = "#${pokemon.id.toString().padStart(3, '0')}"

        val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon.id}.png"
        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.img_card)
            .error(R.drawable.img_card)
            .into(binding.ivPokemonImage)

        val primaryType = pokemon.types.firstOrNull()?.type?.name ?: "normal"
        updateColorsByType(primaryType)
        
        updateNavigationButtons()
        
        displayTypes(pokemon.types)
        displayWeightHeight(pokemon.weight, pokemon.height)
        displayAbilities(pokemon.abilities)
        displayDescription(species.flavorTextEntries)
        displayStats(pokemon.stats)
    }
    
    private fun updateNavigationButtons() {
        if (pokemonId == 1) {
            binding.btnBackward.visibility = View.GONE
        } else {
            binding.btnBackward.visibility = View.VISIBLE
        }
    }
    
    private fun updateColorsByType(typeName: String) {
        val typeColor = getTypeColor(typeName)
        binding.main.setBackgroundColor(typeColor)
        binding.tvAbout.setTextColor(typeColor)
        binding.tvBaseStats.setTextColor(typeColor)
        binding.tvLabelHP.setTextColor(typeColor)
        binding.tvLabelATK.setTextColor(typeColor)
        binding.tvLabelDEF.setTextColor(typeColor)
        binding.tvLabelSATK.setTextColor(typeColor)
        binding.tvLabelSDEF.setTextColor(typeColor)
        binding.tvLabelSPD.setTextColor(typeColor)
    }
    
    private fun getTypeColor(typeName: String): Int {
        return when (typeName.lowercase()) {
            "grass" -> Color.parseColor("#74CB48")
            "poison" -> Color.parseColor("#A43E9E")
            "fire" -> Color.parseColor("#F57D31")
            "water" -> Color.parseColor("#6493EB")
            "electric" -> Color.parseColor("#F9CF30")
            "normal" -> Color.parseColor("#AAA67F")
            "fighting" -> Color.parseColor("#C12239")
            "flying" -> Color.parseColor("#A891EC")
            "ground" -> Color.parseColor("#DEC16B")
            "rock" -> Color.parseColor("#B69E31")
            "bug" -> Color.parseColor("#A7B723")
            "ghost" -> Color.parseColor("#70559B")
            "psychic" -> Color.parseColor("#FB5584")
            "ice" -> Color.parseColor("#9AD6DF")
            "dragon" -> Color.parseColor("#7037FF")
            "dark" -> Color.parseColor("#75574C")
            "steel" -> Color.parseColor("#B7B9D0")
            "fairy" -> Color.parseColor("#E69EAC")
            else -> Color.parseColor("#74CB48")
        }
    }

    private fun displayTypes(types: List<com.example.pokedex.api.TypeSlot>) {
        if (types.isNotEmpty()) {
            val type1 = getTypeDrawable(types[0].type.name)
            if (type1 != null) {
                binding.ivType1.setImageResource(type1)
                binding.ivType1.visibility = View.VISIBLE
            } else {
                binding.ivType1.visibility = View.GONE
            }
        } else {
            binding.ivType1.visibility = View.GONE
        }

        if (types.size > 1) {
            val type2 = getTypeDrawable(types[1].type.name)
            if (type2 != null) {
                binding.ivType2.setImageResource(type2)
                binding.ivType2.visibility = View.VISIBLE
            } else {
                binding.ivType2.visibility = View.GONE
            }
        } else {
            binding.ivType2.visibility = View.GONE
        }
    }

    private fun getTypeDrawable(typeName: String): Int? {
        return when (typeName.lowercase()) {
            "grass" -> R.drawable.grass_type
            "poison" -> R.drawable.poison_type
            "fire" -> R.drawable.fire_type
            "water" -> R.drawable.water_type
            "electric" -> R.drawable.electric_type
            "normal" -> R.drawable.normal_type
            "fighting" -> R.drawable.flying_type
            "flying" -> R.drawable.flying_type
            "ground" -> R.drawable.ghost_type
            "rock" -> R.drawable.rock_type
            "bug" -> R.drawable.bug_type
            "ghost" -> R.drawable.ghost_type
            "psychic" -> R.drawable.psychic_type
            "ice" -> R.drawable.water_type
            "dragon" -> R.drawable.fire_type
            "dark" -> R.drawable.grass_type
            "steel" -> R.drawable.steel_type
            "fairy" -> R.drawable.grass_type
            else -> null
        }
    }

    private fun displayWeightHeight(weight: Int, height: Int) {
        val weightKg = weight / 10.0
        binding.tvWeight.text = "${weightKg} kg"
        val heightM = height / 10.0
        binding.tvHeight.text = "${heightM} m"
    }

    private fun displayAbilities(abilities: List<com.example.pokedex.api.AbilitySlot>) {
        val nonHiddenAbilities = abilities.filter { !it.isHidden }.take(2)
        if (nonHiddenAbilities.isNotEmpty()) {
            binding.tvAbility1.text = nonHiddenAbilities[0].ability.name.replaceFirstChar { it.uppercaseChar() }
            binding.tvAbility1.visibility = View.VISIBLE
        } else {
            binding.tvAbility1.visibility = View.GONE
        }
        if (nonHiddenAbilities.size > 1) {
            binding.tvAbility2.text = nonHiddenAbilities[1].ability.name.replaceFirstChar { it.uppercaseChar() }
            binding.tvAbility2.visibility = View.VISIBLE
        } else {
            binding.tvAbility2.visibility = View.GONE
        }
    }

    private fun displayDescription(flavorTextEntries: List<com.example.pokedex.api.FlavorTextEntry>) {
        binding.tvDescription.text = flavorTextEntries.firstOrNull()?.flavorText?.replace("\n", " ")?.replace("\u000c", " ") ?: ""
    }

    private fun displayStats(stats: List<com.example.pokedex.api.StatSlot>) {
        stats.forEach { statSlot ->
            val statName = statSlot.stat.name.lowercase()
            val statValue = statSlot.baseStat
            when (statName) {
                "hp" -> {
                    binding.tvStatHP.text = statValue.toString().padStart(3, '0')
                }
                "attack" -> {
                    binding.tvStatATK.text = statValue.toString().padStart(3, '0')
                }
                "defense" -> {
                    binding.tvStatDEF.text = statValue.toString().padStart(3, '0')
                }
                "special-attack" -> {
                    binding.tvStatSATK.text = statValue.toString().padStart(3, '0')
                }
                "special-defense" -> {
                    binding.tvStatSDEF.text = statValue.toString().padStart(3, '0')
                }
                "speed" -> {
                    binding.tvStatSPD.text = statValue.toString().padStart(3, '0')
                }
            }
        }
    }
}
