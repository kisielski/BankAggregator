package com.kisielski.bankaggregator.entity;

import com.kisielski.bankaggregator.enums.ImportState;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@Getter
@Document( collection = "import_status" )
public class ImportStatus
{
    @Id
    private String id;

    private ImportState status;

    private int processedRows;

    private int totalSaved;

    private String errorMessage;

    @Builder.Default
    private Instant createdAt = Instant.now();

    private Instant updatedAt;
}