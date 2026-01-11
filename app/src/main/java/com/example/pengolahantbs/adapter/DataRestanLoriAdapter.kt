package com.example.pengolahantbs.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Restan_Lori

class DataRestanLoriAdapter (
    private var items: MutableList<Restan_Lori>,
    private val onEditClick: (Restan_Lori) -> Unit,
    private val onHapusClick: (Restan_Lori) -> Unit
    ) : RecyclerView.Adapter<DataRestanLoriAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTanggalJam = view.findViewById<TextView>(R.id.tvTanggalJam)
        val tvParams = view.findViewById<TextView>(R.id.tvParams)
        val tvParamss = view.findViewById<TextView>(R.id.tvParamss)
        val tvParamsss = view.findViewById<TextView>(R.id.tvParamsss)
        val btnEdit = view.findViewById<TextView>(R.id.btnEdit)
        val btnHapus = view.findViewById<TextView>(R.id.btnHapus)

    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_restan_lori, parent, false)
        return VH(v)
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.tvTanggalJam.text = d.displayTanggal()
        holder.tvParams.text = "Restan Siang : ${d.Restan_Siang}  •  Restan Asumsi Siang : ${d.Restan_Asumsi_Siang}"
        holder.tvParamss.text = "Restan Malam : ${d.Restan_Malam} •  Restan Asumsi Malam : ${d.Restan_Asumsi_Malam}"
        holder.tvParamsss.text = "Dalam rebusan : ${d.Dalam_rebusan}  •  Belakang Rebusan : ${d.Belakang_rebusan}  •  Restan Rebusan : ${d.Restan_rebusan}"

        holder.btnHapus.setOnClickListener { onHapusClick(d) }
        holder.btnEdit.setOnClickListener { onEditClick(d) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Restan_Lori>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}