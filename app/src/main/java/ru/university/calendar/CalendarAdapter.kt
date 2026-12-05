package ru.university.calendar

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import java.time.LocalDate

class CalendarAdapter(
    private val onDayClick: (LocalDate) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {

    private var days: List<CalendarDay> = emptyList()

    class DayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dayNumber: TextView = itemView.findViewById(R.id.dayNumber)
        val taskDot: View = itemView.findViewById(R.id.taskDot)

        // Обычный цвет текста запоминаем сразу: выбранный день красится другим цветом,
        // а клетки переиспользуются, и цвет надо уметь вернуть
        val defaultTextColor: Int = dayNumber.currentTextColor
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val day = days[position]
        val date = day.date

        if (date == null) {
            // Пустая клетка перед первым числом месяца
            holder.dayNumber.text = ""
            holder.dayNumber.background = null
            holder.taskDot.visibility = View.INVISIBLE
            holder.itemView.setOnClickListener(null)
            holder.itemView.isClickable = false
            return
        }

        holder.dayNumber.text = date.dayOfMonth.toString()
        holder.taskDot.visibility = if (day.taskCount > 0) View.VISIBLE else View.INVISIBLE

        when {
            day.isSelected -> {
                holder.dayNumber.setBackgroundResource(R.drawable.bg_day_selected)
                holder.dayNumber.setTextColor(
                    MaterialColors.getColor(
                        holder.itemView.context,
                        com.google.android.material.R.attr.colorOnPrimary,
                        Color.WHITE
                    )
                )
            }
            day.isToday -> {
                holder.dayNumber.setBackgroundResource(R.drawable.bg_day_today)
                holder.dayNumber.setTextColor(holder.defaultTextColor)
            }
            else -> {
                holder.dayNumber.background = null
                holder.dayNumber.setTextColor(holder.defaultTextColor)
            }
        }

        holder.itemView.setOnClickListener { onDayClick(date) }
    }

    override fun getItemCount(): Int = days.size

    fun submitDays(newDays: List<CalendarDay>) {
        days = newDays
        notifyDataSetChanged()
    }
}