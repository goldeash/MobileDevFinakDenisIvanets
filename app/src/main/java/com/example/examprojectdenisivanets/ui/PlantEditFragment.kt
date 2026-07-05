package com.example.examprojectdenisivanets.ui

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.view.isVisible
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
import com.example.examprojectdenisivanets.viewmodel.PlantEditViewModel
import com.example.examprojectdenisivanets.viewmodel.PlantViewModelFactory
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class PlantEditFragment : Fragment(R.layout.fragment_plant_edit) {

    private val viewModel: PlantEditViewModel by viewModels {
        PlantViewModelFactory(plantRepository())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appBar: AppBarLayout = view.findViewById(R.id.edit_app_bar)
        val toolbar: MaterialToolbar = view.findViewById(R.id.edit_toolbar)
        val scroll: NestedScrollView = view.findViewById(R.id.edit_scroll)
        val typeRadioGroup: RadioGroup = view.findViewById(R.id.type_radio_group)
        val typeValue: TextView = view.findViewById(R.id.type_value)
        val nameLayout: TextInputLayout = view.findViewById(R.id.name_input_layout)
        val nameInput: TextInputEditText = view.findViewById(R.id.name_input)
        val speciesInput: TextInputEditText = view.findViewById(R.id.species_input)
        val locationInput: TextInputEditText = view.findViewById(R.id.location_input)
        val intervalLayout: TextInputLayout = view.findViewById(R.id.interval_input_layout)
        val intervalInput: TextInputEditText = view.findViewById(R.id.interval_input)
        val dateInput: TextInputEditText = view.findViewById(R.id.date_input)
        val mistingCheckBox: CheckBox = view.findViewById(R.id.misting_checkbox)
        val dormancyCheckBox: CheckBox = view.findViewById(R.id.dormancy_checkbox)
        val noteInput: TextInputEditText = view.findViewById(R.id.note_input)
        val saveButton: View = view.findViewById(R.id.save_button)

        toolbar.setTitle(if (viewModel.isEditing) R.string.title_edit_plant else R.string.title_new_plant)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        typeRadioGroup.isVisible = !viewModel.isEditing
        typeValue.isVisible = viewModel.isEditing

        typeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            viewModel.selectType(
                if (checkedId == R.id.type_succulent_radio) PlantType.SUCCULENT
                else PlantType.REGULAR
            )
        }

        dateInput.setOnClickListener { showDatePicker() }
        attachDatePickerListener()

        saveButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val interval = intervalInput.text.toString().trim().toIntOrNull()

            nameLayout.error =
                if (name.isEmpty()) getString(R.string.error_name_required) else null
            intervalLayout.error =
                if (interval == null || interval <= 0) getString(R.string.error_interval_invalid) else null
            if (nameLayout.error != null || intervalLayout.error != null) {
                return@setOnClickListener
            }

            viewModel.savePlant(
                name = name,
                species = speciesInput.text.toString().trim(),
                location = locationInput.text.toString().trim(),
                wateringIntervalDays = requireNotNull(interval),
                needsMisting = mistingCheckBox.isChecked,
                needsWinterDormancy = dormancyCheckBox.isChecked,
                note = noteInput.text.toString().trim()
            )
            findNavController().popBackStack()
        }

        applyEdgeToEdgeInsets(view, appBar, scroll)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.selectedType.collect { type ->
                        typeValue.setText(type.labelRes)
                        typeRadioGroup.check(
                            if (type == PlantType.SUCCULENT) R.id.type_succulent_radio
                            else R.id.type_regular_radio
                        )
                        mistingCheckBox.isVisible = type == PlantType.REGULAR
                        dormancyCheckBox.isVisible = type == PlantType.SUCCULENT
                    }
                }
                launch {
                    viewModel.lastWateredAt.collect { dateInput.setText(formatUtcDate(it)) }
                }
                launch {
                    viewModel.originalPlant.collect { plant ->
                        if (plant != null && viewModel.shouldPopulateForm) {
                            populateForm(plant, nameInput, speciesInput, locationInput,
                                intervalInput, mistingCheckBox, dormancyCheckBox, noteInput)
                            viewModel.onFormPopulated()
                        }
                    }
                }
            }
        }
    }

    private fun populateForm(
        plant: Plant,
        nameInput: TextInputEditText,
        speciesInput: TextInputEditText,
        locationInput: TextInputEditText,
        intervalInput: TextInputEditText,
        mistingCheckBox: CheckBox,
        dormancyCheckBox: CheckBox,
        noteInput: TextInputEditText
    ) {
        nameInput.setText(plant.name)
        speciesInput.setText(plant.species)
        locationInput.setText(plant.location)
        intervalInput.setText(plant.wateringIntervalDays.toString())
        mistingCheckBox.isChecked = plant.needsMisting == true
        dormancyCheckBox.isChecked = plant.needsWinterDormancy == true
        noteInput.setText(plant.note)
    }

    private fun showDatePicker() {
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now())
            .build()
        MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.field_last_watered)
            .setSelection(viewModel.lastWateredAt.value)
            .setCalendarConstraints(constraints)
            .build()
            .apply { addOnPositiveButtonClickListener { viewModel.setLastWatered(it) } }
            .show(childFragmentManager, DATE_PICKER_TAG)
    }

    @Suppress("UNCHECKED_CAST")
    private fun attachDatePickerListener() {
        val picker = childFragmentManager
            .findFragmentByTag(DATE_PICKER_TAG) as? MaterialDatePicker<Long> ?: return
        picker.addOnPositiveButtonClickListener { viewModel.setLastWatered(it) }
    }

    private companion object {
        const val DATE_PICKER_TAG = "lastWateredDatePicker"
    }
}
