package com.shop.campusquickshop.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.shop.campusquickshop.R
import com.shop.campusquickshop.adapters.ProductAdapter
import com.shop.campusquickshop.databinding.FragmentHomeBinding
import com.shop.campusquickshop.models.CartItem
import com.shop.campusquickshop.utils.Resource
import com.shop.campusquickshop.viewmodels.AuthViewModel
import com.shop.campusquickshop.viewmodels.CartViewModel
import com.shop.campusquickshop.viewmodels.ProductViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val productViewModel: ProductViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val cartViewModel: CartViewModel by viewModels()
    
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeViewModels()
        
        checkAdminStatus()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            onProductClick = { product ->
                val action = HomeFragmentDirections.actionHomeFragmentToProductDetailsFragment(product)
                findNavController().navigate(action)
            },
            onAddToCartClick = { product ->
                val cartItem = CartItem(
                    productId = product.id,
                    productName = product.name,
                    productPrice = product.price,
                    imageUrl = product.imageUrl,
                    quantity = 1
                )
                cartViewModel.addToCart(cartItem)
            }
        )
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
        }
    }

    private fun setupListeners() {
        binding.btnCart.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_cartFragment)
        }
        binding.fabAdmin.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_adminFragment)
        }
    }

    private fun observeViewModels() {
        productViewModel.products.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    productAdapter.submitList(resource.data)
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        cartViewModel.cartItems.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val count = resource.data?.sumOf { it.quantity } ?: 0
                if (count > 0) {
                    binding.tvCartBadge.text = count.toString()
                    binding.tvCartBadge.visibility = View.VISIBLE
                } else {
                    binding.tvCartBadge.visibility = View.GONE
                }
            }
        }

        cartViewModel.cartActionState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                Toast.makeText(requireContext(), "Added to cart", Toast.LENGTH_SHORT).show()
            } else if (resource is Resource.Error) {
                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkAdminStatus() {
        // Simple check for demo: if email contains "admin", show FAB
        val user = authViewModel.getCurrentUser()
        if (user?.email?.contains("admin") == true) {
            binding.fabAdmin.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
