package com.example.lactacare.di

import android.content.Context
import com.example.lactacare.BuildConfig
import com.example.lactacare.datos.network.AuthApiService
import com.example.lactacare.datos.network.ApiService // <--- IMPORTANTE: Importamos el nuevo servicio
import com.example.lactacare.datos.network.DocumentosApiService // <--- NUEVO
import com.example.lactacare.datos.network.AuthInterceptor
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: com.example.lactacare.datos.network.AuthInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        @ApplicationContext context: Context
    ): Retrofit {
        // Configurable en local.properties (BACKEND_URL); Retrofit exige la barra final
        val baseUrl = BuildConfig.BACKEND_URL.let { if (it.endsWith("/")) it else "$it/" }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Proveedor para Autenticación (Login/Registro)
    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    // --- NUEVO: Proveedor para Datos del Dashboard (Admin/Paciente) ---
    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
    // ------------------------------------------------------------------
    
    @Provides
    @Singleton
    fun provideDocumentosApiService(retrofit: Retrofit): DocumentosApiService {
        return retrofit.create(DocumentosApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGoogleSignInClient(@ApplicationContext context: Context): GoogleSignInClient {
        // Configurable en local.properties (WEB_CLIENT_ID). Sin él no se pide el ID Token
        // y el login con Google responde con un error controlado.
        val webClientId = BuildConfig.WEB_CLIENT_ID

        val builder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
        if (webClientId.isNotBlank()) {
            builder.requestIdToken(webClientId)
        }
        val gso = builder.build()

        return GoogleSignIn.getClient(context, gso)
    }
}