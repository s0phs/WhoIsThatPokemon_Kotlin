package br.com.sophia.whoisthatpokemon.data.remote

import br.com.sophia.whoisthatpokemon.data.model.PokemonResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface PokemonApi{

    @GET("pokemon/{id}")
    suspend fun getPokemon(
        @Path("id") id: Int
    ): PokemonResponse

}