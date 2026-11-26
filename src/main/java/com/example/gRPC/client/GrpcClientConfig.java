package com.example.gRPC.client;

import com.example.gRPC.grpc.IncidentServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcClientConfig {

    @Bean
    IncidentServiceGrpc.IncidentServiceBlockingStub incidentStub(GrpcChannelFactory channels) {
        return IncidentServiceGrpc.newBlockingStub(channels.createChannel("incident"));
    }
}