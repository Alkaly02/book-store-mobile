package sn.niit.book_store.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.Book;
import sn.niit.book_store.network.RetrofitClient;

import sn.niit.book_store.R;

public class BookDetailFragment extends Fragment {
    private static final String ARG_BOOK_ID = "book_id";

    private ImageView ivBookCover;
    private TextView tvTitle, tvAuthor, tvIsbn, tvYear, tvGenre, tvDescription, tvAddedBy;
    private Button btnDelete;
    private ProgressBar progressBar;
    private Long bookId;
    private View contentLayout;

    public static BookDetailFragment newInstance(Long bookId) {
        BookDetailFragment fragment = new BookDetailFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_BOOK_ID, bookId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            bookId = getArguments().getLong(ARG_BOOK_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_detail, container, false);

        ivBookCover = view.findViewById(R.id.ivBookCover);
        tvTitle = view.findViewById(R.id.tvTitle);
        tvAuthor = view.findViewById(R.id.tvAuthor);
        tvIsbn = view.findViewById(R.id.tvIsbn);
        tvYear = view.findViewById(R.id.tvYear);
        tvGenre = view.findViewById(R.id.tvGenre);
        tvDescription = view.findViewById(R.id.tvDescription);
        tvAddedBy = view.findViewById(R.id.tvAddedBy);
        btnDelete = view.findViewById(R.id.btnDelete);
        progressBar = view.findViewById(R.id.progressBar);
        contentLayout = view.findViewById(R.id.contentLayout);

        btnDelete.setOnClickListener(v -> showDeleteConfirmation());

        loadBookDetails();

        return view;
    }

    private void loadBookDetails() {
        progressBar.setVisibility(View.VISIBLE);
        contentLayout.setVisibility(View.GONE);

        Call<Book> call = RetrofitClient.getBookService().getBookById(bookId);
        call.enqueue(new Callback<Book>() {
            @Override
            public void onResponse(@NonNull Call<Book> call,
                                   @NonNull Response<Book> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Book book = response.body();
                    if (book != null) {
                        displayBook(book);
                        contentLayout.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(getContext(), "Livre non trouvé",
                            Toast.LENGTH_LONG).show();
                    getParentFragmentManager().popBackStack();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Book> call,
                                  @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Erreur réseau: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                Log.e("BookDetailFragment", "Erreur", t);
            }
        });
    }

    private void displayBook(Book book) {
        tvTitle.setText(book.getTitle());
        tvAuthor.setText("Par " + book.getAuthor());
        tvIsbn.setText("ISBN: " + book.getIsbn());
        tvYear.setText("Année: " + book.getYear());
        tvGenre.setText("Genre: " + book.getGenre());
        tvDescription.setText(book.getDescription());

        if (book.getAddedBy() != null) {
            tvAddedBy.setText("Ajouté par: " + book.getAddedBy().getFirstName());
        } else {
            tvAddedBy.setVisibility(View.GONE);
        }

        Glide.with(this)
                .load(book.getImageUrl())
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .into(ivBookCover);
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(getContext())
                .setTitle("Supprimer le livre")
                .setMessage("Êtes-vous sûr de vouloir supprimer ce livre ?")
                .setPositiveButton("Supprimer", (dialog, which) -> deleteBook())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteBook() {
        btnDelete.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        Call<ApiResponse<Void>> call = RetrofitClient.getBookService().deleteBook(bookId);
        call.enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                   @NonNull Response<ApiResponse<Void>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Livre supprimé avec succès",
                            Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().popBackStack();
                } else {
                    btnDelete.setEnabled(true);
                    Toast.makeText(getContext(), "Erreur lors de la suppression",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Void>> call,
                                  @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnDelete.setEnabled(true);
                Toast.makeText(getContext(), "Erreur réseau: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                Log.e("BookDetailFragment", "Erreur suppression", t);
            }
        });
    }
}
