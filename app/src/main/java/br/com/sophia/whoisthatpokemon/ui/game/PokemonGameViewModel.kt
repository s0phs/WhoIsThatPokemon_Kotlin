package br.com.sophia.whoisthatpokemon.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.sophia.whoisthatpokemon.data.remote.RetrofitInstance
import br.com.sophia.whoisthatpokemon.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonGameViewModel : ViewModel() {

    private val repository = PokemonRepository(RetrofitInstance.api)

    private val _uiState = MutableStateFlow(PokemonGameUiState())

    val uiState: StateFlow<PokemonGameUiState> = _uiState.asStateFlow()

    init {
        loadRandomPokemon()
    }

    fun loadRandomPokemon() {

        viewModelScope.launch {

            _uiState.update {
                PokemonGameUiState(
                    isLoading = true,
                    correctAnswers = it.correctAnswers,
                    wrongAnswers = it.wrongAnswers,
                    maxPokemon = it.maxPokemon,
                    generation = it.generation
                )
            }

            try {

                val pokemonId = (1.._uiState.value.maxPokemon).random()

                val pokemon = repository.getPokemon(pokemonId)

                _uiState.update {
                    PokemonGameUiState(
                        pokemon = pokemon,
                        correctAnswers = it.correctAnswers,
                        wrongAnswers = it.wrongAnswers,
                        maxPokemon = it.maxPokemon,
                        generation = it.generation
                    )
                }

            } catch (
                exception: Exception
            ) {

                _uiState.update {
                    PokemonGameUiState(
                        errorMessage =
                            "Não foi possível carregar o Pokémon."
                    )
                }
            }
        }
    }

    fun onGuessChange(
        value: String
    ){
        _uiState.update {
            it.copy(
                guess = value
            )
        }
    }

    fun checkAnswer(){

        val pokemon = _uiState.value.pokemon ?: return

        val answer = _uiState.value.guess.trim().lowercase()

        val correct = answer == pokemon.name.lowercase()

        _uiState.update {
            it.copy(
                answered = true,
                isCorrect = correct,
                correctAnswers = if (correct) {
                    it.correctAnswers + 1
                } else {
                    it.correctAnswers
                },

                wrongAnswers = if (!correct) {
                    it.wrongAnswers + 1
                } else {
                    it.wrongAnswers
                }
            )
        }
    }

    fun nextPokemon(){
        loadRandomPokemon()
    }

    fun setGeneration(generation: Int) {

        val maxPokemonId = when (generation) {
            1 -> 151
            2 -> 251
            3 -> 386
            4 -> 493
            5 -> 649
            6 -> 721
            7 -> 809
            8 -> 905
            9 -> 1025
            else -> 151
        }

        _uiState.update {
            it.copy(
                generation = generation,
                maxPokemon = maxPokemonId
            )
        }
    }
}
