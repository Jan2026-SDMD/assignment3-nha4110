package com.example.restaurantreviewing.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.model.Booking

class BookingAdapter(
    private val bookings: List<Booking>,
    private val onBookingClick: (Booking) -> Unit,
    private val onDeleteClick: (Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingVH>() {

    class BookingVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvResName: TextView = view.findViewById(R.id.tv_res_name)
        val tvDate: TextView = view.findViewById(R.id.tv_date)
        val tvTime: TextView = view.findViewById(R.id.tv_time)
        val tvGuests: TextView = view.findViewById(R.id.tv_guests)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_delete_booking)
        val tvEdit: TextView = view.findViewById(R.id.tv_edit_label)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingVH(view)
    }

    override fun onBindViewHolder(holder: BookingVH, position: Int) {
        val booking = bookings[position]
        val context = holder.itemView.context

        holder.tvResName.text = booking.restaurantName
        holder.tvDate.text = booking.date
        holder.tvTime.text = booking.time

        // FIX: Using the shorter string resource to prevent cramping
        holder.tvGuests.text = context.getString(R.string.label_guests, booking.guests)

        val editListener = View.OnClickListener { onBookingClick(booking) }
        holder.itemView.setOnClickListener(editListener)
        holder.tvEdit.setOnClickListener(editListener)

        holder.btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Cancel Reservation")
                .setMessage("Cancel your booking at ${booking.restaurantName}?")
                .setPositiveButton("Yes") { _, _ -> onDeleteClick(booking) }
                .setNegativeButton("No", null)
                .show()
        }
    }

    override fun getItemCount() = bookings.size
}