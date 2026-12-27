package org.codeship.DynamoDB.repository;

import org.codeship.DynamoDB.model.Payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;

@Repository
public class PaymentRepository {

    private final DynamoDbTable<Payment> paymentTable;

    public PaymentRepository(DynamoDbEnhancedClient enhancedClient,
                             @Value("${aws.dynamodb.table-name}") String tableName) {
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

}
