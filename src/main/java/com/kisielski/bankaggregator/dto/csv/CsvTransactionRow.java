package com.kisielski.bankaggregator.dto.csv;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.kisielski.bankaggregator.entity.Transaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.function.Function;

@JsonPropertyOrder( { "iban", "date", "currency", "category", "amount" } )
public record CsvTransactionRow(
        @NotBlank(message = "IBAN is mandatory")
        String iban,

        @NotNull(message = "Date is mandatory")
        LocalDate date,

        @NotBlank(message = "Currency is mandatory")
        String currency,

        @NotBlank(message = "Category is mandatory")
        String category,

        @NotNull(message = "Amount is mandatory")
        BigDecimal amount
) {
    public static Function<CsvTransactionRow, Transaction> mapToEntity() {
        return row -> Transaction.builder()
                .iban(row.iban())
                .transactionDate(row.date())
                .currency(row.currency())
                .category(row.category())
                .amount(row.amount())
                .month(row.date().getMonthValue())
                .year(row.date().getYear())
                .build();
    }
}