package org.codeship.DynamoDB.grpc;

import com.company.grpc.EmployeeRequest;
import com.company.grpc.EmployeeResponse;
import com.company.grpc.EmployeeServiceGrpc;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class EmployeeGrpcClient {

    private final EmployeeServiceGrpc.EmployeeServiceBlockingStub employeeStub;

    public EmployeeGrpcClient(EmployeeServiceGrpc.EmployeeServiceBlockingStub employeeStub) {
        this.employeeStub = employeeStub;
    }

    public EmployeeResponse getEmployeeById(Long empId) {
        EmployeeRequest request = EmployeeRequest.newBuilder()
                .setEmpId(empId)
                .build();

        return employeeStub
                .withDeadlineAfter(2, TimeUnit.SECONDS)
                .getEmployeeById(request);

    }
}
