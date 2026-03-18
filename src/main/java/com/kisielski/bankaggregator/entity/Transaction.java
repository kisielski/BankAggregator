package com.kisielski.bankaggregator.entity;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@Getter
@Document(collection = "transactions")
public class Transaction
{
    @Id
    private String id;

    @Indexed
    private String iban;

    private LocalDate transactionDate;

    private String currency;

    @Indexed
    private String category;

    private BigDecimal amount;

    private int month;
    private int year;

    private String importBatchId;
}
