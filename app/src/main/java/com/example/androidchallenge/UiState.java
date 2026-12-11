package com.example.androidchallenge;

import java.util.Objects;

public final class UiState {

    private final boolean loading;
    private final String greeting;
    private final int error;


    private UiState(boolean loading, String greeting, int error) {
        this.loading = loading;
        this.greeting = greeting;
        this.error = error;
    }

    public static UiState idleState() {
        return new UiState(false,null,0);
    }

    public static UiState loadingState() {
        return new UiState(true, null, 0);
    }

    public static UiState successState(String greeting) {
        return new UiState(false, greeting, 0);
    }

    public static UiState errorState(int error) {
        return new UiState(false, null, error);
    }

    public boolean isLoading() { return loading; }
    public String getGreeting() { return greeting; }
    public int getError() { return error; }
    public boolean hasError() { return error != 0; }
}
