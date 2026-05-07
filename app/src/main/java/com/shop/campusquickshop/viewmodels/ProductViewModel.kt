package com.shop.campusquickshop.viewmodels

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shop.campusquickshop.models.Product
import com.shop.campusquickshop.repositories.ProductRepository
import com.shop.campusquickshop.utils.Resource
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {
    private val repository = ProductRepository()

    private val _products = MutableLiveData<Resource<List<Product>>>()
    val products: LiveData<Resource<List<Product>>> = _products

    private val _uploadState = MutableLiveData<Resource<Unit>>()
    val uploadState: LiveData<Resource<Unit>> = _uploadState

    init {
        fetchProducts()
    }

    fun fetchProducts() = viewModelScope.launch {
        _products.value = Resource.Loading()
        _products.value = repository.getProducts()
    }

    fun addProduct(product: Product, imageUri: Uri) = viewModelScope.launch {
        _uploadState.value = Resource.Loading()
        _uploadState.value = repository.addProduct(product, imageUri)
    }
}
