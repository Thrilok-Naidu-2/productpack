package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.helper.FailSafeTask;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.concurrent.ConcurrentHashMap;

import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class FailSafeChunkExtractorTest {

	@Mock
	private ChunkExtractor<?> chunkExtractor;

	@Mock
	private FailSafeProcessor failSafeProcessor;

	@InjectMocks
	private FailSafeChunkExtractor<?> failSafeChunkExtractor;

	@Mock
	private Pageable chunkRequest;

	@Mock
	private ConcurrentHashMap<Pageable, String> chunksWithExtractFiles;

	@Test
	public void setExtractStatusRetryIfFails() {

		failSafeChunkExtractor.extractChunkRetryIfFails(chunkRequest, chunksWithExtractFiles);

		ArgumentCaptor<FailSafeTask> argumentCaptor = ArgumentCaptor.forClass(FailSafeTask.class);
		verify(failSafeProcessor).execTaskRetryIfFails(argumentCaptor.capture());
		FailSafeTask failSafeTask = argumentCaptor.getValue();

		failSafeTask.execute();
		verify(chunkExtractor).extractChunk(chunkRequest, chunksWithExtractFiles);

		String warnMessage = failSafeTask.getWarnMessage();
		assertTrue(isNotBlank(warnMessage));

		String errMessage = failSafeTask.getErrMessage();
		assertTrue(isNotBlank(errMessage));
	}

}