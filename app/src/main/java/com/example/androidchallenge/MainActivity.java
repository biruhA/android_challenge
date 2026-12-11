package com.example.androidchallenge;

import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.androidchallenge.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        viewModel = new ViewModelProvider(this, MainViewModel.FACTORY).get(MainViewModel.class);
        viewModel.getState().observe(this, state -> {
            binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            binding.btn.setEnabled(!state.isLoading());
            binding.infoTxt.setText(state.getGreeting());
            binding.errorTxt.setVisibility(state.hasError() ? View.VISIBLE : View.GONE);
            if (state.hasError()) {
                binding.errorTxt.setText(state.getError());
            }
        });
        binding.btn.setOnClickListener(v -> sayHello());
    }

    private void sayHello() {
        viewModel.sayHello(String.valueOf(binding.nameInput.getText()), isConnected());
    }

    private boolean isConnected() {
        ConnectivityManager connectivityManager = getSystemService(ConnectivityManager.class);
        NetworkCapabilities capabilities =
                connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
