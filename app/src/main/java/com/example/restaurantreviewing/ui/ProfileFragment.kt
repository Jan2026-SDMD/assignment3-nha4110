package com.example.restaurantreviewing.ui

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.restaurantreviewing.R
import com.example.restaurantreviewing.adapter.BookingAdapter
import com.example.restaurantreviewing.adapter.RestaurantAdapter
import com.example.restaurantreviewing.databinding.FragmentProfileBinding
import com.example.restaurantreviewing.model.Booking
import com.example.restaurantreviewing.model.Restaurant
import com.google.android.material.tabs.TabLayout
import com.google.firebase.database.*

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val dbUrl = "https://restaurant-review-b4a73-default-rtdb.asia-southeast1.firebasedatabase.app"

    private var favoriteIds = mutableSetOf<String>()
    private var favoriteRestaurants = mutableListOf<Restaurant>()
    private var userBookings = mutableListOf<Booking>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // FIX: Explicitly set LayoutManager and disable nested scrolling to solve the "cutoff" issue
        binding.rvProfileData.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProfileData.isNestedScrollingEnabled = false

        updateThemeIcon()
        checkLoginState()
        setupListeners()
        setupTabs()
    }

    private fun checkLoginState() {
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val userName = sharedPref.getString("userName", null)
        val userEmail = sharedPref.getString("userEmail", null)

        if (userName != null && userEmail != null) {
            showProfile(userName)
            loadUserFavorites(userEmail)
            loadUserBookings(userEmail)
        } else {
            showSignup()
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.tvGoToLogin.setOnClickListener { showLogin() }
        binding.tvGoToSignup.setOnClickListener { showSignup() }

        binding.btnDoSignup.setOnClickListener {
            val name = binding.etRegName.text.toString().trim()
            val email = binding.etRegEmail.text.toString().trim()
            val pass = binding.etRegPassword.text.toString()
            val confirm = binding.etRegConfirm.text.toString()

            if (validateSignup(name, email, pass, confirm)) registerUser(name, email, pass)
        }

        binding.btnDoLogin.setOnClickListener {
            val email = binding.etLoginEmail.text.toString().trim()
            val pass = binding.etLoginPassword.text.toString()
            if (email.isNotEmpty() && pass.isNotEmpty()) loginUser(email, pass)
        }

        binding.btnLogout.setOnClickListener {
            requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit { clear() }
            userBookings.clear()
            favoriteRestaurants.clear()
            showSignup()
        }

        binding.btnThemeToggle.setOnClickListener {
            val currentMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val newMode = if (currentMode == Configuration.UI_MODE_NIGHT_YES)
                AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES

            requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE).edit {
                putInt("theme_mode", newMode)
            }
            AppCompatDelegate.setDefaultNightMode(newMode)
        }
    }

    private fun showProfile(name: String) {
        if (_binding == null) return
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val email = sharedPref.getString("userEmail", "N/A") ?: "N/A"

        binding.tvPageTitle.text = getString(R.string.welcome_user, name)
        binding.tvSettingsName.text = getString(R.string.settings_label_username, name)
        binding.tvSettingsEmail.text = getString(R.string.settings_label_email, email)

        binding.layoutSignup.visibility = View.GONE
        binding.layoutLogin.visibility = View.GONE
        binding.layoutProfileMain.visibility = View.VISIBLE

        binding.profileTabs.getTabAt(0)?.select()
        showTabContent("favorites")
    }

    private fun updateThemeIcon() {
        if (_binding == null) return
        val currentMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        binding.btnThemeToggle.setImageResource(
            if (currentMode == Configuration.UI_MODE_NIGHT_YES) R.drawable.light_mode else R.drawable.dark_mode
        )
    }

    private fun setupTabs() {
        binding.profileTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> showTabContent("favorites")
                    1 -> showTabContent("bookings")
                    2 -> showTabContent("settings")
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun showTabContent(type: String) {
        if (_binding == null) return
        binding.rvProfileData.visibility = View.GONE
        binding.tvEmptyMessage.visibility = View.GONE
        binding.layoutSettings.visibility = View.GONE

        when (type) {
            "favorites" -> {
                if (favoriteRestaurants.isEmpty()) {
                    binding.tvEmptyMessage.setText(R.string.no_favs)
                    binding.tvEmptyMessage.visibility = View.VISIBLE
                } else {
                    binding.rvProfileData.visibility = View.VISIBLE
                    updateFavoriteAdapter(favoriteRestaurants)
                }
            }
            "bookings" -> {
                if (userBookings.isEmpty()) {
                    binding.tvEmptyMessage.setText(R.string.no_bookings)
                    binding.tvEmptyMessage.visibility = View.VISIBLE
                } else {
                    binding.rvProfileData.visibility = View.VISIBLE
                    binding.rvProfileData.adapter = BookingAdapter(userBookings, { booking ->
                        val bundle = Bundle().apply {
                            putString("bookingId", booking.id)
                            putString("restaurantId", booking.restaurantId)
                            putString("restaurantName", booking.restaurantName)
                        }
                        findNavController().navigate(R.id.action_profileFragment_to_bookingFragment, bundle)
                    }, { bookingToDelete ->
                        deleteBookingFromFirebase(bookingToDelete.id)
                    })
                }
            }
            "settings" -> {
                binding.layoutSettings.visibility = View.VISIBLE
            }
        }
    }

    private fun deleteBookingFromFirebase(bookingId: String) {
        FirebaseDatabase.getInstance(dbUrl).getReference("bookings")
            .child(bookingId)
            .removeValue()
            .addOnSuccessListener {
                if (isAdded) toast("Reservation cancelled successfully")
            }
    }

    private fun loadUserFavorites(email: String) {
        val userId = email.replace(".", "_").replace("@", "_")
        FirebaseDatabase.getInstance(dbUrl).getReference("users").child(userId).child("favorites")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (_binding == null || !isAdded) return
                    favoriteIds.clear()
                    snapshot.children.forEach { it.key?.let { id -> favoriteIds.add(id) } }
                    loadRestaurantDetails()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun loadUserBookings(email: String) {
        FirebaseDatabase.getInstance(dbUrl).getReference("bookings")
            .orderByChild("userEmail").equalTo(email)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (_binding == null || !isAdded) return
                    userBookings.clear()
                    snapshot.children.forEach { child ->
                        child.getValue(Booking::class.java)?.let { booking ->
                            booking.id = child.key ?: ""
                            userBookings.add(booking)
                        }
                    }
                    if (binding.profileTabs.selectedTabPosition == 1) showTabContent("bookings")
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun loadRestaurantDetails() {
        FirebaseDatabase.getInstance(dbUrl).getReference("restaurants")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (_binding == null || !isAdded) return
                    favoriteRestaurants.clear()
                    snapshot.children.forEach { child ->
                        child.getValue(Restaurant::class.java)?.let { restaurant ->
                            restaurant.id = child.key ?: ""
                            if (favoriteIds.contains(restaurant.id)) {
                                restaurant.isFavorite = true
                                favoriteRestaurants.add(restaurant)
                            }
                        }
                    }
                    if (binding.profileTabs.selectedTabPosition == 0) showTabContent("favorites")
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun updateFavoriteAdapter(list: List<Restaurant>) {
        if (_binding == null) return
        binding.rvProfileData.adapter = RestaurantAdapter(list, { restaurant ->
            val bundle = Bundle().apply { putString("restaurantId", restaurant.id) }
            findNavController().navigate(R.id.action_profileFragment_to_restaurantDetailFragment, bundle)
        }, { restaurant ->
            handleFavoriteRemoval(restaurant)
        })
    }

    private fun handleFavoriteRemoval(restaurant: Restaurant) {
        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val email = sharedPref.getString("userEmail", "") ?: ""
        val userId = email.replace(".", "_").replace("@", "_")
        FirebaseDatabase.getInstance(dbUrl).getReference("users")
            .child(userId).child("favorites").child(restaurant.id).setValue(null)
    }

    private fun loginUser(email: String, pass: String) {
        val userId = email.replace(".", "_").replace("@", "_")
        FirebaseDatabase.getInstance(dbUrl).getReference("users").child(userId).get()
            .addOnSuccessListener { snapshot ->
                if (_binding == null) return@addOnSuccessListener
                if (snapshot.exists() && snapshot.child("password").value.toString() == pass) {
                    val name = snapshot.child("username").value.toString()
                    saveUserSession(name, email)
                } else {
                    toast(getString(R.string.invalid_credentials))
                }
            }
    }

    private fun registerUser(name: String, email: String, pass: String) {
        val userId = email.replace(".", "_").replace("@", "_")
        val userData = mapOf("username" to name, "email" to email, "password" to pass)
        FirebaseDatabase.getInstance(dbUrl).getReference("users").child(userId).setValue(userData)
            .addOnSuccessListener {
                if (_binding == null) return@addOnSuccessListener
                toast(getString(R.string.signup_success))
                showLogin()
            }
    }

    private fun saveUserSession(name: String, email: String) {
        requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit {
            putString("userName", name)
            putString("userEmail", email)
        }
        showProfile(name)
        loadUserFavorites(email)
        loadUserBookings(email)
    }

    private fun validateSignup(name: String, email: String, pass: String, confirm: String): Boolean {
        val nameRegex = Regex("^[a-zA-Z0-9]*$")
        val passRegex = Regex("^(?=.*[A-Za-z])(?=.*\\d).+$")
        return when {
            !nameRegex.matches(name) -> { toast(getString(R.string.error_username_alpha)); false }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> { toast(getString(R.string.error_invalid_email)); false }
            !passRegex.matches(pass) -> { toast(getString(R.string.error_password_requirement)); false }
            pass != confirm -> { toast(getString(R.string.error_password_match)); false }
            else -> true
        }
    }

    private fun showSignup() {
        if (_binding == null) return
        binding.tvPageTitle.setText(R.string.sign_up)
        binding.layoutSignup.visibility = View.VISIBLE
        binding.layoutLogin.visibility = View.GONE
        binding.layoutProfileMain.visibility = View.GONE
    }

    private fun showLogin() {
        if (_binding == null) return
        binding.tvPageTitle.setText(R.string.login)
        binding.layoutSignup.visibility = View.GONE
        binding.layoutLogin.visibility = View.VISIBLE
        binding.layoutProfileMain.visibility = View.GONE
    }

    private fun toast(msg: String) {
        if (isAdded) Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}