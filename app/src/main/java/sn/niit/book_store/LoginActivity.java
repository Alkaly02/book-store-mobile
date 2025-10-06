package sn.niit.book_store;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.AuthResponse;
import sn.niit.book_store.models.LoginRequest;
import sn.niit.book_store.network.RetrofitClient;
import sn.niit.book_store.utils.JwtUtils;

public class LoginActivity extends AppCompatActivity {
    private EditText emailText, passwordText;
    private JwtUtils jwtUtils;

    @Override
    public void onCreate(Bundle savedBundle){
        super.onCreate(savedBundle);
        setContentView(R.layout.activity_login);

        jwtUtils = new JwtUtils(this);

        if(jwtUtils.isLoggedIn()){
            // Si le token existe, aller vers le main activity
            Intent mainIntent = new Intent(this, MainActivity.class);
            RetrofitClient.setToken(jwtUtils.getToken());
            startActivity(mainIntent);
            finish();
            return;
        }

        Button goToSignUp = findViewById(R.id.go_to_signup);
        goToSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        emailText = findViewById(R.id.emailLogin);
        passwordText = findViewById(R.id.passwordLogin);

        Button loginButon = findViewById(R.id.loginSubmitButton);
        loginButon.setOnClickListener(v -> {
            String email = emailText.getText().toString();
            String password = passwordText.getText().toString();

            doLogin(email, password);
        });
    }

    private void doLogin(String email, String password) {
        LoginRequest request = new LoginRequest(email, password);
        Call<ApiResponse<AuthResponse>> call = RetrofitClient.getAuthService().login(request);
        call.enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AuthResponse>> call, @NonNull Response<ApiResponse<AuthResponse>> response) {
                if(response.isSuccessful()){
                    if(response.body() != null){
                        AuthResponse user = response.body().getData();
                        jwtUtils.saveToken(user.getToken());
                        jwtUtils.saveUser(user);
                        Log.d("USER LOGGEDIN", response.body().getData().toString());
                        Log.d("success", "Body: " + response.body().getData().getFirstName());
                        Intent mainIntent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(mainIntent);

                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<AuthResponse>> call,@NonNull Throwable t) {
                Toast.makeText(LoginActivity.this, "Une erreur est survenue", Toast.LENGTH_LONG).show();
            }
        });
    }
}
