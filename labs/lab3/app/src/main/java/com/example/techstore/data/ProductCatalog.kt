package com.example.techstore.data

import com.example.techstore.model.Product

object ProductCatalog {
    val products: List<Product> = listOf(
        Product(
            id = 1,
            name = "Ноутбук",
            price = 50000,
            description = "Лёгкий рабочий ноутбук с экраном 15.6 дюйма и SSD 512 ГБ."
        ),
        Product(
            id = 2,
            name = "Смартфон",
            price = 30000,
            description = "Смартфон с OLED-экраном 6.5 дюйма, 128 ГБ памяти и быстрой зарядкой."
        ),
        Product(
            id = 3,
            name = "Наушники",
            price = 5000,
            description = "Беспроводные наушники с шумоподавлением и автономностью до 30 часов."
        )
    )

    fun findById(id: Int): Product? = products.find { it.id == id }
}
