package com.shop.campusquickshop.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.shop.campusquickshop.models.Order
import com.shop.campusquickshop.utils.Resource
import kotlinx.coroutines.tasks.await

class OrderRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val ordersCollection = firestore.collection("orders")

    suspend fun placeOrder(order: Order): Resource<String> {
        return try {
            val docRef = ordersCollection.document()
            val orderWithId = order.copy(id = docRef.id)
            docRef.set(orderWithId).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to place order")
        }
    }

    suspend fun getUserOrders(userId: String): Resource<List<Order>> {
        return try {
            val snapshot = ordersCollection.whereEqualTo("userId", userId).get().await()
            val orders = snapshot.toObjects(Order::class.java)
            Resource.Success(orders)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch orders")
        }
    }
}
