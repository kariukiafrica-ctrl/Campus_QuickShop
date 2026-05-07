package com.shop.campusquickshop.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shop.campusquickshop.models.User
import com.shop.campusquickshop.repositories.AuthRepository
import com.shop.campusquickshop.utils.Resource
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _authState = MutableLiveData<Resource<User>>()
    val authState: LiveData<Resource<User>> = _authState

    fun login(email: String, pass: String) = viewModelScope.launch {
        _authState.value = Resource.Loading()
        _authState.value = repository.login(email, pass)
    }

    fun register(name: String, email: String, phone: String, pass: String) = viewModelScope.launch {
        _authState.value = Resource.Loading()
        _authState.value = repository.register(name, email, phone, pass)
    }

    fun getCurrentUser() = repository.getCurrentUser()

    fun logout() {
        repository.logout()
        _authState.value = Resource.Error("Logged out")
    }
}
