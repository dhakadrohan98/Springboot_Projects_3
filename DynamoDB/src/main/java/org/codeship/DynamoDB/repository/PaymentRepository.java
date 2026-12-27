package org.codeship.DynamoDB.repository;

import org.codeship.DynamoDB.model.Payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.IgnoreNullsMode;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;

import java.util.Optional;

@Repository
public class PaymentRepository {

    private final DynamoDbTable<Payment> paymentTable;

    public PaymentRepository(DynamoDbEnhancedClient enhancedClient,
                             @Value("${aws.dynamodb.table-name}") String tableName) {
        //It represents a typed reference to your DynamoDB table. It does not load the entire table into application memory or create the table.
        this.paymentTable = enhancedClient.table(tableName, TableSchema.fromBean(Payment.class));
    }

    //1. Create payment(item)
    public Payment save(Payment payment) {
        Expression condition = Expression.builder()
                .expression("attribute_not_exists(paymentId)")
                .build();

        paymentTable.putItem(
                PutItemEnhancedRequest.builder(Payment.class)
                        .item(payment)
                        .conditionExpression(condition)
                        .build()
        );

        return payment;
    }

    //2. Retrieve payment(item)
    public Optional<Payment> findById(String paymentId) {
        Key key = Key.builder()
                .partitionValue(paymentId)
                .build();

        Payment payment = paymentTable.getItem(key);

        return Optional.ofNullable(payment);
    }

    //3. Update payment status
    public Payment updateStatus(String paymentId, String status) {
        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setStatus(status);

        Expression condition = Expression.builder()
                .expression("attribute_exists(paymentId)")
                .build();

        return paymentTable.updateItem(
                UpdateItemEnhancedRequest.builder(Payment.class)
                        .item(payment)
                        .ignoreNullsMode(IgnoreNullsMode.SCALAR_ONLY)
                        .conditionExpression(condition)
                        .build()
        );
    }

    //4. Delete payment
    public void deleteById(String paymentId) {
        paymentTable.deleteItem(
                Key.builder()
                        .partitionValue(paymentId)
                        .build()
        );
    }

}
