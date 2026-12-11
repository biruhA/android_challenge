package com.example.androidchallenge;

import com.example.androidchallenge.grpc.GreeterGrpc;
import com.example.androidchallenge.grpc.HelloRequest;

import java.util.concurrent.TimeUnit;

import io.grpc.ManagedChannel;

public class Repository {
    private final ManagedChannel channel;
    private final GreeterGrpc.GreeterBlockingStub stub;
    private final long timeoutMills;
    public Repository(ManagedChannel channel, long timeoutMillis){
        this.channel = channel;
        this.stub = GreeterGrpc.newBlockingStub(channel);
        this.timeoutMills = timeoutMillis;
    }

    public String sayHello(String name){
        HelloRequest request = HelloRequest
                .newBuilder()
                .setName(name)
                .build();

        return stub.withDeadlineAfter(timeoutMills, TimeUnit.MILLISECONDS)
                .sayHello(request)
                .getMessage();
    }

    public void shutDown(){
        channel.shutdownNow();
    }
}
