package org.codeship.company.grpc;

import com.company.grpc.EmployeeRequest;
import com.company.grpc.EmployeeResponse;
import com.company.grpc.EmployeeServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.codeship.company.dto.employeeDto.EmployeeResponseDTO;
import org.codeship.company.service.EmployeeService;
import org.springframework.stereotype.Service;

@Service
public class EmployeeGrpcService extends EmployeeServiceGrpc.EmployeeServiceImplBase {

    private final EmployeeService employeeService;

    public EmployeeGrpcService(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    public void getEmployeeId(EmployeeRequest request, StreamObserver<EmployeeResponse> responseObserver) {
        try {
            Long empId = request.getEmpId();
            EmployeeResponseDTO employee = employeeService.findEmpById(empId);

            EmployeeResponse employeeResponse = EmployeeResponse.newBuilder()
                    .setEmpId(empId)
                    .setExists(employee != null)
                    .build();

            responseObserver.onNext(employeeResponse);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Employee lookup failed")
                    .asRuntimeException());
        }
    }
}
