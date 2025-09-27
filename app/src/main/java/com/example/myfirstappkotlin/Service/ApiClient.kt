import android.util.Log
import com.example.myfirstappkotlin.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor

object ApiClient {
    val baseUrl = "http://192.168.110.196:3001"
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    private val authInterceptor = Interceptor { chain ->
        val token = SessionManager.token
        val originalRequest = chain.request()

        if (token.isNullOrEmpty()) {
            Log.w("AuthInterceptor", "Không có token, gửi request không xác thực")
            return@Interceptor chain.proceed(originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()

        val response = chain.proceed(authenticatedRequest)

        if (response.code == 401 || response.code == 403) {
            Log.e("AuthInterceptor", "Token không hợp lệ hoặc đã hết hạn (${response.code})")

        }
        response
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .build()
    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ApiService::class.java)
    }
}
