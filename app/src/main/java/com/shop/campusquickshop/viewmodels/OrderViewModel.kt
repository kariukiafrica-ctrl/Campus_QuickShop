package com.shop.campusquickshop.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shop.campusquickshop.models.Order
import com.shop.campusquickshop.repositories.OrderRepository
import com.shop.campusquickshop.utils.Resource
import kotlinx.coroutines.launch

class OrderViewModel : ViewModel() {
    private val repository = OrderRepository()

    private val _orderState = MutableLiveData<Resource<String>>()
    val orderState: LiveData<Resource<String>> = _orderState

    private val _userOrders = MutableLiveData<Resource<List<Order>>>()
    val userOrders: LiveData<Resource<List<Order>>> = _userOrders

    fun placeOrder(order: Order) = viewModelScope.launch {
        _orderState.value = Resource.Loading()
        _orderState.value = repository.placeOrder(order)
    }

    fun fetchUserOrders(userId: String) = viewModelScope.launch {
        _userOrders.value = Resource.Loading()
        _userOrders.value = repository.getUserOrders(userId)
    }
}
