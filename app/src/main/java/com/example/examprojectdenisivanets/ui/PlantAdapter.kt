package com.example.examprojectdenisivanets.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.examprojectdenisivanets.R
import com.example.examprojectdenisivanets.data.Plant

class PlantAdapter(
    private val onPlantClick: (Plant) -> Unit,
    private val onPlantLongClick: (Plant) -> Unit
) : ListAdapter<Plant, PlantAdapter.PlantViewHolder>(PlantDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plant, parent, false)
        return PlantViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlantViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PlantViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val typeIcon: ImageView = itemView.findViewById(R.id.plant_type_icon)
        private val nameView: TextView = itemView.findViewById(R.id.plant_name)
        private val locationView: TextView = itemView.findViewById(R.id.plant_location)
        private val statusView: TextView = itemView.findViewById(R.id.watering_status)

        fun bind(plant: Plant) {
            val context = itemView.context
            typeIcon.setImageResource(plant.type.iconRes)
            typeIcon.contentDescription = context.getString(plant.type.labelRes)
            nameView.text = plant.name
            locationView.text = plant.location

            if (plant.isWateringDue) {
                statusView.text = context.getString(R.string.watering_due)
                statusView.setTextColor(ContextCompat.getColor(context, R.color.status_due))
            } else {
                statusView.text =
                    context.getString(R.string.watering_in_days, plant.daysUntilWatering)
                statusView.setTextColor(ContextCompat.getColor(context, R.color.status_ok))
            }

            itemView.setOnClickListener { onPlantClick(plant) }
            itemView.setOnLongClickListener {
                onPlantLongClick(plant)
                true
            }
        }
    }

    private object PlantDiffCallback : DiffUtil.ItemCallback<Plant>() {
        override fun areItemsTheSame(oldItem: Plant, newItem: Plant) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Plant, newItem: Plant) = oldItem == newItem
    }
}
