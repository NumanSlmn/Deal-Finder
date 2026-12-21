package com.example.dealfinder;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.dealfinder.databinding.ActivityMainBinding;
import com.example.dealfinder.util.Constants;
import com.google.android.material.snackbar.Snackbar;

import java.util.HashSet;
import java.util.Set;

/**
 * Tek Activity + Fragment mimarisini, Bottom Navigation ve Navigation Component
 * entegrasyonunu yöneten ana Activity sınıfı.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    /** Android 13+ (API 33+) bildirim izni isteme başlatıcısı. */
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (!isGranted && binding != null) {
                    Snackbar.make(
                            binding.getRoot(),
                            R.string.permission_notification_rationale,
                            Snackbar.LENGTH_LONG
                    ).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.topAppBar);
        setupNavigation();
        requestNotificationPermissionIfNeeded();
        handleNotificationIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleNotificationIntent(intent);
    }

    private void setupNavigation() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) {
            return;
        }
        navController = navHostFragment.getNavController();

        // Alt gezinme çubuğundaki 5 üst seviye ekranı tanımla
        Set<Integer> topLevelDestinations = new HashSet<>();
        topLevelDestinations.add(R.id.homeFragment);
        topLevelDestinations.add(R.id.searchFragment);
        topLevelDestinations.add(R.id.watchlistFragment);
        topLevelDestinations.add(R.id.historyFragment);
        topLevelDestinations.add(R.id.assistantFragment);

        appBarConfiguration = new AppBarConfiguration.Builder(topLevelDestinations).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        // Detay ekranında alt gezinme çubuğunu gizle
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.detailFragment
                    || destination.getId() == R.id.freeGameDetailFragment) {
                binding.bottomNavigation.setVisibility(View.GONE);
            } else {
                binding.bottomNavigation.setVisibility(View.VISIBLE);
            }
        });
    }

    /**
     * Bildirime tıklanarak uygulama açıldıysa ilgili oyunun detay ekranına yönlendirir.
     */
    private void handleNotificationIntent(Intent intent) {
        if (intent == null || navController == null) {
            return;
        }
        String gameId = intent.getStringExtra(Constants.ARG_GAME_ID);
        if (gameId != null && !gameId.isEmpty()) {
            Bundle args = new Bundle();
            args.putString(Constants.ARG_GAME_ID, gameId);
            args.putString(Constants.ARG_GAME_TITLE, intent.getStringExtra(Constants.ARG_GAME_TITLE));
            args.putString(Constants.ARG_GAME_THUMB, intent.getStringExtra(Constants.ARG_GAME_THUMB));
            args.putString(Constants.ARG_DEAL_ID, intent.getStringExtra(Constants.ARG_DEAL_ID));

            // Aynı ekstra ile tekrar açılmasını önlemek için temizle
            intent.removeExtra(Constants.ARG_GAME_ID);
            navController.navigate(R.id.detailFragment, args);
        }
    }

    /**
     * Android 13 (API 33) ve üzeri cihazlarda POST_NOTIFICATIONS iznini çalışma zamanında ister.
     */
    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            int permissionState = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            );
            if (permissionState != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && NavigationUI.navigateUp(navController, appBarConfiguration))
                || super.onSupportNavigateUp();
    }
}
