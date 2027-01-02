package org.codeship.DynamoDB.service;

import org.codeship.DynamoDB.dto.requestdto.PaginationRequest;
import org.codeship.DynamoDB.dto.requestdto.PaginationResponse;
import org.codeship.DynamoDB.dto.requestdto.PaymentRequest;
import org.codeship.DynamoDB.model.Payment;
import org.codeship.DynamoDB.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final String CREATED = "CREATED";

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment createPayment(PaymentRequest paymentRequest) {
        Payment payment = new Payment();
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setMerchantId(paymentRequest.merchantId());
        payment.setAmount(paymentRequest.amount());
        payment.setCurrency(paymentRequest.currency());
        payment.setStatus(CREATED);
        payment.setCreatedAt(Instant.now().toString());

        return paymentRepository.save(payment);
    }

    public Payment getPayment(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "payment not found"
                        )
                );
    }

    public PaginationResponse<Payment> getAllPayments(PaginationRequest paginationRequest) {
        if(paginationRequest.pazeSize() < 1 || paginationRequest.pazeSize() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page limit size must be b/w 1 and 100");
        }
        return paymentRepository.findAll(paginationRequest);
    }

    public Payment updatePaymentStatus(String paymentId, String status) {
        return paymentRepository.updateStatus(paymentId, status);
    }

    public void deletePayment(String paymentId) {
        paymentRepository.deleteById(paymentId);
    }
}
