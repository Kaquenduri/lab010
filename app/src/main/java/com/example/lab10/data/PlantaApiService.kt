package com.example.lab10.data
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PlantaApiService {
    @GET("cultivos/plantas/")
    suspend fun selectPlantas():ArrayList<PlantaModel>

    @GET("cultivos/plantas/{id}/")
    suspend fun selectPlantas(@Path("id") id: String?): Response<PlantaModel>

    @Headers("Content-Type: application/json")
    @POST("cultivos/plantas/")
    suspend fun insertPlantas(@Body planta: PlantaModel): Response<PlantaModel>

    @PUT("cultivos/plantas/{id}/")
    suspend fun updatePlantas(@Path("id") id:String, @Body planta: PlantaModel): Response<PlantaModel>

    @DELETE("cultivos/plantas/{id}/")
    suspend fun deletePlantas(@Path("id") id:String): Response<PlantaModel>
}