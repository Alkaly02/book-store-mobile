package sn.niit.book_store.network;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import sn.niit.book_store.services.ApiService;
import sn.niit.book_store.services.AuthService;
import sn.niit.book_store.services.BookService;

public class RetrofitClient {
    private static final String BASE_URL = "http://10.0.2.2:8080/api/v1/";
    private static Retrofit retrofit = null;
    private static String token = null;

    public static void setToken(String newToken) {
        token = newToken;
        retrofit = null;
    }

    public static String getToken() {
        return token;
    }

    private static OkHttpClient getOkHttpClient(){
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .addInterceptor(new Interceptor() {
                    @NonNull
                    @Override
                    public Response intercept(@NonNull Chain chain) throws IOException {
                        Request.Builder requestBuilder = chain.request().newBuilder();
                        if(token!=null){
                        requestBuilder.addHeader("Authorization", "Bearer "+token);
                        }
                        return chain.proceed(requestBuilder.build());
                    }
                })
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS);

        return builder.build();
    }

    private static Retrofit getRetrofitInstance(){
        if(retrofit == null){
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static AuthService getAuthService(){
        return getRetrofitInstance().create(AuthService.class);
    }

    public static BookService getBookService() {
        return getRetrofitInstance().create(BookService.class);
    }
}
