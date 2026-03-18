package com.kisielski.bankaggregator.service;

import com.kisielski.bankaggregator.entity.ImportStatus;
import com.kisielski.bankaggregator.enums.ImportState;
import com.kisielski.bankaggregator.repository.ImportStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportStatusService
{
    private final ImportStatusRepository importStatusRepository;

    public ImportStatus createStatus( String batchId ) {
        ImportStatus status = ImportStatus.builder()
                .id( batchId )
                .status( ImportState.PENDING )
                .build();
        return importStatusRepository.save( status );
    }

    public void updateStatus( String batchId, ImportState state, int processed, int saved, String error ) {
        importStatusRepository.findById( batchId ).ifPresent( status -> {
            status.setStatus( state );
            status.setProcessedRows( processed );
            status.setTotalSaved( saved );
            status.setErrorMessage( error );
            status.setUpdatedAt( Instant.now() );

            importStatusRepository.save( status );
        } );
    }
}
