package com.marksandspencer.pack.service;

import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.AssortmentListType;
import com.marksandspencer.pack.exception.ValidationException;
import com.marksandspencer.pack.factory.ProductPackFactory;
import com.marksandspencer.pack.helper.DateTimeExtractUtils;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.pack.service.impl.ProductPackServiceImpl;
import com.marksandspencer.pack.validation.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.number.OrderingComparison.greaterThanOrEqualTo;
import static org.hamcrest.number.OrderingComparison.lessThanOrEqualTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductPackServiceTest {

    private static final String PRODUCT_ID = "1235";

    private static final String DEFAULT_PRODUCT_ID = "1234";

    public static final String PACK_ID = "123123123123123123";

    private static final String LAST_UPDATED_SOURCE_ISO_DATE = "2018-01-01T18:05:22.000Z";

    private static final String UPDATED_FROM_ISO_DATE = "2018-01-01";

    private static final String UPDATED_TO_ISO_DATE = "2018-01-02";

    private static final String ASSORTMENT_LIST_TYPE = "OUTLET";

    private static final String UPDATED_FROM_ISO_DATE_INVALID = "INVALID";

    private static final String UPDATED_TO_ISO_DATE_INVALID = "INVALID";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PageRequest defaultPageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);

    private final List<ProductPack> defaultProductPackList = ProductPackFactory.getProductPacksList();

    private final ProductPack defaultProductPack = ProductPackFactory.getProductPack();

    @Mock
    private ProductPackRepository productPackRepository = mock(ProductPackRepository.class);

    @Mock
    private ValidationService productPackValidationService = mock(ValidationService.class);

    private ProductPackService productPackService;


    @BeforeEach
    public void setup() {
        productPackService = new ProductPackServiceImpl(productPackRepository, productPackValidationService );
    }


    @Test
    public void shouldGetProductPacks() {
        when(productPackRepository.findProductPacksByProductId(PRODUCT_ID)).thenReturn(defaultProductPackList);

        final List<ProductPack> productPacks = productPackService.getPacksByProductId(PRODUCT_ID);

        assertEquals(defaultProductPackList, productPacks);

    }

    @Test
    public void shouldGetProductPackListingWhenUpdatedFromDateIsNull() {
        defaultProductPack.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProductPack.setAssortmentListType(AssortmentListType.OUTLET);
        final Page<ProductPack> pageProductPack = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.listProductPackByLastUpdatedSourceAndAssortmentListType(
                Optional.empty(),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest)).thenReturn(pageProductPack);

        final Page<ProductPack> listing = productPackService.getProductPacksListing(defaultPageRequest, null, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getPackID(), is(PACK_ID));
        assertThat(listing.getContent().get(0).getProductId(), is(DEFAULT_PRODUCT_ID));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));
    }

    @Test
    public void shouldThrowValidationExceptionForGetProductListingInvalidUpdatedFromDate() {
        Throwable exception = Assertions.assertThrows(ValidationException.class, () -> {
            productPackService.getProductPacksListing(defaultPageRequest, UPDATED_FROM_ISO_DATE_INVALID, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);
        } );
        Assertions.assertEquals(UPDATED_FROM_ISO_DATE_INVALID + " is an unsupported Date/DateTime Format. Only following ISO Formats are supported [yyyy-MM-dd, yyyy-MM-dd'T'HH:mm:ss.SSSZ].", exception.getMessage());
    }

    @Test
    public void shouldGetProductListingWhenUpdatedToDateIsNull() {
        defaultProductPack.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProductPack.setAssortmentListType(AssortmentListType.OUTLET);
        final Page<ProductPack> pageProductpack = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.listProductPackByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)),
                Optional.empty(),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest)).thenReturn(pageProductpack);

        final Page<ProductPack> listing = productPackService.getProductPacksListing(defaultPageRequest, UPDATED_FROM_ISO_DATE, null, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getPackID(), is(PACK_ID));
        assertThat(listing.getContent().get(0).getProductId(), is(DEFAULT_PRODUCT_ID));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)));
    }

    @Test
    public void shouldThrowValidationExceptionForGetProductListingInvalidUpdatedToDate() {
        Throwable exception = Assertions.assertThrows(ValidationException.class, () -> {
            productPackService.getProductPacksListing(defaultPageRequest, UPDATED_FROM_ISO_DATE, UPDATED_TO_ISO_DATE_INVALID, ASSORTMENT_LIST_TYPE);
        } );
        Assertions.assertEquals(UPDATED_TO_ISO_DATE_INVALID + " is an unsupported Date/DateTime Format. Only following ISO Formats are supported [yyyy-MM-dd, yyyy-MM-dd'T'HH:mm:ss.SSSZ].", exception.getMessage());
    }

    @Test
    public void shouldGetProductListingWhenAssortmentListTypeIsNull() {
        defaultProductPack.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        final Page<ProductPack> pageProduct = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.listProductPackByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.empty(),
                defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductPack> listing = productPackService.getProductPacksListing(defaultPageRequest, UPDATED_FROM_ISO_DATE, UPDATED_TO_ISO_DATE, null);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(DEFAULT_PRODUCT_ID));
        assertThat(listing.getContent().get(0).getPackID(), is(PACK_ID));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));
    }


    @Test
    public void shouldGetProductListingWhenAllOptionalParametersAreNull() {
        final Page<ProductPack> pageProduct = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.findAll(defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductPack> listing = productPackService.getProductPacksListing(defaultPageRequest, null, null, null);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(DEFAULT_PRODUCT_ID));
        assertThat(listing.getContent().get(0).getPackID(), is(PACK_ID));
    }

    @Test
    public void shouldGetProductListingWhenAllOptionalParametersAreProvided() {
        defaultProductPack.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProductPack.setAssortmentListType(AssortmentListType.OUTLET);
        final Page<ProductPack> pageProduct = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.listProductPackByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest)).thenReturn(pageProduct);

        final Page<ProductPack> listing = productPackService.getProductPacksListing(defaultPageRequest, UPDATED_FROM_ISO_DATE, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(DEFAULT_PRODUCT_ID));
        assertThat(listing.getContent().get(0).getPackID(), is(PACK_ID));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_FROM_ISO_DATE)));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));
    }

    @Test
    public void shouldGetProductListingWhenDateTimeIsProvidedInLastUpdatedDate() {

        defaultProductPack.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE));
        defaultProductPack.setAssortmentListType(AssortmentListType.OUTLET);
        final Page<ProductPack> pageProduct = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.listProductPackByLastUpdatedSourceAndAssortmentListType(
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE)),
                Optional.ofNullable(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)),
                Optional.ofNullable(ASSORTMENT_LIST_TYPE),
                defaultPageRequest))
                .thenReturn(pageProduct);

        final Page<ProductPack> listing = productPackService.getProductPacksListing(defaultPageRequest, LAST_UPDATED_SOURCE_ISO_DATE, UPDATED_TO_ISO_DATE, ASSORTMENT_LIST_TYPE);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(DEFAULT_PRODUCT_ID));
        assertThat(listing.getContent().get(0).getPackID(), is(PACK_ID));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), greaterThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(LAST_UPDATED_SOURCE_ISO_DATE)));
        assertThat(listing.getContent().get(0).getLastUpdatedSource(), lessThanOrEqualTo(DateTimeExtractUtils.getInstantFromParsedDate(UPDATED_TO_ISO_DATE)));

    }
}
