package br.com.sophia.whoisthatpokemon.data.repository

import br.com.sophia.whoisthatpokemon.data.model.PokemonResponse
import br.com.sophia.whoisthatpokemon.data.remote.PokemonApi

class PokemonRepository(
    private val api: PokemonApi
) {

    suspend fun getPokemon(
        id: Int
    ): PokemonResponse {

        return api.getPokemon(id)

    }
}