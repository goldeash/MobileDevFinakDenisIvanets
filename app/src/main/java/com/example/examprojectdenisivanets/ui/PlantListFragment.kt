package com.example.examprojectdenisivanets.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.examprojectdenisivanets.R
import com.example.examprojectdenisivanets.viewmodel.ARG_PLANT_ID
import com.example.examprojectdenisivanets.viewmodel.PlantListViewModel
import com.example.examprojectdenisivanets.viewmodel.PlantViewModelFactory
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class PlantListFragment : Fragment(R.layout.fragment_plant_list) {

    private val viewModel: PlantListViewModel by viewModels {
        PlantViewModelFactory(plantRepository())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appBar: AppBarLayout = view.findViewById(R.id.list_app_bar)
        val recycler: RecyclerView = view.findViewById(R.id.plant_recycler)
        val emptyView: View = view.findViewById(R.id.empty_view)
        val addFab: FloatingActionButton = view.findViewById(R.id.add_plant_fab)

        val adapter = PlantAdapter(
            onPlantClick = { plant ->
                findNavController().navigate(
                    R.id.action_list_to_detail,
                    Bundle().apply { putLong(ARG_PLANT_ID, plant.id) }
                )
            },
            onPlantLongClick = { plant ->
                showDeletePlantDialog(plant) { viewModel.deletePlant(plant) }
            }
        )
        adapter.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        recycler.adapter = adapter

        addFab.setOnClickListener {
            findNavController().navigate(R.id.action_list_to_edit)
        }

        applyEdgeToEdgeInsets(view, appBar, recycler, addFab)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.plants.collect { plants ->
                    adapter.submitList(plants)
                    emptyView.isVisible = plants?.isEmpty() == true
                }
            }
        }
    }
}
