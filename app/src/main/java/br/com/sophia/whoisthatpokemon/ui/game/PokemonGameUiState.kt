package br.com.sophia.whoisthatpokemon.ui.game

import br.com.sophia.whoisthatpokemon.data.model.PokemonResponse

data class PokemonGameUiState(
    val isLoading: Boolean = false,

    val pokemon: PokemonResponse? = null,

    val guess: String = "",

    val answered: Boolean = false,

    val isCorrect: Boolean = false,

    val errorMessage: String? = null,

    val correctAnswers: Int = 0,

    val wrongAnswers: Int = 0,

    val generation: Int = 1,

    val maxPokemon: Int = 151
)