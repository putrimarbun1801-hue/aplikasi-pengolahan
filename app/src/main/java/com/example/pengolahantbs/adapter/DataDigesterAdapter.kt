package com.example.pengolahantbs.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Digester

class DataDigesterAdapter(
    private var items: MutableList<Digester>,
    private val onEditClick: (Digester) -> Unit,
    private val onHapusClick: (Digester) -> Unit
    ) : RecyclerView.Adapter<DataDigesterAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvUnitNo: TextView = view.findViewById(R.id.tvUnitNo)
        val tvTanggalJam: TextView = view.findViewById(R.id.tvTanggalJam)
        val tvShiftStartStop: TextView = view.findViewById(R.id.tvShiftStartStop)
        val tvParams: TextView = view.findViewById(R.id.tvParams)
        val tvKeterangan: TextView = view.findViewById(R.id.tvKeterangan)
        val btnEdit: TextView = view.findViewById(R.id.btnEdit)
        val btnHapus = view.findViewById<TextView>(R.id.btnHapus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_data_digester, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.tvUnitNo.text = "Unit: ${d.unit_no ?: "-"}"
        holder.tvTanggalJam.text = "${d.displayTanggal()}  •  ${d.jam ?: "-"}"
        holder.tvShiftStartStop.text = "${d.shift?.takeIf { it.isNotBlank() } ?: "-"}  /  ${d.start_stop ?: "-"}"

        // Menampilkan tekanan / temperatur / beban (tampilkan '-' jika kosong)
        val tekanan = d.tekanan_uap?.takeIf { it.isNotBlank() } ?: "-"
        val temp = d.temperatur_mesin?.takeIf { it.isNotBlank() } ?: "-"
        val beban = d.beban?.takeIf { it.isNotBlank() } ?: "-"
        holder.tvParams.text = "Tekanan: $tekanan  •  Temp: $temp  •  Beban: $beban"

        // Keterangan / catatan penting
        val keterangan = d.keterangan?.takeIf { it.isNotBlank() }
        val catatan = d.catatan_kejadian_penting?.takeIf { it.isNotBlank() }
        holder.tvKeterangan.text = (keterangan ?: catatan ?: "-")

        holder.btnHapus.setOnClickListener { onHapusClick(d) }
        holder.btnEdit.setOnClickListener { onEditClick(d) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Digester>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}