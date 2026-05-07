package com.shop.campusquickshop.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.shop.campusquickshop.R
import com.shop.campusquickshop.databinding.FragmentCheckoutBinding
import com.shop.campusquickshop.models.Order
import com.shop.campusquickshop.utils.Resource
import com.shop.campusquickshop.viewmodels.AuthViewModel
import com.shop.campusquickshop.viewmodels.CartViewModel
import com.shop.campusquickshop.viewmodels.OrderViewModel

class CheckoutFragment : Fragment() {

    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!

    private val cartViewModel: CartViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        calculateTotal()
        setupListeners()
        observeViewModels()
    }

    private fun calculateTotal() {
        cartViewModel.cartItems.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val items = resource.data ?: emptyList()
                val total = items.sumOf { it.productPrice * it.quantity }
                binding.tvTotalPrice.text = "$${String.format("%.2f", total)}"
            }
        }
    }

    private fun setupListeners() {
        binding.btnConfirmOrder.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val location = binding.etLocation.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || location.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = authViewModel.getCurrentUser()
            val cartItems = (cartViewModel.cartItems.value as? Resource.Success)?.data ?: emptyList()
            val total = cartItems.sumOf { it.productPrice * it.quantity }

            if (user != null && cartItems.isNotEmpty()) {
                val order = Order(
                    userId = user.uid,
                    customerName = name,
                    phone = phone,
                    location = location,
                    items = cartItems,
                    totalPrice = total
                )
                orderViewModel.placeOrder(order)
            }
        }
    }

    private fun observeViewModels() {
        orderViewModel.orderState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnConfirmOrder.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Order placed successfully!", Toast.LENGTH_LONG).show()
                    cartViewModel.clearCart()
                    findNavController().navigate(R.id.action_checkoutFragment_to_homeFragment)
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnConfirmOrder.isEnabled = true
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
