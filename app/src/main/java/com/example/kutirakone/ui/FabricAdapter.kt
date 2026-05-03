package com.example.kutirakone.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.kutirakone.data.Fabric
import com.example.kutirakone.databinding.ItemFabricBinding

class FabricAdapter(
    private val fabrics: MutableList<Fabric>,
    private val onFabricClick: (Fabric) -> Unit
) : RecyclerView.Adapter<FabricAdapter.FabricViewHolder>() {

    inner class FabricViewHolder(val binding: ItemFabricBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FabricViewHolder {
        val binding = ItemFabricBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FabricViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FabricViewHolder, position: Int) {
        val fabric = fabrics[position]
        with(holder.binding) {
            ivFabric.load(fabric.imageUrl)
            tvMaterial.text = fabric.material
            tvSize.text = "Size: ${fabric.size}"
            root.setOnClickListener { onFabricClick(fabric) }
        }
    }

    override fun getItemCount(): Int = fabrics.size

    fun updateData(newItems: List<Fabric>) {
        fabrics.clear()
        fabrics.addAll(newItems)
        notifyDataSetChanged()
    }
}
