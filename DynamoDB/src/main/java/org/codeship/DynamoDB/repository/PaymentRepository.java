package org.codeship.DynamoDB.repository;

import org.codeship.DynamoDB.dto.requestdto.PaginationRequest;
import org.codeship.DynamoDB.dto.requestdto.PaginationResponse;
import org.codeship.DynamoDB.model.Payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    //5. Get all payments in pages
    public PaginationResponse<Payment> findAll(PaginationRequest pageable) {
       //1. prepare scan request
        ScanEnhancedRequest.Builder reqBuilder = ScanEnhancedRequest.builder()
                .limit(pageable.pazeSize());

        //2. set starting position for subsequent pages
        if(pageable.lastEvaluatedKey() != null && !pageable.lastEvaluatedKey().isBlank()) {
            Map<String, AttributeValue> exclusiveStartKeyMap = new HashMap<>();
            exclusiveStartKeyMap.put("paymentId", AttributeValue.builder()
                    .s(pageable.lastEvaluatedKey())
                    .build());

            reqBuilder.exclusiveStartKey(exclusiveStartKeyMap);
        }

        //3. Execute DynamoDb Scan
        PageIterable<Payment> pageIterable = paymentTable.scan(reqBuilder.build());

        //4.Retrive first page
        Page<Payment> page = pageIterable.iterator().next();

        // 5. Extract first payment records
        List<Payment> retrievedPaymentsList = page.items();

        // 6. Extract LastEvaluatedKey
        Map<String, AttributeValue> lastKey = page.lastEvaluatedKey();

        String nextCusor = null;
        if(lastKey != null && !lastKey.isEmpty()) {
            nextCusor = lastKey.get("paymentId").s();
        }
        //7. prepare paginated response
        PaginationResponse<Payment> paginationResponse = new PaginationResponse<>(
                retrievedPaymentsList,
                pageable.pazeSize(),
                retrievedPaymentsList.size(),
                nextCusor,
                nextCusor != null);

        return paginationResponse;
    }

}
