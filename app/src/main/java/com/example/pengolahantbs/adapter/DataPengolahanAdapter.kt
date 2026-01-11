package com.example.pengolahantbs.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Pengolahan

class DataPengolahanAdapter(
    private var items: MutableList<Pengolahan>,
    private var onItemClick: (Pengolahan) -> Unit,
    private val onEditClick: (Pengolahan) -> Unit,
    private val onHapusClick: (Pengolahan) -> Unit
) :
    RecyclerView.Adapter<DataPengolahanAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val tvTbsDiolah: TextView = view.findViewById(R.id.tvTbsDiolah)
        val tvRestan: TextView = view.findViewById(R.id.tvRestan)
        val tvKapasitasOlah: TextView = view.findViewById(R.id.tvKapasitasOlah)
        val btnEdit: TextView = view.findViewById(R.id.btnEdit)
        val btnHapus: TextView = view.findViewById(R.id.btnHapus)
        val root: View = view
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_data_pengolahan, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.tvTanggal.text = "${d.displayTanggal()}"
        holder.tvTbsDiolah.text = "TBS Diolah: ${d.TBS_Diolah ?: "-"}"
        holder.tvRestan.text = "Restan: ${d.Restan ?: "-"}"
        holder.tvKapasitasOlah.text = "Kapasitas Olah: ${d.Kapasitas_Olah ?: "-"}"

        holder.root.setOnClickListener { onItemClick(d) }

        holder.btnEdit.setOnClickListener { onEditClick(d) }
        holder.btnHapus.setOnClickListener { onHapusClick(d) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Pengolahan>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}