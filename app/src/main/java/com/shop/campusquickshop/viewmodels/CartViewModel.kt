package com.shop.campusquickshop.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shop.campusquickshop.models.CartItem
import com.shop.campusquickshop.repositories.CartRepository
import com.shop.campusquickshop.utils.Resource
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    private val repository = CartRepository()

    private val _cartItems = MutableLiveData<Resource<List<CartItem>>>()
    val cartItems: LiveData<Resource<List<CartItem>>> = _cartItems

    private val _cartActionState = MutableLiveData<Resource<Unit>>()
    val cartActionState: LiveData<Resource<Unit>> = _cartActionState

    init {
        fetchCartItems()
    }

    fun fetchCartItems() = viewModelScope.launch {
        _cartItems.value = Resource.Loading()
        _cartItems.value = repository.getCartItems()
    }

    fun addToCart(cartItem: CartItem) = viewModelScope.launch {
        _cartActionState.value = Resource.Loading()
        val result = repository.addToCart(cartItem)
        _cartActionState.value = result
        if (result is Resource.Success) fetchCartItems()
    }

    fun updateQuantity(productId: String, quantity: Int) = viewModelScope.launch {
        _cartActionState.value = Resource.Loading()
        val result = repository.updateQuantity(productId, quantity)
        _cartActionState.value = result
        if (result is Resource.Success) fetchCartItems()
    }

    fun removeFromCart(productId: String) = viewModelScope.launch {
        _cartActionState.value = Resource.Loading()
        val result = repository.removeFromCart(productId)
        _cartActionState.value = result
        if (result is Resource.Success) fetchCartItems()
    }

    fun clearCart() = viewModelScope.launch {
        _cartActionState.value = Resource.Loading()
        val result = repository.clearCart()
        _cartActionState.value = result
        if (result is Resource.Success) fetchCartItems()
    }
}
