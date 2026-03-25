package com.example.exercisestracker.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.exercisestracker.R
import com.example.exercisestracker.data.Exercise
import com.example.exercisestracker.databinding.FragmentDetailBinding

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExerciseViewModel by viewModels()
    private val args: DetailFragmentArgs by navArgs()

    private var currentExercise: Exercise? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val exerciseId = args.exerciseId
        if (exerciseId != -1) {
            viewModel.allExercises.observe(viewLifecycleOwner) { exercises ->
                currentExercise = exercises.find { it.id == exerciseId }
                currentExercise?.let {
                    binding.editName.setText(it.name)
                    binding.editReps.setText(it.reps.toString())
                    binding.editWeight.setText(it.weight.toString())
                    binding.buttonSave.text = "Update Exercise"
                    binding.buttonDelete.visibility = View.VISIBLE
                }
            }
        }

        binding.buttonSave.setOnClickListener {
            saveExercise()
        }

        binding.buttonDelete.setOnClickListener {
            currentExercise?.let {
                viewModel.delete(it)
                findNavController().navigateUp()
            }
        }

        startExerciseAnimation()
    }

    private fun saveExercise() {
        val name = binding.editName.text.toString()
        val reps = binding.editReps.text.toString().toIntOrNull() ?: 0
        val weight = binding.editWeight.text.toString().toDoubleOrNull() ?: 0.0

        if (name.isBlank()) return

        val exercise = Exercise(
            id = if (currentExercise == null) 0 else currentExercise!!.id,
            name = name,
            reps = reps,
            weight = weight,
            genderType = "General" // Simplified for this example
        )

        if (currentExercise == null) {
            viewModel.insert(exercise)
        } else {
            viewModel.update(exercise)
        }
        findNavController().navigateUp()
    }

    private fun startExerciseAnimation() {
        val animation = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_and_scale)
        binding.imageAnimation.startAnimation(animation)
        // In a real app, you would cycle through frames here.
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
