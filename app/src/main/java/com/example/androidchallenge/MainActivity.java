package com.example.androidchallenge;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.androidchallenge.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this,MainViewModel.FACTORY).get(MainViewModel.class);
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
        viewModel.sayHello(String.valueOf(binding.nameInput.getText()));
    }
}
