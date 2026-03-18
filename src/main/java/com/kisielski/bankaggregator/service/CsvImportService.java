package com.kisielski.bankaggregator.service;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.RuntimeJsonMappingException;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kisielski.bankaggregator.dto.csv.CsvTransactionRow;
import com.kisielski.bankaggregator.entity.Transaction;
import com.kisielski.bankaggregator.enums.ImportState;
import com.kisielski.bankaggregator.repository.TransactionRepository;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CsvImportService
{
    private final TransactionRepository repository;
    private final Validator validator;
    private final ImportStatusService importStatusService;

    private static final int BATCH_SIZE = 10000;

    @Async
    public void processCsvAsync( Path tempFilePath, String batchId ) {
        importStatusService.updateStatus( batchId, ImportState.PROCESSING, 0, 0, null );

        CsvMapper mapper = new CsvMapper();
        mapper.registerModule( new JavaTimeModule() );

        CsvSchema schema = CsvSchema.emptySchema()
                .withHeader()
                .withColumnSeparator( ',' );

        List<Transaction> transactionsToSave = new ArrayList<>();
        int totalProcessed = 0;
        int totalSaved = 0;

        try( MappingIterator<CsvTransactionRow> it = mapper
                .readerFor( CsvTransactionRow.class )
                .with( schema )
                .readValues( tempFilePath.toFile() ) ) {

            while( it.hasNext() ) {
                CsvTransactionRow row = it.next();
                totalProcessed++;

                if( !validator.validate( row ).isEmpty() ) {
                    log.error( "Validation failed for row: {}", row );
                    continue; // Skip invalid rows
                }

                Transaction transaction = CsvTransactionRow.mapToEntity().apply( row );
                transaction.setImportBatchId( batchId );
                transactionsToSave.add( transaction );

                if( transactionsToSave.size() >= BATCH_SIZE ) {
                    repository.saveAll( transactionsToSave );
                    totalSaved += transactionsToSave.size();
                    transactionsToSave.clear();
                    importStatusService.updateStatus( batchId, ImportState.PROCESSING, totalProcessed, totalSaved, null );
                    log.debug( "Flushed {} records to MongoDB", transactionsToSave );
                }
            }

            if( !transactionsToSave.isEmpty() ) {
                repository.saveAll( transactionsToSave );
                totalSaved += transactionsToSave.size();
            }
            importStatusService.updateStatus( batchId, ImportState.COMPLETED, totalProcessed, totalSaved, null );
            log.info( "Successfully imported {} transactions out of {} present in file with batchId: {}", totalSaved,
                    totalProcessed, batchId );
        } catch( IOException | RuntimeJsonMappingException e ) {
            importStatusService.updateStatus( batchId, ImportState.FAILED, totalProcessed, totalSaved, e.getMessage() );
            log.error( "Failed to process file for batch {}", batchId, e );
        } finally {
            try {
                Files.deleteIfExists( tempFilePath );
            } catch( Exception e ) {
                log.warn( "Could not delete temp file: {}", tempFilePath );
            }
        }
    }
}
