package com.kisielski.bankaggregator.dto.stats;

import java.math.BigDecimal;

public record TransactionStatsDto(
        String id,
        long transactionCount,
        BigDecimal totalAmount
)
{
}
