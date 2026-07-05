package com.example.examprojectdenisivanets.ui

import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.example.examprojectdenisivanets.PlantsApplication
import com.example.examprojectdenisivanets.R
import com.example.examprojectdenisivanets.data.Plant
import com.example.examprojectdenisivanets.data.PlantRepository
import com.example.examprojectdenisivanets.data.PlantType
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DateFormat
import java.util.Date
import java.util.TimeZone

val PlantType.labelRes: Int
    get() = when (this) {
        PlantType.REGULAR -> R.string.plant_type_regular
        PlantType.SUCCULENT -> R.string.plant_type_succulent
    }

val PlantType.iconRes: Int
    get() = when (this) {
        PlantType.REGULAR -> R.drawable.ic_plant_regular
        PlantType.SUCCULENT -> R.drawable.ic_plant_succulent
    }

fun formatUtcDate(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))

fun Fragment.plantRepository(): PlantRepository =
    (requireActivity().application as PlantsApplication).repository

fun Fragment.showDeletePlantDialog(plant: Plant, onConfirm: () -> Unit) {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.delete_dialog_title)
        .setMessage(getString(R.string.delete_dialog_message, plant.name))
        .setPositiveButton(R.string.delete) { _, _ -> onConfirm() }
        .setNegativeButton(R.string.cancel, null)
        .show()
}

fun applyEdgeToEdgeInsets(root: View, topBar: View, content: View, floatingButton: View? = null) {
    val baseContentBottom = content.paddingBottom
    val baseButtonMargin = floatingButton
        ?.let { it.layoutParams as ViewGroup.MarginLayoutParams }
        ?.bottomMargin ?: 0

    ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        topBar.updatePadding(left = bars.left, top = bars.top, right = bars.right)
        content.updatePadding(
            left = bars.left,
            right = bars.right,
            bottom = baseContentBottom + bars.bottom
        )
        floatingButton?.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            bottomMargin = baseButtonMargin + bars.bottom
        }
        WindowInsetsCompat.CONSUMED
    }
}
