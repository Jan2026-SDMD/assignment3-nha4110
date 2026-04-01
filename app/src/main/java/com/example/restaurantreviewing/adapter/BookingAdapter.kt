package com.example.restaurantreviewing.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.model.Booking

class BookingAdapter(private val bookings: List<Booking>) :
    RecyclerView.Adapter<BookingAdapter.BookingVH>() {

    class BookingVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(android.R.id.text1)
        val tvDetails: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingVH {
        // Using a simple built-in Android layout for now to keep it clean
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return BookingVH(view)
    }

    override fun onBindViewHolder(holder: BookingVH, position: Int) {
        val booking = bookings[position]
        holder.tvName.text = booking.restaurantName
        holder.tvDetails.text = "${booking.date} at ${booking.time} (${booking.guests} guests)"
    }

    override fun getItemCount() = bookings.size
}