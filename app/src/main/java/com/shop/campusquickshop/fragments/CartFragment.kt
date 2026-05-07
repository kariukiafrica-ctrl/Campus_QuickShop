package com.shop.campusquickshop.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.shop.campusquickshop.R
import com.shop.campusquickshop.adapters.CartAdapter
import com.shop.campusquickshop.databinding.FragmentCartBinding
import com.shop.campusquickshop.utils.Resource
import com.shop.campusquickshop.viewmodels.CartViewModel

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels()
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onIncreaseClick = { item ->
                viewModel.updateQuantity(item.productId, item.quantity + 1)
            },
            onDecreaseClick = { item ->
                viewModel.updateQuantity(item.productId, item.quantity - 1)
            },
            onRemoveClick = { item ->
                viewModel.removeFromCart(item.productId)
            }
        )
        binding.rvCart.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cartAdapter
        }
    }

    private fun setupListeners() {
        binding.btnCheckout.setOnClickListener {
            findNavController().navigate(R.id.action_cartFragment_to_checkoutFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.cartItems.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    val items = resource.data ?: emptyList()
                    cartAdapter.submitList(items)
                    
                    if (items.isEmpty()) {
                        binding.tvEmptyCart.visibility = View.VISIBLE
                        binding.cardTotal.visibility = View.GONE
                    } else {
                        binding.tvEmptyCart.visibility = View.GONE
                        binding.cardTotal.visibility = View.VISIBLE
                        val total = items.sumOf { it.productPrice * it.quantity }
                        binding.tvTotalPrice.text = "$${String.format("%.2f", total)}"
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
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
