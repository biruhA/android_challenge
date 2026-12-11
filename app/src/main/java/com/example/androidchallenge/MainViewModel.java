package com.example.androidchallenge;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

public class MainViewModel extends ViewModel {

    private static final long TIMEOUT_MILLIS = 5_000;

    public static final ViewModelProvider.Factory FACTORY = new ViewModelProvider.Factory() {
        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            ManagedChannel channel = ManagedChannelBuilder
                    .forAddress(BuildConfig.SERVER_HOST, BuildConfig.SERVER_PORT)
                    .usePlaintext()
                    .build();
            Repository repository = new Repository(channel, TIMEOUT_MILLIS);
            return modelClass.cast(new MainViewModel(repository, Executors.newCachedThreadPool()));
        }
    };

    private final Repository repository;
    private final Executor executor;
    private final MutableLiveData<UiState> state = new MutableLiveData<>(UiState.idleState());
    public LiveData<UiState> getState() {
        return state;
    }

    public MainViewModel(Repository repository, Executor executor) {
        this.repository = repository;
        this.executor = executor;
    }

    public void sayHello(String name, boolean isConnected) {
        if (state.getValue().isLoading()) {
            return;
        }
        String trimmedName = name.trim();
        if (trimmedName.isEmpty()) {
            state.setValue(UiState.errorState(R.string.error_empty_name));
            return;
        }
        if (!isConnected) {
            state.setValue(UiState.errorState(R.string.error_no_internet));
            return;
        }
        state.setValue(UiState.loadingState());
        executor.execute(() -> {
            try {
                state.postValue(UiState.successState(repository.sayHello(trimmedName)));
            } catch (StatusRuntimeException e) {
                state.postValue(UiState.errorState(errorMessageFor(e.getStatus().getCode())));
            }
        });
    }

    @StringRes
    private static int errorMessageFor(Status.Code code) {
        return switch (code) {
            case UNAVAILABLE -> R.string.error_unavailable;
            case DEADLINE_EXCEEDED -> R.string.error_timeout;
            default -> R.string.error_generic;
        };
    }

    @Override
    protected void onCleared() {
        repository.shutDown();
    }
}
