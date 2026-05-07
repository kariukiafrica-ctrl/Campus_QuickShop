package com.shop.campusquickshop.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CartItem(
    val productId: String = "",
    val productName: String = "",
    val productPrice: Double = 0.0,
    val imageUrl: String = "",
    var quantity: Int = 1
) : Parcelable
