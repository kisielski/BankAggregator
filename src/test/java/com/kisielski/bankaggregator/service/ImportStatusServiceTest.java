package com.kisielski.bankaggregator.service;

import com.kisielski.bankaggregator.entity.ImportStatus;
import com.kisielski.bankaggregator.enums.ImportState;
import com.kisielski.bankaggregator.repository.ImportStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportStatusServiceTest {

    @Mock
    private ImportStatusRepository importStatusRepository;

    private ImportStatusService importStatusService;

    @BeforeEach
    void setUp() {
        importStatusService = new ImportStatusService(importStatusRepository);
    }

    @Test
    void createStatus_shouldCreateStatusWithPendingState() {
        String batchId = "test-batch-id";
        ImportStatus savedStatus = ImportStatus.builder()
                .id(batchId)
                .status(ImportState.PENDING)
                .build();

        when(importStatusRepository.save(any(ImportStatus.class))).thenReturn(savedStatus);

        ImportStatus result = importStatusService.createStatus(batchId);

        assertNotNull(result);
        assertEquals(batchId, result.getId());
        assertEquals(ImportState.PENDING, result.getStatus());
        
        ArgumentCaptor<ImportStatus> captor = ArgumentCaptor.forClass(ImportStatus.class);
        verify(importStatusRepository).save(captor.capture());
        assertEquals(ImportState.PENDING, captor.getValue().getStatus());
    }

    @Test
    void updateStatus_shouldUpdateExistingStatus() {
        String batchId = "test-batch-id";
        ImportStatus existingStatus = ImportStatus.builder()
                .id(batchId)
                .status(ImportState.PENDING)
                .build();

        when(importStatusRepository.findById(batchId)).thenReturn(Optional.of(existingStatus));
        when(importStatusRepository.save(any(ImportStatus.class))).thenReturn(existingStatus);

        importStatusService.updateStatus(batchId, ImportState.COMPLETED, 10, 5, null);

        verify(importStatusRepository).findById(batchId);
        verify(importStatusRepository).save(existingStatus);
        
        assertEquals(ImportState.COMPLETED, existingStatus.getStatus());
        assertEquals(10, existingStatus.getProcessedRows());
        assertEquals(5, existingStatus.getTotalSaved());
        assertNotNull(existingStatus.getUpdatedAt());
    }

    @Test
    void updateStatus_shouldDoNothingWhenBatchNotFound() {
        String batchId = "non-existent-batch";

        when(importStatusRepository.findById(batchId)).thenReturn(Optional.empty());

        importStatusService.updateStatus(batchId, ImportState.FAILED, 0, 0, "Error");

        verify(importStatusRepository).findById(batchId);
        verify(importStatusRepository, never()).save(any());
    }

    @Test
    void updateStatus_shouldSetErrorMessage() {
        String batchId = "test-batch-id";
        String errorMessage = "Test error message";
        ImportStatus existingStatus = ImportStatus.builder()
                .id(batchId)
                .status(ImportState.PROCESSING)
                .build();

        when(importStatusRepository.findById(batchId)).thenReturn(Optional.of(existingStatus));
        when(importStatusRepository.save(any(ImportStatus.class))).thenReturn(existingStatus);

        importStatusService.updateStatus(batchId, ImportState.FAILED, 5, 0, errorMessage);

        assertEquals(ImportState.FAILED, existingStatus.getStatus());
        assertEquals(errorMessage, existingStatus.getErrorMessage());
    }
}
