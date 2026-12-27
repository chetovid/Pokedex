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

class ListFragment : Fragment() {

    private val viewModel: ListViewModel by viewModels()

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
                        PokemonListScreen()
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
    private fun PokemonListScreen() {

        val state by viewModel.state.collectAsState()
        val searchState by viewModel.searchState.collectAsState()

        var query by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                text = "Покедекс",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Имя покемона") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = {
                        viewModel.searchPokemon(query)
                    },
                    enabled = query.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Найти")
                }

                OutlinedButton(
                    onClick = {
                        query = ""
                        viewModel.clearSearch()
                    }
                ) {
                    Text("Сброс")
                }
            }

            Button(
                onClick = {
                    findNavController().navigate(
                        R.id.favoriteFragment
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Избранное")
            }

            Spacer(Modifier.height(12.dp))

            when (val search = searchState) {

                is ScreenState.Loading -> {
                    CircularProgressIndicator()
                }

                is ScreenState.Error -> {
                    Text(
                        text = search.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is ScreenState.Content -> {
                    PokemonCard(
                        name = search.data.name,
                        imageUrl = search.data.spriteUrl,
                        onClick = {
                            openDetails(search.data.name)
                        }
                    )
                }

                null -> {

                    when (val current = state) {

                        is ScreenState.Loading -> {
                            CircularProgressIndicator()
                        }

                        is ScreenState.Error -> {

                            Text(current.message)

                            Button(
                                onClick = {
                                    viewModel.loadNextPage()
                                }
                            ) {
                                Text("Повторить")
                            }
                        }

                        is ScreenState.Content -> {

                            LazyColumn(
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {

                                items(
                                    current.data,
                                    key = { it.name }
                                ) { pokemon ->

                                    val id = pokemon.url
                                        .trimEnd('/')
                                        .substringAfterLast('/')

                                    val imageUrl =
                                        "https://raw.githubusercontent.com/" +
                                                "PokeAPI/sprites/master/sprites/" +
                                                "pokemon/$id.png"

                                    PokemonCard(
                                        name = pokemon.name,
                                        imageUrl = imageUrl,
                                        onClick = {
                                            openDetails(pokemon.name)
                                        }
                                    )
                                }

                                item {

                                    Button(
                                        onClick = {
                                            viewModel.loadNextPage()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Загрузить ещё")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun PokemonCard(
        name: String,
        imageUrl: String?,
        onClick: () -> Unit
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
        ) {

            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                AsyncImage(
                    model = imageUrl,
                    contentDescription = name,
                    modifier = Modifier.size(80.dp)
                )

                Spacer(Modifier.width(16.dp))

                Text(
                    text = name.replaceFirstChar {
                        it.uppercase()
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}