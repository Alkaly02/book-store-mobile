package sn.niit.book_store.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.Book;
import sn.niit.book_store.models.CreateBookRequest;
import sn.niit.book_store.network.RetrofitClient;

import sn.niit.book_store.R;

public class AddBookFragment extends Fragment {

    private EditText etTitle, etAuthor, etIsbn, etYear, etGenre, etDescription, etImageUrl;
    private Button btnSave, btnCancel;
    private ProgressBar progressBar;

    public static AddBookFragment newInstance() {
        return new AddBookFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_book, container, false);

        etTitle = view.findViewById(R.id.etTitle);
        etAuthor = view.findViewById(R.id.etAuthor);
        etIsbn = view.findViewById(R.id.etIsbn);
        etYear = view.findViewById(R.id.etYear);
        etGenre = view.findViewById(R.id.etGenre);
        etDescription = view.findViewById(R.id.etDescription);
        etImageUrl = view.findViewById(R.id.etImageUrl);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
        progressBar = view.findViewById(R.id.progressBar);

        btnSave.setOnClickListener(v -> saveBook());
        btnCancel.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        return view;
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String isbn = etIsbn.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();
        String genre = etGenre.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        // Validation
        if (title.isEmpty()) {
            etTitle.setError("Titre requis");
            etTitle.requestFocus();
            return;
        }

        if (author.isEmpty()) {
            etAuthor.setError("Auteur requis");
            etAuthor.requestFocus();
            return;
        }

        if (isbn.isEmpty()) {
            etIsbn.setError("ISBN requis");
            etIsbn.requestFocus();
            return;
        }

        if (yearStr.isEmpty()) {
            etYear.setError("Année requise");
            etYear.requestFocus();
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
            if (year < 1000 || year > 2100) {
                etYear.setError("Année invalide");
                etYear.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etYear.setError("Année invalide");
            etYear.requestFocus();
            return;
        }

        // Créer la requête
        CreateBookRequest request = new CreateBookRequest(
                title, author, isbn, year, genre, description, imageUrl
        );

        // Désactiver le bouton et afficher le loader
        btnSave.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        // Appel API
        Call<ApiResponse<Book>> call = RetrofitClient.getBookService().createBook(request);
        call.enqueue(new Callback<ApiResponse<Book>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Book>> call,
                                   @NonNull Response<ApiResponse<Book>> response) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), "Livre ajouté avec succès",
                            Toast.LENGTH_SHORT).show();
                    Log.d("AddBookFragment", "Livre créé: " + response.body().getData().getTitle());
                    getParentFragmentManager().popBackStack();
                } else {
                    Toast.makeText(getContext(), "Erreur lors de l'ajout du livre",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Book>> call,
                                  @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(getContext(), "Erreur réseau: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                Log.e("AddBookFragment", "Erreur", t);
            }
        });
    }
}