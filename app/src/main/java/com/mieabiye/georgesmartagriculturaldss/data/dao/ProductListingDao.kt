package com.mieabiye.georgesmartagriculturaldss.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mieabiye.georgesmartagriculturaldss.data.entity.ProductListing

@Dao
interface ProductListingDao {

    @Insert
    suspend fun insertListing(listing: ProductListing): Long

    @Update
    suspend fun updateListing(listing: ProductListing)

    @Delete
    suspend fun deleteListing(listing: ProductListing)

    @Query("SELECT * FROM product_listings ORDER BY createdAt DESC")
    suspend fun getAllListings(): List<ProductListing>

    @Query("SELECT * FROM product_listings WHERE category = :category ORDER BY createdAt DESC")
    suspend fun getListingsByCategory(category: String): List<ProductListing>

    @Query("SELECT * FROM product_listings WHERE listingId = :listingId")
    suspend fun getListingById(listingId: Int): ProductListing?
}