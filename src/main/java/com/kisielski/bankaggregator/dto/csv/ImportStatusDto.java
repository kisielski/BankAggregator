package com.kisielski.bankaggregator.dto.csv;

import com.kisielski.bankaggregator.entity.ImportStatus;
import com.kisielski.bankaggregator.enums.ImportState;
import lombok.Builder;

import java.time.Instant;
import java.util.function.Function;

@Builder
public record ImportStatusDto(
        String batchId,
        ImportState status,
        int processedRows,
        int totalSaved,
        String errorMessage,
        Instant createdAt,
        Instant updatedAt
)
{
    public static Function<ImportStatus, ImportStatusDto> entityToDto() {
        return e -> ImportStatusDto.builder()
                .batchId( e.getId() )
                .status( e.getStatus() )
                .processedRows( e.getProcessedRows() )
                .totalSaved( e.getTotalSaved() )
                .errorMessage( e.getErrorMessage() )
                .createdAt( e.getCreatedAt() )
                .updatedAt( e.getUpdatedAt() )
                .build();
    }
}
