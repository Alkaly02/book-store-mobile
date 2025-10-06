package sn.niit.book_store;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.MutableLiveData;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import sn.niit.book_store.models.ApiResponse;
import sn.niit.book_store.models.AuthResponse;
import sn.niit.book_store.models.RegisterRequest;
import sn.niit.book_store.network.RetrofitClient;
import sn.niit.book_store.utils.JwtUtils;

public class RegisterActivity extends AppCompatActivity {
    private EditText firstNameText, lastNameText, emailText, passwordText, confirmPasswordText;
    private EditText message;
    private Button registerButton;

    @Override
    public void onCreate(Bundle savedBundle){
        super.onCreate(savedBundle);
        setContentView(R.layout.activity_register);

        Button goToLogin = findViewById(R.id.go_to_login);
        goToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });


        firstNameText = findViewById(R.id.firstName);
        lastNameText = findViewById(R.id.lastName);
        emailText = findViewById(R.id.email);
        passwordText = findViewById(R.id.password);
        confirmPasswordText = findViewById(R.id.confirmPassword);


        registerButton = findViewById(R.id.registerSubmitButton);
        registerButton.setOnClickListener(v -> {
            String firstName = firstNameText.getText().toString();
            String lastName = lastNameText.getText().toString();
            String email = emailText.getText().toString();
            String password = passwordText.getText().toString();
            String confirmPassword = confirmPasswordText.getText().toString();

            // TODO: validate later

            doRegister(firstName, lastName, email, password);
        });

    }

    private void doRegister(String firstName, String lastName,String email, String password) {
        RegisterRequest request = new RegisterRequest(firstName, lastName, email, password);
        Call<ApiResponse<AuthResponse>> call = RetrofitClient.getAuthService().register(request);
        call.enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<AuthResponse>> call,@NonNull Response<ApiResponse<AuthResponse>> response) {
                if(response.isSuccessful()){
                    Log.d("success", "User created");
                    Log.d("success", "Body: " + response.body());
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<AuthResponse>> call,@NonNull Throwable t) {
                Toast.makeText(RegisterActivity.this, "Une erreur est survenue", Toast.LENGTH_LONG).show();
            }
        });
    }
}
