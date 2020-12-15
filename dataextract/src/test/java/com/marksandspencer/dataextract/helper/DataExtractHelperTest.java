package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.configuration.ProductPackExtractProcessingConfig;
import com.marksandspencer.dataextract.domain.ProductPackEnums;
import com.marksandspencer.dataextract.domain.ProductPackRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.hamcrest.collection.IsMapContaining;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DataExtractHelperTest {

    @Mock
    private DataExtractStatusHelper dataExtractStatusHelper;

    @Mock
    private BlobAccountConfig blobAccountConfig;

    @Mock
    private DatabaseConfig databaseConfig;

    @Mock
    private EventHubConfig eventHubConfig;

    @Mock
    private DataExtractUtils dataExtractUtils;

    @InjectMocks
    private DataExtractHelper dataExtractHelper;

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private DataExtractTimeUtils dataExtractTimeUtils;
    
    @Mock
    private KafkaConfig kafkaConfig;

    @Mock
    private ProductPackExtractProcessingConfig processingConfig;

    private ProductPackRequest productPackRequest;

    private final String collectionName = "ProductPack";

    private final Map<ProductPackEnums.TradeItemFormat, String> collections = new HashMap<>();

    private final String dbUsername = "username";

    private final String dbPassword = "password";

    private final String dbName = "dbname";

    private final String host = "hostname";

    private final String collection = "ProductPack";

    private final String clusterUrl = "dev-azure-cls";

    private final String defaultEndPoint = "https";

    private final String accountName = "devdataextract";

    private final String accountKey = "accountKey";

    private final String endPointSuffix = "endpoint";

    private final String containerName = "productpackextract";

    private final String storageAccessPolicyName = "devpolicy";

    private final String blobName = "productpack.json";

    private final String zippedBlobName = "productpack.json.gz";

    private final String eventHubName = "es-eventhub";

    private final String namespaceName = "es-eventhub";

    private final String sasKeyName = "sasKeyName";

    private final String sasKey = "ABx12Ne";

    private final String eventConsumerGroupName = "consumer-group-es";

    private final String storageAccountName = "es";

    private final String transactionId = "1232ii234opo9eu";

    private Map<String, String> dataextractEnvironmentVariables;

    private DataExtractStatus dataExtractStatus;

    @BeforeEach
    public void setup() {
        productPackRequest = new ProductPackRequest();
        dataextractEnvironmentVariables = new HashMap<String , String>();
        dataExtractStatus = new DataExtractStatus("productpack" , null , null  , null, null, transactionId);
    }

    @Test
    public void testPopulatingAciVariables() {
        givenProductPackRequest(productPackRequest);

        whenPopulateAciVariables(productPackRequest);

        thenAssertIfVariablesAreCorrectlyPopulated(dataextractEnvironmentVariables);
    }

    private ProductPackRequest givenProductPackRequest(ProductPackRequest productPackRequest) {
        productPackRequest.setUrl("url");
        productPackRequest.setAllowDiskUse("true");
        return productPackRequest;

    }

    private void whenPopulateAciVariables(ProductPackRequest productPackRequest) {
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        when(dataExtractStatusHelper.getDataExtractStatusByRequestUrl(any())).thenReturn(dataExtractStatus);
        when(blobAccountConfig.getAccountName()).thenReturn(accountName);
        when(blobAccountConfig.getAccountKey()).thenReturn(accountKey);
        when(blobAccountConfig.getAccessExpiryInHours()).thenReturn("4");
        when(blobAccountConfig.getContainerName()).thenReturn(containerName);
        when(blobAccountConfig.getDefaultEndPoint()).thenReturn(defaultEndPoint);
        when(blobAccountConfig.getStorageAccessPolicyName()).thenReturn(storageAccessPolicyName);
        when(blobAccountConfig.getEndPointSuffix()).thenReturn(endPointSuffix);

        when(dataExtractUtils.getSharedAccessUrl(blobName)).thenReturn("https://" + blobName);
        when(dataExtractUtils.getSharedAccessUrl(zippedBlobName)).thenReturn("https://" + blobName);

        when(eventHubConfig.getEventHubName()).thenReturn(eventHubName);
        when(eventHubConfig.getNameSpaceName()).thenReturn(namespaceName);
        when(eventHubConfig.getSasKey()).thenReturn(sasKey);
        when(eventHubConfig.getSasKeyName()).thenReturn(sasKeyName);
        when(eventHubConfig.getStorageAccountName()).thenReturn(storageAccountName);
        when(eventHubConfig.getCompletionEventConsumerGroup()).thenReturn(eventConsumerGroupName);

        when(databaseConfig.getUsername()).thenReturn(dbUsername);
        when(databaseConfig.getDatabase()).thenReturn(dbName);
        when(databaseConfig.getClusterUrl()).thenReturn(clusterUrl);
        when(databaseConfig.getPassword()).thenReturn(dbPassword);
        when(databaseConfig.getHost()).thenReturn(host);
        when(databaseConfig.getCollectionName()).thenReturn(collection);
        dataextractEnvironmentVariables = dataExtractHelper.populateDataExtractEnvironmentVariables(productPackRequest , "1001", transactionId);
    }


    private void thenAssertIfVariablesAreCorrectlyPopulated(Map<String , String> map) {
        assertThat(map, IsMapContaining.hasEntry("username", dbUsername));
        assertThat(map, IsMapContaining.hasEntry("password", dbPassword));
        assertThat(map, IsMapContaining.hasEntry("database", dbName));
        assertThat(map, IsMapContaining.hasEntry("host", clusterUrl));
        assertThat(map, IsMapContaining.hasEntry("collection", collectionName));
        assertThat(map, IsMapContaining.hasEntry("accountName", accountName));
        assertThat(map, IsMapContaining.hasEntry("accountKey", accountKey));
        assertThat(map, IsMapContaining.hasEntry("endPointSuffix", endPointSuffix));
        assertThat(map, IsMapContaining.hasEntry("blobName", dataExtractStatus.getBlobName()));
        assertThat(map, IsMapContaining.hasEntry("containerName", containerName));
    }
}
