package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import com.marksandspencer.extractor.util.I0016MessageCreator;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;


public class ParserUtilsTest {

    @Mock
    FilteredProductPack.FilteredIdWithReason filteredIdWithReason = new FilteredProductPack.FilteredIdWithReason();

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsWrongFormat() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle("aaaa"), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsEmpty() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle(""), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsNull() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle(null), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsSpaceValue() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle(" "), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsMixedCharacters() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle("s1s1s1s1"), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsCorrectValue() {
        assertTrue(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle("909008098090"), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldBeDeletedByCreationStatus() {
        assertTrue(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByStatus("08"), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldNotBeDeletedByCreationStatus() {
        assertFalse(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByStatus("05"), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldNotBeDeletedWithUpc() {
        assertFalse(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByUPC(I0016MessageCreator.setUomList()), filteredIdWithReason));
    }

    @Test
    public void testArticleShouldBeDeletedWithUpcRemoved() {
        assertTrue(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByUPC(Collections.emptyList()), filteredIdWithReason));
    }
}
