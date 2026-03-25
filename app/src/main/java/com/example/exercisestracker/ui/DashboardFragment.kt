package com.example.exercisestracker.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.exercisestracker.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExerciseViewModel by viewModels()

    override fun onCreateView(
        LayoutInflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(LayoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.daysCount.observe(viewLifecycleOwner) { count ->
            binding.textDaysCount.text = (count ?: 0).toString()
            updateSuggestion(count ?: 0)
        }
    }

    private fun updateSuggestion(days: Int) {
        val suggestion = when {
            days == 0 -> "Welcome! Log your first workout to start your streak."
            days < 3 -> "Great start! Consistency is key."
            days < 7 -> "You're building a solid habit! Keep it up."
            else -> "Elite athlete status! You're crushing it."
        }
        binding.textSuggestion.text = suggestion
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
