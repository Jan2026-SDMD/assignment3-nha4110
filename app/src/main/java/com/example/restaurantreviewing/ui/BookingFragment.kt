package com.example.restaurantreviewing.ui

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.databinding.FragmentBookingBinding
import com.example.restaurantreviewing.model.Booking
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class BookingFragment : Fragment() {
    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!
    private var selectedDate: String = ""
    private var selectedTime: String = "18:00"

    private val dbUrl = "https://restaurant-review-b4a73-default-rtdb.asia-southeast1.firebasedatabase.app"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Check Login State immediately
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val userEmail = sharedPref.getString("userEmail", null)

        if (userEmail == null) {
            Toast.makeText(context, "Please login to book a table", Toast.LENGTH_LONG).show()
            // Optional: Auto-navigate to profile if they aren't logged in
            // findNavController().navigate(R.id.profileFragment)
        }

        binding.rvCalendarGrid.layoutManager = GridLayoutManager(context, 7)
        binding.rvCalendarGrid.adapter = CalendarAdapter { day ->
            showTimePickerDialog(day)
        }

        binding.tvGuestCount.text = getString(R.string.label_guests, 1)
        binding.sliderGuests.addOnChangeListener { _, value, _ ->
            binding.tvGuestCount.text = getString(R.string.label_guests, value.toInt())
        }

        binding.btnBackBooking.setOnClickListener { findNavController().popBackStack() }

        binding.btnConfirmBooking.setOnClickListener {
            val resId = arguments?.getString("restaurantId") ?: ""
            val resName = arguments?.getString("restaurantName") ?: ""
            saveBooking(resId, resName)
        }
    }

    private fun showTimePickerDialog(day: Int) {
        val dialog = BottomSheetDialog(requireContext())
        val dialogView = layoutInflater.inflate(R.layout.dialog_time_picker, null, false)

        val npHour = dialogView.findViewById<NumberPicker>(R.id.np_hour).apply {
            minValue = 0; maxValue = 23; value = 18
        }
        val npMin = dialogView.findViewById<NumberPicker>(R.id.np_minute).apply {
            minValue = 0; maxValue = 59; value = 0
        }

        dialogView.findViewById<View>(R.id.btn_set_time).setOnClickListener {
            selectedTime = String.format(Locale.US, "%02d:%02d", npHour.value, npMin.value)
            selectedDate = String.format(Locale.US, "%02d/04/2026", day)

            binding.tvSelectedDateDisplay.text = getString(R.string.reservation_summary, selectedDate, selectedTime)
            dialog.dismiss()
        }

        dialog.setContentView(dialogView)
        dialog.show()
    }

    private fun saveBooking(resId: String, resName: String) {
        // 2. Retrieve the actual email from the same session used in ProfileFragment
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val userEmail = sharedPref.getString("userEmail", null)

        if (userEmail == null) {
            Toast.makeText(context, "Cannot book: No user logged in", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(context, getString(R.string.error_fill_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val guests = binding.sliderGuests.value.toInt()
        val ref = FirebaseDatabase.getInstance(dbUrl).getReference("bookings")
        val bookingId = ref.push().key ?: return

        // 3. Use the real email from the session
        val newBooking = Booking(bookingId, resId, resName, selectedDate, selectedTime, guests, userEmail)

        ref.child(bookingId).setValue(newBooking).addOnSuccessListener {
            Toast.makeText(context, getString(R.string.booking_success), Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }.addOnFailureListener {
            Toast.makeText(context, "Database Error: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    inner class CalendarAdapter(val onClick: (Int) -> Unit) : RecyclerView.Adapter<CalendarAdapter.VH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val day = position + 1
            (holder.itemView as TextView).apply {
                text = day.toString()
                gravity = Gravity.CENTER
                textSize = 16f
                setPadding(0, 40, 0, 40)
                setOnClickListener { onClick(day) }
            }
        }

        override fun getItemCount() = 30
        inner class VH(v: View) : RecyclerView.ViewHolder(v)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}