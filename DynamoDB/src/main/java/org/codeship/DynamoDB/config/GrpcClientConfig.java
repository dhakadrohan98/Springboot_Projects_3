package org.codeship.DynamoDB.config;

import com.company.grpc.EmployeeServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Value("${grpc.client.company-service.host}")
    private String host;

    @Value("${grpc.client.company-service.port}")
    private int port;

    @Bean(destroyMethod = "shutdown")
    public ManagedChannel employeeChannel() {
        return ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();
    }

    public EmployeeServiceGrpc.EmployeeServiceBlockingStub employeeStub(ManagedChannel employeeChannel) {

        return EmployeeServiceGrpc
                .newBlockingStub(employeeChannel);
    }
}
