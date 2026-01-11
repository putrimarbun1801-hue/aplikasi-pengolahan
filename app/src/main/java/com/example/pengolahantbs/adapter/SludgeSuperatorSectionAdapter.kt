package com.example.pengolahantbs.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.pengolahantbs.R
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class SludgeSuperatorSectionAdapter(
    private val onHeaderClick: (dateIso: String) -> Unit
) : RecyclerView.Adapter<SludgeSuperatorSectionAdapter.HeaderVH>() {

    private val parseFormats = listOf(
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    )

    private val sdfOut = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    data class Header(val dateIso: String)

    private val headers = mutableListOf<Header>()

    fun updateData(newHeaders: List<Header>) {
        headers.clear()
        headers.addAll(newHeaders)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_date_card, parent, false)
        return HeaderVH(v)
    }

    override fun onBindViewHolder(holder: HeaderVH, position: Int) {
        val header = headers[position]
        holder.tvDate.text = formatDateToDisplay(header.dateIso)
        holder.card.setOnClickListener {
            onHeaderClick(header.dateIso)
        }
    }

    override fun getItemCount(): Int = headers.size

    private fun formatDateToDisplay(dateStr: String): String {
        for (fmt in parseFormats) {
            try {
                fmt.isLenient = false
                val d = fmt.parse(dateStr)
                if (d != null) return sdfOut.format(d)
            } catch (e: ParseException) {

            } catch (e: Exception) {
            }
        }

        return dateStr
    }

    class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.cardDate)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
    }
}