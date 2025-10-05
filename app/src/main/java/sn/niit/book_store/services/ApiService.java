package sn.niit.book_store.services;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.Book;

public interface ApiService {
    @GET("books")
    Call<ApiResponse<List<Book>>> getAllBooks();

    @POST("books")
    Call<ApiResponse<Book>> addBook(@Body Book book);
}
