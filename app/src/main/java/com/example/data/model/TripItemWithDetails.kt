package com.example.data.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.data.entity.CategoryEntity
import com.example.data.entity.ItemEntity
import com.example.data.entity.TripItemEntity

data class ItemWithCategory(
    @Embedded val item: ItemEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity
)

data class TripItemWithDetails(
    @Embedded val tripItem: TripItemEntity,
    @Relation(
        entity = ItemEntity::class,
        parentColumn = "itemId",
        entityColumn = "id"
    )
    val itemWithCategory: ItemWithCategory
) {
    val item: ItemEntity get() = itemWithCategory.item
    val category: CategoryEntity get() = itemWithCategory.category
    val totalPrice: Double get() = tripItem.actualPricePaid * tripItem.quantity
}

