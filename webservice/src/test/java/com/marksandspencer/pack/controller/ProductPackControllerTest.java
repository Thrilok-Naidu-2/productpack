package com.marksandspencer.pack.controller;

import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import com.marksandspencer.pack.exception.NoPackFoundException;
import com.marksandspencer.pack.factory.ProductPackFactory;
import com.marksandspencer.pack.service.ProductPackService;
import com.marksandspencer.pack.validation.ProductPackValidationService;
import com.marksandspencer.utils.files.FileUtils;
import com.mongodb.MongoException;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductPackControllerTest {

    private static final String PRODUCT_ID = "1235";

    private static final String TRADE_ITEM_FORMAT = "InnerPack";

    private static final String PACK_SERVICE_PATH = "/api/packs/";

    private static final String PATH = PACK_SERVICE_PATH + "v1/details";

    private static final String PACK_FILTER_PATH = PACK_SERVICE_PATH + "v1/ids";

    private static final String LISTING_PATH = PACK_SERVICE_PATH + "v1/listing";

    private static final String PARAMETER_PRODUCT_ID = "productId";

    private static final String PARAMETER_TRADE_ITEM_FORMAT = "tradeItemFormat";

    private static final String CONTRACT_RAML_PATH = "contract/raml";

    private static final String CONTRACT_RAML_RESPONSES_PATH = CONTRACT_RAML_PATH + "/responses";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PARAMETER_ASSORTMENT_LIST_TYPE = "assortmentListType";

    private static final String ASSORTMENT_LIST_TYPE = "dummyAssortmentType";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final String PRODUCT_PACKS_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-packs-200.schema.json";

    private static final String PRODUCT_PACKS_ID = "contract/raml/requests/requests-product-pack.example.json";

    private static final String PRODUCT_PACKS_FILTER_TRADE_ITEM_FORMAT_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-pack-filtered-by-tradeItemFormat-200.example.json";

    private static final String PRODUCT_PACK_LISTING_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "/get-product-packs-listings-paging-200.schema.json";

    private final List<ProductPack> defaultProductPack = ProductPackFactory.getProductPacksList();

    private final PageImpl<ProductPack> defaultProductList = ProductPackFactory.getProductPackList();

    @Mock
    ProductPackService productPackService;

    @Mock
    ProductPackValidationService productPackValidationService;

    @BeforeEach
    public void setup() {
        final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductPackController(productPackService, productPackValidationService))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
    }


    @Test
    public void shouldGetProductPacksByProductId() {
        when(productPackService.getPacksByProductId(PRODUCT_ID)).thenReturn(defaultProductPack);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PRODUCT_ID, PRODUCT_ID)
        .when()
                .get(PATH)
        .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCT_PACKS_200_SCHEMA_JSON));

        verify(productPackService, times(1)).getPacksByProductId(PRODUCT_ID);
    }

    @Test
    public void shouldGetProductPacksByProductIdFilteredByTradeItemFormat() {
        when(productPackService.getPacksByProductIds(ProductPackFactory.getProductPackIdsList(), TradeItemFormat.InnerPack)).thenReturn(defaultProductPack);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .body(FileUtils.getJsonFromFile(PRODUCT_PACKS_ID))
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_TRADE_ITEM_FORMAT, TRADE_ITEM_FORMAT)
                .when()
                .post(PACK_FILTER_PATH)
                .then()

                .statusCode(SC_OK)

                .body(matchesJsonSchemaInClasspath(PRODUCT_PACKS_FILTER_TRADE_ITEM_FORMAT_SCHEMA_JSON));

        verify(productPackService, times(1)).getPacksByProductIds(ProductPackFactory.getProductPackIdsList(), TradeItemFormat.InnerPack);
    }


    @Test
    public void shouldGetCustomErrorMessageForProductIdsWithWrongTradeItemFormat() {
        when(productPackService.getPacksByProductIds(ProductPackFactory.getProductPackIdsList(), TradeItemFormat.OuterPack)).thenThrow(new NoPackFoundException("No productPack found with id(s) matching tradeItemFormat" + ProductPackFactory.getProductPackIdsList().get(0)));

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .body(FileUtils.getJsonFromFile(PRODUCT_PACKS_ID))
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_TRADE_ITEM_FORMAT, TradeItemFormat.OuterPack)
                .when()
                .post(PACK_FILTER_PATH)
                .then()
                .statusCode(SC_NOT_FOUND);
        verify(productPackService, times(1)).getPacksByProductIds(ProductPackFactory.getProductPackIdsList(), TradeItemFormat.OuterPack);

    }

    @Test
    public void shouldGetProductPackByProductIdsWhenNoTradeItemFormatGiven() {
        when(productPackService.getPacksByProductIds(ProductPackFactory.getProductPackIdsList(), null)).thenReturn(defaultProductPack);

        given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .body(FileUtils.getJsonFromFile(PRODUCT_PACKS_ID))
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .post(PACK_FILTER_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCT_PACKS_200_SCHEMA_JSON));
        verify(productPackService, times(1)).getPacksByProductIds(ProductPackFactory.getProductPackIdsList(), null);
    }


    @Test
    public void shouldGet500ErrorWithCustomMessageOnGenericError() {
        when(productPackService.getPackByPackID("error_pack_id")).thenThrow(new MongoException("test for database exception"));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get("/api/packs/v1/id/{packId}", "error_pack_id")
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR)
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test
    public void shouldGetProductPackListingForJson() throws Exception {
        when(productPackService.getProductPacksListing(any(Pageable.class), anyString(), anyString(), anyString())).thenReturn(defaultProductList);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .queryParam("updatedFromDate", "18-18-2018")
                .queryParam("updatedToDate", "18-19-2018")
                .queryParam(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE)
                .when()
                .get(LISTING_PATH)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(PRODUCT_PACK_LISTING_200_SCHEMA_JSON));

        verify(productPackService, times(1)).getProductPacksListing(any(Pageable.class), anyString(), anyString(), anyString());
    }

    @Test
    public void shouldGetGenericInternalServerErrorFromCustomExceptionHandler() {
        String errorMessage = "test error message that should be hidden from client but logged";
        when(productPackService.getProductPacksListing(any(Pageable.class), anyString(), anyString(), anyString())).thenThrow(new MongoException(errorMessage));


        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAMETER_PAGE_NO, PAGE_NO)
                .queryParam(PARAMETER_PAGE_SIZE, PAGE_SIZE)
                .queryParam("updatedFromDate", "18-18-2018")
                .queryParam("updatedToDate", "18-19-2018")
                .when()
                .get(LISTING_PATH)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR)
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }
}
