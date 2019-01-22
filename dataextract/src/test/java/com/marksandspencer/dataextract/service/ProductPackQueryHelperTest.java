package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.testutils.QueryFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;


@ExtendWith(MockitoExtension.class)
public class ProductPackQueryHelperTest {

    @InjectMocks
    ProductPackQueryHelper productPackQueryHelper;

    @Test
    public void testQueryForProductNodeList() {
        String actualQuery = whenProductPackQueryMethodInvoked();
        String expectedQuery = QueryFactory.getQueryForAllProductPacks();
        thenAsserDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    private void thenAsserDbQueryIsAsExpected(String expectedQuery, String actualQuery) {
        assertThat(actualQuery, is(expectedQuery));
    }

    private String whenProductPackQueryMethodInvoked() {
        return productPackQueryHelper.getQueryForAllProductPacks();
    }

}
