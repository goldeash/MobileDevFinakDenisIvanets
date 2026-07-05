package com.example.examprojectdenisivanets.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.examprojectdenisivanets.R
import com.example.examprojectdenisivanets.data.Plant
import com.example.examprojectdenisivanets.data.PlantType
import com.example.examprojectdenisivanets.viewmodel.ARG_PLANT_ID
import com.example.examprojectdenisivanets.viewmodel.PlantDetailViewModel
import com.example.examprojectdenisivanets.viewmodel.PlantViewModelFactory
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class PlantDetailFragment : Fragment(R.layout.fragment_plant_detail) {

    private val viewModel: PlantDetailViewModel by viewModels {
        PlantViewModelFactory(plantRepository())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appBar: AppBarLayout = view.findViewById(R.id.detail_app_bar)
        val toolbar: MaterialToolbar = view.findViewById(R.id.detail_toolbar)
        val scroll: NestedScrollView = view.findViewById(R.id.detail_scroll)
        val typeIcon: ImageView = view.findViewById(R.id.detail_type_icon)
        val typeLabel: TextView = view.findViewById(R.id.detail_type_label)
        val fieldsContainer: LinearLayout = view.findViewById(R.id.detail_fields_container)
        val editButton: View = view.findViewById(R.id.detail_edit_button)
        val deleteButton: View = view.findViewById(R.id.detail_delete_button)

        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        editButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_detail_to_edit,
                Bundle().apply { putLong(ARG_PLANT_ID, requireArguments().getLong(ARG_PLANT_ID)) }
            )
        }

        applyEdgeToEdgeInsets(view, appBar, scroll)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.plant.collect { plant ->
                    if (plant == null) return@collect
                    toolbar.title = plant.name
                    typeIcon.setImageResource(plant.type.iconRes)
                    typeLabel.setText(plant.type.labelRes)
                    bindFields(fieldsContainer, plant)
                    deleteButton.setOnClickListener {
                        showDeletePlantDialog(plant) {
                            viewModel.deletePlant()
                            findNavController().navigateUp()
                        }
                    }
                }
            }
        }
    }

    private fun bindFields(container: LinearLayout, plant: Plant) {
        container.removeAllViews()
        addField(container, R.string.field_species, plant.species.ifBlank { getString(R.string.value_empty) })
        addField(container, R.string.field_location, plant.location.ifBlank { getString(R.string.value_empty) })
        addField(container, R.string.detail_watering_interval, getString(R.string.watering_every_days, plant.wateringIntervalDays))
        addField(container, R.string.field_last_watered, formatUtcDate(plant.lastWateredAt))

        val statusColor: Int
        val statusText: String
        if (plant.isWateringDue) {
            statusText = getString(R.string.watering_due)
            statusColor = R.color.status_due
        } else {
            statusText = getString(R.string.watering_in_days, plant.daysUntilWatering)
            statusColor = R.color.status_ok
        }
        addField(container, R.string.detail_watering_status, statusText)
            .setTextColor(ContextCompat.getColor(requireContext(), statusColor))

        when (plant.type) {
            PlantType.REGULAR ->
                addField(container, R.string.field_needs_misting, yesNo(plant.needsMisting))
            PlantType.SUCCULENT ->
                addField(container, R.string.field_winter_dormancy, yesNo(plant.needsWinterDormancy))
        }

        addField(container, R.string.field_note, plant.note.ifBlank { getString(R.string.value_empty) })
    }

    private fun addField(container: LinearLayout, labelRes: Int, value: String): TextView {
        val row = LayoutInflater.from(container.context)
            .inflate(R.layout.view_detail_row, container, false)
        row.findViewById<TextView>(R.id.row_label).setText(labelRes)
        val valueView = row.findViewById<TextView>(R.id.row_value)
        valueView.text = value
        container.addView(row)
        return valueView
    }

    private fun yesNo(value: Boolean?): String =
        getString(if (value == true) R.string.yes else R.string.no)
}
