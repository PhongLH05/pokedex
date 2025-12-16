package com.example.pokedex

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.pokedex.databinding.ItemCardBinding

class Adapter(
    private val context: Context,
    private val onItemClick: (data) -> Unit
) : RecyclerView.Adapter<Adapter.ViewHolder>() {

    private val items = mutableListOf<data>()

    fun submitList(newList: List<data>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.bind(items[position], onItemClick, context)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        private val binding: ItemCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: data, onItemClick: (data) -> Unit, context: Context) {
            binding.tvName.text = item.name
            binding.tvId.text = "#${item.number}"

                Glide.with(context)
                    .load(item.image)
                    .placeholder(R.drawable.img_card)
                    .error(R.drawable.img_card)
                    .into(binding.ivPokemon)


            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}

