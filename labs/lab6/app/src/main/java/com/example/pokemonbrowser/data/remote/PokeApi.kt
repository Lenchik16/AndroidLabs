package com.example.pokemonbrowser.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApi {
    @GET("type")
    suspend fun getTypes(@Query("limit") limit: Int = 100): TypeListResponseDto

    @GET("type/{name}/")
    suspend fun getTypeDetail(@Path("name") name: String): TypeDetailResponseDto

    @GET("pokemon/{idOrName}/")
    suspend fun getPokemonDetail(@Path("idOrName") idOrName: String): PokemonDetailResponseDto
}
