package com.example.pokedex.ui.screens

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import coil.compose.AsyncImage
import com.example.pokedex.R
import com.example.pokedex.ui.theme.PokedexTheme

class FavoriteFragment : Fragment() {

    private val viewModel: FavoriteViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return ComposeView(requireContext()).apply {

            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )

            setContent {
                PokedexTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        FavoriteScreen()
                    }
                }
            }
        }
    }

    private fun openDetails(name: String) {

        val bundle = Bundle().apply {
            putString("pokemon", name)
        }

        findNavController().navigate(
            R.id.detailFragment,
            bundle
        )
    }

    @Composable
    private fun FavoriteScreen() {

        val state by viewModel.state.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            OutlinedButton(
                onClick = {
                    findNavController().popBackStack()
                }
            ) {
                Text("Назад")
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Избранное",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            when (val current = state) {

                is ScreenState.Loading -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is ScreenState.Error -> {

                    Text(
                        text = current.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is ScreenState.Content -> {

                    if (current.data.isEmpty()) {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("В избранном пока ничего нет")
                        }

                    } else {

                        LazyColumn(
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            items(
                                current.data,
                                key = { it.pokemonId }
                            ) { pokemon ->

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            openDetails(pokemon.name)
                                        }
                                ) {

                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {

                                        Row(
                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {

                                            AsyncImage(
                                                model = pokemon.spriteUrl,
                                                contentDescription =
                                                    pokemon.name,
                                                modifier =
                                                    Modifier.size(80.dp)
                                            )

                                            Spacer(Modifier.width(16.dp))

                                            Text(
                                                text = pokemon.name
                                                    .replaceFirstChar {
                                                        it.uppercase()
                                                    },
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                viewModel.removeFavorite(
                                                    pokemon.pokemonId
                                                )
                                            },
                                            modifier =
                                                Modifier.fillMaxWidth()
                                        ) {
                                            Text("Удалить из избранного")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}