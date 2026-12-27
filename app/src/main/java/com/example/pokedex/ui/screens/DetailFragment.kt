package com.example.pokedex.ui.screens

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.pokedex.model.PokemonStatDto
import com.example.pokedex.ui.theme.PokedexTheme
import com.google.gson.Gson

class DetailFragment : Fragment() {

    private val viewModel: DetailViewModel by viewModels()

    private val pokemonName: String
        get() = arguments?.getString("pokemon").orEmpty()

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
                        DetailScreen()
                    }
                }
            }
        }
    }

    @Composable
    private fun DetailScreen() {

        val state by viewModel.state.collectAsState()
        val isFavorite by viewModel.isFavorite.collectAsState()

        LaunchedEffect(pokemonName) {
            viewModel.loadPokemon(pokemonName)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedButton(
                onClick = {
                    findNavController().popBackStack()
                },
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text("Назад")
            }

            Spacer(Modifier.height(16.dp))

            when (val current = state) {

                is ScreenState.Loading -> {
                    CircularProgressIndicator()
                }

                is ScreenState.Error -> {

                    Text(
                        text = current.message,
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(
                        onClick = {
                            viewModel.loadPokemon(pokemonName)
                        }
                    ) {
                        Text("Повторить")
                    }
                }

                is ScreenState.Content -> {

                    val pokemon = current.data

                    val stats = remember(pokemon.statsJson) {
                        Gson().fromJson(
                            pokemon.statsJson,
                            Array<PokemonStatDto>::class.java
                        ).toList()
                    }

                    AsyncImage(
                        model = pokemon.spriteUrl,
                        contentDescription = pokemon.name,
                        modifier = Modifier.size(200.dp)
                    )

                    Text(
                        text = pokemon.name.replaceFirstChar {
                            it.uppercase()
                        },
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text("Номер: ${pokemon.id}")
                            Text("Тип: ${pokemon.types}")
                            Text("Рост: ${pokemon.height / 10.0} м")
                            Text("Вес: ${pokemon.weight / 10.0} кг")
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Характеристики",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(Modifier.height(8.dp))

                    stats.forEach { stat ->

                        Text(
                            text = "${stat.stat.name}: ${stat.baseStat}",
                            modifier = Modifier.fillMaxWidth()
                        )

                        LinearProgressIndicator(
                            progress = {
                                (stat.baseStat / 255f)
                                    .coerceIn(0f, 1f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.toggleFavorite()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isFavorite)
                                "Удалить из избранного"
                            else
                                "Добавить в избранное"
                        )
                    }
                }
            }
        }
    }
}