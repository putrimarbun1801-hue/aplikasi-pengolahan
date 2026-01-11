package com.example.pengolahantbs.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pengolahantbs.R
import com.example.pengolahantbs.model.Oil_purifier

class DataOilpurifierAdapter(
    private var items: MutableList<Oil_purifier>,
    private val onEditClick: (Oil_purifier) -> Unit,
    private val onHapusClick: (Oil_purifier) -> Unit
) : RecyclerView.Adapter<DataOilpurifierAdapter.VH>() {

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
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_data_oil_purifier, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.tvUnitNo.text = "Unit: ${d.unit_no ?: "-"}"
        holder.tvTanggalJam.text = "${d.displayTanggal()}  •  ${d.jam ?: "-"}"
        holder.tvShiftStartStop.text = "${d.shift?.takeIf { it.isNotBlank() } ?: "-"}  /  ${d.start_stop ?: "-"}"

        // Menampilkan tekanan / temperatur / beban (tampilkan '-' jika kosong)
        val temperaturMKS = d.temperatur_MKS?.takeIf { it.isNotBlank() } ?: "-"
        val temperaturOilTank = d.temperatur_OilTank?.takeIf { it.isNotBlank() } ?: "-"
        val temp = d.kapasitas?.takeIf { it.isNotBlank() } ?: "-"
        val beban = d.beban?.takeIf { it.isNotBlank() } ?: "-"
        holder.tvParams.text = "Temperatur: $temperaturMKS • $temperaturOilTank •  Kapasitas: $temp  •  Beban: $beban"

        // Keterangan / catatan penting
        val keterangan = d.keterangan?.takeIf { it.isNotBlank() }
        val catatan = d.catatan_kejadian_penting?.takeIf { it.isNotBlank() }
        holder.tvKeterangan.text = (keterangan ?: catatan ?: "-")

        holder.btnHapus.setOnClickListener { onHapusClick(d) }
        holder.btnEdit.setOnClickListener { onEditClick(d) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Oil_purifier>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}