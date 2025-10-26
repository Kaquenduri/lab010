package com.example.lab10.data
import com.google.gson.annotations.SerializedName
data class PlantaModel(
    @SerializedName("id")
    var id:Int,
    @SerializedName("nombre_cientifico")
    var nombreCientifico:String,
    @SerializedName("nombre_comun")
    var nombre:String,
    @SerializedName("descripcion")
    var descripcion:String,
    @SerializedName("tipo")
    var tipo:String,
    @SerializedName("familia")
    var familia:String
)
