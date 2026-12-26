package com.motorent.rental.service

import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.common.exception.NotFoundException
import com.motorent.rental.config.RentalProperties
import org.springframework.stereotype.Service

/**
 * One page of the motorcycle catalog. [page] is zero-based.
 */
data class CatalogPage(
    val items: List<Motorcycle>,
    val page: Int,
    val size: Int,
    val totalItems: Int,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean,
)

/**
 * Catalog of motorcycles backed by the [RentalProvider] port. The list is
 * fetched from the CRM and paginated locally (the port has no pagination).
 */
@Service
class RentalCatalogService(
    private val rentalProvider: RentalProvider,
    private val properties: RentalProperties,
) {

    fun getPage(page: Int): CatalogPage = getPage(page, properties.pageSize)

    fun getPage(page: Int, size: Int): CatalogPage {
        require(page >= 0) { "page must be >= 0" }
        require(size > 0) { "size must be > 0" }

        val all = rentalProvider.getMotorcycles()
        val totalItems = all.size
        val totalPages = if (totalItems == 0) 0 else (totalItems - 1) / size + 1
        val from = page * size
        val to = minOf(from + size, totalItems)
        val items = if (from >= totalItems) emptyList() else all.subList(from, to)

        return CatalogPage(
            items = items,
            page = page,
            size = size,
            totalItems = totalItems,
            totalPages = totalPages,
            hasNext = page + 1 < totalPages,
            hasPrevious = page > 0,
        )
    }

    /**
     * Returns the motorcycle card by id, or throws [NotFoundException] when the
     * motorcycle has been removed or hidden in the CRM.
     */
    fun getMotorcycle(id: String): Motorcycle =
        rentalProvider.getMotorcycle(id) ?: throw NotFoundException("Мотоцикл недоступен")
}
