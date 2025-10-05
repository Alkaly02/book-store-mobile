package sn.niit.book_store.fragments;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import sn.niit.book_store.adapters.BookAdapter;
import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.Book;
import sn.niit.book_store.network.RetrofitClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import sn.niit.book_store.R;

import java.util.List;

public class BookListFragment extends Fragment {
    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private ProgressBar progressBar;
    private FloatingActionButton fabAddBook;

    public static BookListFragment newInstance() {
        return new BookListFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewBooks);
        progressBar = view.findViewById(R.id.progressBar);
        fabAddBook = view.findViewById(R.id.fabAddBook);

        setupRecyclerView();
        setupFab();
        loadBooks();

        return view;
    }

    private void setupRecyclerView() {
        adapter = new BookAdapter(book -> {
            // Naviguer vers BookDetailFragment
            BookDetailFragment detailFragment = BookDetailFragment.newInstance(book.getId());
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupFab() {
        fabAddBook.setOnClickListener(v -> {
            // Naviguer vers AddBookFragment
            AddBookFragment addFragment = AddBookFragment.newInstance();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, addFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void loadBooks() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        Call<List<Book>> call = RetrofitClient.getBookService().getBooks();
        call.enqueue(new Callback<List<Book>>() {
            @Override
            public void onResponse(@NonNull Call<List<Book>> call,
                                   @NonNull Response<List<Book>> response) {
                progressBar.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);

                if (response.isSuccessful() && response.body() != null) {
                    List<Book> books = response.body();
                    if (books != null) {
                        adapter.setBooks(books);
                        Log.d("BookListFragment", "Livres chargés: " + books.size());
                    }
                } else {
                    Toast.makeText(getContext(), "Erreur lors du chargement des livres",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Book>> call,
                                  @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), "Erreur réseau: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                Log.e("BookListFragment", "Erreur", t);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recharger les livres quand on revient au fragment
        loadBooks();
    }
}
