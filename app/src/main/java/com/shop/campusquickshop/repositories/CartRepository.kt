package com.shop.campusquickshop.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import com.shop.campusquickshop.models.CartItem
import com.shop.campusquickshop.utils.Resource
import kotlinx.coroutines.tasks.await

class CartRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    
    private fun getCartCollection() = auth.currentUser?.let {
        firestore.collection("users").document(it.uid).collection("cart")
    }

    suspend fun getCartItems(): Resource<List<CartItem>> {
        val collection = getCartCollection() ?: return Resource.Error("User not logged in")
        return try {
            val snapshot: QuerySnapshot = collection.get().await()
            val items = snapshot.toObjects(CartItem::class.java)
            Resource.Success(items)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch cart")
        }
    }

    suspend fun addToCart(cartItem: CartItem): Resource<Unit> {
        val collection = getCartCollection() ?: return Resource.Error("User not logged in")
        return try {
            collection.document(cartItem.productId).set(cartItem).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add to cart")
        }
    }

    suspend fun updateQuantity(productId: String, quantity: Int): Resource<Unit> {
        val collection = getCartCollection() ?: return Resource.Error("User not logged in")
        return try {
            if (quantity <= 0) {
                collection.document(productId).delete().await()
            } else {
                collection.document(productId).update("quantity", quantity).await()
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update quantity")
        }
    }

    suspend fun removeFromCart(productId: String): Resource<Unit> {
        val collection = getCartCollection() ?: return Resource.Error("User not logged in")
        return try {
            collection.document(productId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to remove item")
        }
    }

    suspend fun clearCart(): Resource<Unit> {
        val collection = getCartCollection() ?: return Resource.Error("User not logged in")
        return try {
            val snapshot: QuerySnapshot = collection.get().await()
            val batch = firestore.batch()
            val documents: List<DocumentSnapshot> = snapshot.documents
            for (doc in documents) {
                batch.delete(doc.reference)
            }
            batch.commit().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to clear cart")
        }
    }
}
