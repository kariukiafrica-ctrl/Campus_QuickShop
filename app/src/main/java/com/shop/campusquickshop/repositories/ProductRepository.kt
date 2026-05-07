package com.shop.campusquickshop.repositories

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.shop.campusquickshop.models.Product
import com.shop.campusquickshop.utils.Resource
import kotlinx.coroutines.tasks.await

class ProductRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val productsCollection = firestore.collection("products")

    suspend fun getProducts(): Resource<List<Product>> {
        return try {
            val snapshot = productsCollection.get().await()
            val products = snapshot.toObjects(Product::class.java)
            Resource.Success(products)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }

    suspend fun addProduct(product: Product, imageUri: Uri): Resource<Unit> {
        return try {
            val fileName = "products/${System.currentTimeMillis()}.jpg"
            val storageRef = storage.reference.child(fileName)
            storageRef.putFile(imageUri).await()
            val imageUrl = storageRef.downloadUrl.await().toString()
            
            val newProduct = product.copy(imageUrl = imageUrl)
            val docRef = productsCollection.document()
            val productWithId = newProduct.copy(id = docRef.id)
            docRef.set(productWithId).await()
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add product")
        }
    }
}
