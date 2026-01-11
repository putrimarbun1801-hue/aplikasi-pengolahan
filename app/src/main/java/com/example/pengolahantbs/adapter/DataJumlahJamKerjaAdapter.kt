package com.example.pengolahantbs.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Jumlah_Jam_Kerja

class DataJumlahJamKerjaAdapter(
    private var items: MutableList<Jumlah_Jam_Kerja>,
    private val onEditClick: (Jumlah_Jam_Kerja) -> Unit,
    private val onHapusClick: (Jumlah_Jam_Kerja) -> Unit
) : RecyclerView.Adapter<DataJumlahJamKerjaAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTanggal = view.findViewById<TextView>(R.id.tvTanggalJam)
        val tvParams = view.findViewById<TextView>(R.id.tvParams)
        val btnEdit = view.findViewById<TextView>(R.id.btnEdit)
        val btnHapus = view.findViewById<TextView>(R.id.btnHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_data_jumlah_jam_kerja, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.tvTanggal.text = d.displayTanggal()
        holder.tvParams.text = "Start : ${d.Start}  •  Stop : ${d.Stop}"

        holder.btnHapus.setOnClickListener { onHapusClick(d) }
        holder.btnEdit.setOnClickListener { onEditClick(d) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Jumlah_Jam_Kerja>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}