package com.example.applibre.network

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

// De toda la respuesta de Cloudinary solo nos interesa la dirección segura de la imagen
data class CloudinaryRespuesta(@SerializedName("secure_url") val url: String)

interface CloudinaryApi {
    @Multipart   // petición con archivo adjunto
    @POST("v1_1/{cloud}/image/upload")
    suspend fun subirImagen(
        @Path("cloud") cloud: String,
        @Part archivo: MultipartBody.Part,
        @Part("upload_preset") preset: RequestBody
    ): CloudinaryRespuesta
}

object CloudinaryClient {
    // Datos públicos de Cloudinary. NO es el API Secret, que nunca va en la app.
    const val CLOUD_NAME = "r3czengj"
    const val PRESET = "applibre_preset"

    val api: CloudinaryApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.cloudinary.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CloudinaryApi::class.java)
    }
}