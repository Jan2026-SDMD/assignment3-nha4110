package com.example.restaurantreviewing.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.model.Booking

class BookingAdapter(
    private val bookings: List<Booking>,
    private val onBookingClick: (Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingVH>() {

    // Update the ViewHolder to find the IDs from your new item_booking.xml
    class BookingVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvResName: TextView = view.findViewById(R.id.tv_res_name)
        val tvDate: TextView = view.findViewById(R.id.tv_date)
        val tvTime: TextView = view.findViewById(R.id.tv_time)
        val tvGuests: TextView = view.findViewById(R.id.tv_guests)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingVH {
        // Inflate your custom layout instead of simple_list_item_2
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingVH(view)
    }

    override fun onBindViewHolder(holder: BookingVH, position: Int) {
        val booking = bookings[position]
        val context = holder.itemView.context

        // Bind data to your specific TextViews
        holder.tvResName.text = booking.restaurantName
        holder.tvDate.text = booking.date
        holder.tvTime.text = booking.time

        // Use a string resource for guests (e.g., "%d Guests")
        holder.tvGuests.text = context.getString(R.string.label_guests, booking.guests)

        holder.itemView.setOnClickListener { onBookingClick(booking) }
    }

    override fun getItemCount() = bookings.size
}