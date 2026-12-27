package org.codeship.DynamoDB.dto.requestdto;

import java.math.BigDecimal;

public record PaymentRequest(String merchantId, BigDecimal amount, String currency) {

}
