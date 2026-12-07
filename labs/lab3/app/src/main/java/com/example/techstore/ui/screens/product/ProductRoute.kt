package com.example.techstore.ui.screens.product

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ProductRoute(
    onBack: () -> Unit,
    viewModel: ProductViewModel = viewModel()
) {
    ProductScreen(
        product = viewModel.product,
        quantity = viewModel.quantity,
        totalPrice = viewModel.totalPrice,
        isFavorite = viewModel.isFavorite,
        onIncrease = viewModel::increaseQuantity,
        onDecrease = viewModel::decreaseQuantity,
        onFavoriteClick = viewModel::toggleFavorite,
        onBack = onBack
    )
}
