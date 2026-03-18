package com.kisielski.bankaggregator.controller;

import com.kisielski.bankaggregator.dto.csv.ImportStatusDto;
import com.kisielski.bankaggregator.dto.stats.TransactionStatsDto;
import com.kisielski.bankaggregator.entity.ImportStatus;
import com.kisielski.bankaggregator.repository.ImportStatusRepository;
import com.kisielski.bankaggregator.service.CsvImportService;
import com.kisielski.bankaggregator.service.ImportStatusService;
import com.kisielski.bankaggregator.service.TransactionStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping( "/api/transactions" )
@RequiredArgsConstructor
public class TransactionController
{
    private final CsvImportService csvImportService;
    private final ImportStatusService importStatusService;
    private final TransactionStatisticsService statisticsService;

    private final ImportStatusRepository importStatusRepository;

    @PostMapping( "/import" )
    public ResponseEntity<ImportStatusDto> importCsv( @RequestParam( "file" ) MultipartFile file ) throws IOException {
        if( file.isEmpty() ) {
            return ResponseEntity.badRequest().body(
                    ImportStatusDto.builder()
                            .errorMessage( "File is empty" )
                            .build()
            );
        }

        String batchId = UUID.randomUUID().toString();
        ImportStatus importStatus = importStatusService.createStatus( batchId );

        // Save file temporarily to allow async processing
        Path tempFile = Files.createTempFile( "import-", ".csv" );
        file.transferTo( tempFile );

        csvImportService.processCsvAsync( tempFile, batchId );

        return ResponseEntity.ok(
                ImportStatusDto.entityToDto().apply( importStatus )
        );
    }

    @GetMapping( "/import/{batchId}/status" )
    public ResponseEntity<ImportStatusDto> getImportStatus( @PathVariable String batchId ) {
        return importStatusRepository.findById( batchId )
                .map( is -> ResponseEntity.ok( ImportStatusDto.entityToDto().apply( is ) ) )
                .orElse( ResponseEntity.notFound().build()
                );
    }

    @GetMapping("/stats")
    public ResponseEntity<List<TransactionStatsDto>> getStatistics(
            @RequestParam(defaultValue = "category") String groupBy,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String iban,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        try {
            List<TransactionStatsDto> stats = statisticsService.getStatistics(groupBy, category, iban, month, year);
            return ResponseEntity.ok(stats);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
