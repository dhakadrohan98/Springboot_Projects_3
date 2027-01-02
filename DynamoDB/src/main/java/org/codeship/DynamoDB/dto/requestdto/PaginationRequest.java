package org.codeship.DynamoDB.dto.requestdto;

public record PaginationRequest(int pazeSize, String lastEvaluatedKey) {
}
