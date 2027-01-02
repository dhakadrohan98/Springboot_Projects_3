package org.codeship.DynamoDB.dto.requestdto;

import java.util.List;

public record PaginationResponse<T>(List<T> content, int pageSize, int numberOfElements,
                                    String lastEvaluatedKey, boolean hasNext) {

}
