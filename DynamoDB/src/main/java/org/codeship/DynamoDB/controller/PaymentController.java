package org.codeship.DynamoDB.controller;

import org.codeship.DynamoDB.dto.requestdto.PaginationRequest;
import org.codeship.DynamoDB.dto.requestdto.PaginationResponse;
import org.codeship.DynamoDB.dto.requestdto.PaymentRequest;
import org.codeship.DynamoDB.model.Payment;
import org.codeship.DynamoDB.service.PaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }


    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody PaymentRequest paymentRequest) {
        Payment payment = paymentService.createPayment(paymentRequest);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPayment(@PathVariable String paymentId) {
        Payment payment = paymentService.getPayment(paymentId);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }

    @GetMapping("/getPaymentPageWise")
    public ResponseEntity<PaginationResponse<Payment>> getAllPayments(@RequestParam(defaultValue = "10") int pazeSize,
                                                                      @RequestParam(required = false) String lastEvaluatedKey) {
        PaginationRequest paginationRequest = new PaginationRequest(pazeSize, lastEvaluatedKey);
        PaginationResponse<Payment> paginationResponse = paymentService.getAllPayments(paginationRequest);
        return new ResponseEntity<>(paginationResponse, HttpStatus.OK);
    }

    @PatchMapping("/{paymentId}/status")
    public ResponseEntity<Payment> updatePayment(@PathVariable String paymentId, @RequestParam("status") String status) {
       Payment payment = paymentService.updatePaymentStatus(paymentId, status);
       return new ResponseEntity<>(payment, HttpStatus.OK);
    }

    @DeleteMapping("/{PaymentId}")
    public ResponseEntity<Void> deletePaymentById(@PathVariable("PaymentId") String paymentId) {
        paymentService.deletePayment(paymentId);
        return new ResponseEntity<>((HttpHeaders) null, HttpStatus.OK);
    }
}
