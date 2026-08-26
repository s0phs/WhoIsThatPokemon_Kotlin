package br.com.sophia.whoisthatpokemon.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage


@Composable
fun PokemonGameScreen(viewModel: PokemonGameViewModel = viewModel()) {

    val uiState by viewModel.uiState.collectAsState()

    Scaffold { paddingValues ->
        Column( modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Center
        ) {

            GenerationSelector(
                selectedGeneration = uiState.generation,
                onGenerationSelected = viewModel::setGeneration
            )

            Row (horizontalArrangement = Arrangement.spacedBy(16.dp)){
                Text(
                    text = "Acertos: ${uiState.correctAnswers}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )

                Text(
                    text = "Erros: ${uiState.wrongAnswers}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF941313)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Quem é esse Pokémon?",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            when {

                uiState.isLoading -> {
                    CircularProgressIndicator()
                }

                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.nextPokemon()
                        }
                    ){
                        Text(
                            "Tentar novamente"
                        )
                    }
                }

                uiState.pokemon != null -> {

                    PokemonGameContent(
                        uiState = uiState,
                        onGuessChange = viewModel::onGuessChange,
                        onCheckAnswer = viewModel::checkAnswer,
                        onNextPokemon = viewModel::nextPokemon
                    )
                }
            }
        }
    }
}

@Composable
private fun PokemonGameContent (
    uiState: PokemonGameUiState,
    onGuessChange: (String) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextPokemon: () -> Unit
) {

    val pokemon = uiState.pokemon ?: return

    val colorFilter = if (uiState.answered) {
        null
    } else {
        ColorFilter.tint(
            MaterialTheme.colorScheme.onSurface
        )
    }

    AsyncImage(
        model = pokemon.sprites.other.officialArtwork.frontDefault,
        contentDescription = "Imagem do Pokémon",
        modifier = Modifier.size(240.dp),
        colorFilter = colorFilter
    )

    Spacer(modifier = Modifier.height(32.dp))

    if (!uiState.answered) {

        Text(
            text = "Primeira letra: ${pokemon.name.first().uppercase()}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.guess,
            onValueChange = onGuessChange,
            label = {
                Text("Nome do Pokémon")
            },

            singleLine = true,
            keyboardOptions =
                KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
            keyboardActions =
                KeyboardActions(
                    onDone = {

                        if (
                            uiState.guess
                                .isNotBlank()
                        ) {

                            onCheckAnswer()

                        }
                    }
                ),
            modifier = Modifier.fillMaxWidth()
        )


        Spacer(modifier = Modifier.height(16.dp))

        Row (horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onCheckAnswer,
                enabled = uiState.guess.isNotBlank()
            ) {
                Text("Adivinhar")
            }

            Button(
                onClick = onNextPokemon,
            ) {
                Text("Pular")
            }

        }
    }else {

        if (uiState.isCorrect) {
            Text(
                text = "Você acertou!",
                color = Color(0xFF2E7D32),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

        }else {

            Text(
                text = "Você errou!",
                color = MaterialTheme.colorScheme.error,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

        }
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "#${pokemon.id.toString().padStart(3, '0')} ${
                pokemon.name.replaceFirstChar { it.uppercase() }
            }",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onNextPokemon) {
            Text("Próximo Pokémon")
        }
    }
}

@Composable
private fun GenerationSelector(
    selectedGeneration: Int,
    onGenerationSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val generations = listOf(
        1 to 151,
        2 to 251,
        3 to 386,
        4 to 493,
        5 to 649,
        6 to 721,
        7 to 809,
        8 to 905,
        9 to 1025
    )

    Box {
        OutlinedButton(
            onClick = { expanded = true }
        ) {
            Text("Geração $selectedGeneration")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            generations.forEach { (generation, maxPokemon) ->

                DropdownMenuItem(
                    text = {
                        Text(
                            "$generation geração — $maxPokemon Pokémon"
                        )
                    },
                    onClick = {
                        onGenerationSelected(generation)
                        expanded = false
                    }
                )
            }
        }
    }
}
