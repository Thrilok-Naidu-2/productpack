package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.ChunkedProcessingConfig;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.inOrder;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ChunkedAsyncExtractorTest {

    @Mock
    private BlobManager blobManager;

    @Mock
    private FailSafeDataExtractStatusHelper statusHelper;

    @Mock
    private DataExtractUtils dataExtractUtils;

    @Mock
    private Chunker<?> chunker;

    @Mock
    private FailSafeChunkExtractor<?> chunkExtractor;

    @Mock
    private ChunkedProcessingConfig chunkedProcessingConfig;

    @InjectMocks
    private ChunkedAsyncExtractor<?> chunkedAsyncExtractor;

    @Mock
    private Pageable chunkRequest1;

    @Mock
    private Pageable chunkRequest2;

    @Mock
    private Pageable chunkRequest3;

    private List<Pageable> chunkRequests;

    private String chunkFile1 = "chunkFile1";

    private String chunkFile2 = "chunkFile2";

    private String chunkFile3 = "chunkFile3";

    private List<String> chunkExtractFilesInOrder = asList(chunkFile1, chunkFile2, chunkFile3);

    private String mergedExtractFile = "mergedExtractFile";

    private static final int WAITING_TIME_MS = 300000; //5 MIN

    private static final int SLEEPING_TIME_MS = 5000; // 5 Seconds

    @BeforeEach
    public void setup() {
        chunkRequests = asList(chunkRequest1, chunkRequest2, chunkRequest3);
    }

    @Test
    public void successfulDataExtract() throws IOException, InterruptedException {
        defaultSetupForSuccessfulExecution();

        chunkedAsyncExtractor.startDataExtractAsync();

        assertSuccessForDefaultSetup();
    }

    @Test
    public void noChunkRequested() throws IOException, InterruptedException {
        chunkRequests = emptyList();
        chunkExtractFilesInOrder = emptyList();

        defaultSetupForSuccessfulExecution();

        chunkedAsyncExtractor.startDataExtractAsync();

        verify(chunkExtractor, never()).extractChunkRetryIfFails(eq(chunkRequest1), any(ConcurrentHashMap.class));

        assertSuccessFor(false, true, true, true, true);
    }

    @Test
    public void chunkExtractExceptionIsNotPropagated() throws IOException, InterruptedException {
        defaultSetupForSuccessfulExecution();

        doThrow(new NullPointerException("Test")).when(chunkExtractor).extractChunkRetryIfFails(eq(chunkRequest2), any(ConcurrentHashMap.class));

        chunkedAsyncExtractor.startDataExtractAsync();

        //Error is caught by chunker.verifyAllChunksSucceeded() but it is mocked here out
        assertSuccessForDefaultSetup();
    }

    @Test
    public void verificationExceptionIsPropagated() throws IOException, InterruptedException {
        defaultSetupForSuccessfulExecution();

        doThrow(new NullPointerException("Test")).when(chunker).verifyAllChunksSucceeded(eq(chunkRequests), any(ConcurrentHashMap.class));

        try {
            chunkedAsyncExtractor.startDataExtractAsync();
            fail("NoExtractCreatedException is expected");
        } catch (NoExtractCreatedException exception) {
            assertSuccessFor(true, true, false, false, false);

            verify(blobManager, never()).uploadFileAndWaitForCompletion(mergedExtractFile , WAITING_TIME_MS , SLEEPING_TIME_MS );

            verify(statusHelper).setExtractionStatusIgnoreError(FAILED);
        }
    }

    private void defaultSetupForSuccessfulExecution() throws IOException {
        when(chunker.getChunkRequests()).thenReturn(chunkRequests);
        when(chunkedProcessingConfig.getQueryThreadNo()).thenReturn(2);
        when(chunkedProcessingConfig.getEstimatedTimeToCreateInSec()).thenReturn(1);
        when(chunker.getChunkExtractFilesInOrder(any(ConcurrentHashMap.class))).thenReturn(chunkExtractFilesInOrder);
        when(dataExtractUtils.mergeJsonArrayChunkFiles(chunkExtractFilesInOrder)).thenReturn(mergedExtractFile);
        when(chunkedProcessingConfig.isDeleteTempFiles()).thenReturn(true);
    }

    private void assertSuccessForDefaultSetup() throws IOException, InterruptedException {
        assertSuccessFor(true, true, true, true, true);
    }

    private void assertSuccessFor(boolean forChunkExtractor, boolean forChunker, boolean forBlobManager, boolean forStatusHelper, boolean forExtractUtility) throws IOException, InterruptedException {
        InOrder inOrder = inOrder(chunkExtractor, chunker, blobManager, statusHelper, dataExtractUtils);

        if (forChunkExtractor) {
            inOrder.verify(chunkExtractor, times(1)).extractChunkRetryIfFails(eq(chunkRequest1), any(ConcurrentHashMap.class));
            //Chunks order cannot be easily verified because of parallel execution
            verify(chunkExtractor, times(1)).extractChunkRetryIfFails(eq(chunkRequest2), any(ConcurrentHashMap.class));
            verify(chunkExtractor, times(1)).extractChunkRetryIfFails(eq(chunkRequest3), any(ConcurrentHashMap.class));
        }

        if (forChunker) {
            inOrder.verify(chunker).verifyAllChunksSucceeded(eq(chunkRequests), any(ConcurrentHashMap.class));
        }

        if (forBlobManager) {
            inOrder.verify(blobManager).uploadFileAndWaitForCompletion(mergedExtractFile , WAITING_TIME_MS , SLEEPING_TIME_MS);
        }

        if (forStatusHelper) {
            inOrder.verify(statusHelper).setExtractStatusRetryIfFails(COMPLETED);
        }

        if (forExtractUtility) {
            ArgumentCaptor<Collection> argument = ArgumentCaptor.forClass(Collection.class);
            inOrder.verify(dataExtractUtils).deleteFilesIgnoreError(argument.capture());
            assertEquals(chunkExtractFilesInOrder.size() + 1, argument.getValue().size());
        }
    }


    //TODO: would be good to have tests to verify the parallel execution but left for the future cause it is more complex. Does not fit in time.

}