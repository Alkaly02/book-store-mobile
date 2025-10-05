package sn.niit.book_store;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import sn.niit.book_store.fragments.BookListFragment;
import sn.niit.book_store.network.RetrofitClient;
import sn.niit.book_store.utils.JwtUtils;

public class MainActivity extends AppCompatActivity {
    private JwtUtils jwtUtils;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        jwtUtils = new JwtUtils(this);

        if (jwtUtils.isLoggedIn()) {
            RetrofitClient.setToken(jwtUtils.getToken());

            // Afficher le fragment de liste de livres
            if (savedInstanceState == null) {
                loadFragment(BookListFragment.newInstance());
            }
        } else {
            // Rediriger vers login si pas connecté
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            jwtUtils.clearToken();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}