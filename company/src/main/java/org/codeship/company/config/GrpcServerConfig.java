package org.codeship.company.config;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.codeship.company.grpc.EmployeeGrpcService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class GrpcServerConfig {

    @Value("${grpc.server.port}")
    private int grpcPort;

    @Bean(destroyMethod = "shutdown")
    public Server grpcServer(EmployeeGrpcService employeeGrpcService) throws IOException {
        Server server = ServerBuilder
                .forPort(grpcPort)
                .addService(employeeGrpcService)
                .build()
                .start();

        System.out.println("gRPC server started on port: " + grpcPort);
        return server;
    }
}
