package com.example.pengolahantbs

import android.app.AlertDialog
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.pengolahantbs.model.Rebusan

class DataRebusanAdapter(
    private val items: MutableList<Rebusan>,
    private val onHapusClick: (Rebusan) -> Unit
) : RecyclerView.Adapter<DataRebusanAdapter.VH>() {

    interface Listener {
        fun onItemClick(item: Rebusan)
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivThumb: ImageView = view.findViewById(R.id.ivIcon)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val tvJam: TextView = view.findViewById(R.id.tvJam)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val btnHapus = view.findViewById<TextView>(R.id.btnHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_data_rebusan, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvTanggal.text = item.displayTanggal()
        holder.tvJam.text = item.displayJam()
        holder.tvTitle.text = item.file_name ?: "—"

        holder.ivThumb.load(item.image_url) {
            crossfade(true)
            placeholder(R.drawable.ic_launcher_foreground)
            error(R.drawable.ic_launcher_foreground)
        }
        var imageUrl = item.image_url
        Log.d("IMAGE_MODAL", "Original image_url: $imageUrl")

        holder.btnHapus.setOnClickListener { onHapusClick(item) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<Rebusan>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeAt(position: Int) {
        items.removeAt(position)
        notifyItemRemoved(position)
    }
}