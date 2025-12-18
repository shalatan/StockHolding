package com.shalatan.shashanktask.ui.home.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shalatan.shashanktask.ui.theme.ShashankTaskTheme

@Composable
fun HomeRoot(
    viewModel: HomeViewModel = viewModel(), modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeScreen(
        state = state, onAction = viewModel::onAction, modifier = modifier
    )
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    state: HomeContract.State,
    onAction: (HomeContract.Action) -> Unit,
) {

}

@Preview
@Composable
private fun Preview() {
    ShashankTaskTheme {
        HomeScreen(
            state = HomeContract.State(), onAction = {})
    }
}