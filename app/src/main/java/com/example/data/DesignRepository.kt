package com.example.data

import kotlinx.coroutines.flow.Flow

class DesignRepository(private val designDao: DesignDao) {
    val allDesigns: Flow<List<DesignEntity>> = designDao.getAllDesigns()

    suspend fun getDesignById(id: Long): DesignEntity? {
        return designDao.getDesignById(id)
    }

    suspend fun insertDesign(design: DesignEntity): Long {
        return designDao.insertDesign(design)
    }

    suspend fun deleteDesign(design: DesignEntity) {
        designDao.deleteDesign(design)
    }

    suspend fun deleteDesignById(id: Long) {
        designDao.deleteDesignById(id)
    }
}
