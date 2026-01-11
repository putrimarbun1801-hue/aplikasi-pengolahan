package com.example.pengolahantbs.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Sludge_superator

class DataSludgesuperatorAdapter (
    private var items: MutableList<Sludge_superator>,
    private val onEditClick: (Sludge_superator) -> Unit,
    private val onHapusClick: (Sludge_superator) -> Unit
    ) : RecyclerView.Adapter<DataSludgesuperatorAdapter.VH>() {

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
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_data_sludge_superator, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder:VH, position: Int) {
        val d = items[position]
        holder.tvUnitNo.text = "Unit: ${d.unit_no ?: "-"}"
        holder.tvTanggalJam.text = "${d.displayTanggal()}  •  ${d.jam ?: "-"}"
        holder.tvShiftStartStop.text = "${d.shift?.takeIf { it.isNotBlank() } ?: "-"}  /  ${d.start_stop ?: "-"}"

        // Menampilkan tekanan / temperatur / beban (tampilkan '-' jika kosong)
        val temperaturAir = d.temperatur_Air?.takeIf { it.isNotBlank() } ?: "-"
        val temperatureLumpur = d.temperature_Lumpur?.takeIf { it.isNotBlank() } ?: "-"
        val temperatureMKS = d.temperature_MKS?.takeIf { it.isNotBlank() } ?: "-"
        val temp = d.kapasitas?.takeIf { it.isNotBlank() } ?: "-"
        val beban = d.beban?.takeIf { it.isNotBlank() } ?: "-"
        holder.tvParams.text = "Temperature: $temperaturAir  •  $temperatureLumpur  •  $temperatureMKS  •  Kapasitas: $temp  •  Beban: $beban"

        // Keterangan / catatan penting
        val keterangan = d.keterangan?.takeIf { it.isNotBlank() }
        val catatan = d.catatan_kejadian_penting?.takeIf { it.isNotBlank() }
        holder.tvKeterangan.text = (keterangan ?: catatan ?: "-")

        holder.btnHapus.setOnClickListener { onHapusClick(d) }
        holder.btnEdit.setOnClickListener { onEditClick(d) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Sludge_superator>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}