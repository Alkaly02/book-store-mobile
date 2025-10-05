package sn.niit.book_store.services;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.Book;
import sn.niit.book_store.models.CreateBookRequest;

public interface BookService {
    @GET("books")
    Call<List<Book>> getBooks();

    @GET("books/{id}")
    Call<Book> getBookById(@Path("id") Long id);

    @POST("books")
    Call<ApiResponse<Book>> createBook(@Body CreateBookRequest book);

    @PUT("books/{id}")
    Call<ApiResponse<Book>> updateBook(@Path("id") Long id, @Body CreateBookRequest book);

    @DELETE("books/{id}")
    Call<ApiResponse<Void>> deleteBook(@Path("id") Long id);
}
