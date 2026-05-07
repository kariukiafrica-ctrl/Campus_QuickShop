package com.shop.campusquickshop.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.shop.campusquickshop.databinding.FragmentProductDetailsBinding
import com.shop.campusquickshop.models.CartItem
import com.shop.campusquickshop.utils.Resource
import com.shop.campusquickshop.viewmodels.CartViewModel

class ProductDetailsFragment : Fragment() {

    private var _binding: FragmentProductDetailsBinding? = null
    private val binding get() = _binding!!

    private val args: ProductDetailsFragmentArgs by navArgs()
    private val cartViewModel: CartViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val product = args.product

        binding.apply {
            tvProductName.text = product.name
            tvProductPrice.text = "$${String.format("%.2f", product.price)}"
            tvProductDescription.text = product.description

            Glide.with(requireContext())
                .load(product.imageUrl)
                .into(ivProduct)

            btnBack.setOnClickListener {
                findNavController().navigateUp()
            }

            btnAddToCart.setOnClickListener {
                val cartItem = CartItem(
                    productId = product.id,
                    productName = product.name,
                    productPrice = product.price,
                    imageUrl = product.imageUrl,
                    quantity = 1
                )
                cartViewModel.addToCart(cartItem)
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
