package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.util.I0016MessageCreator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Collections;


public class ParserUtilsTest {

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsWrongFormat() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle("aaaa")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsEmpty() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle("")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsNull() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle(null)));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsSpaceValue() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle(" ")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsMixedCharacters() {
        assertFalse(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle("s1s1s1s1")));
    }

    @Test
    public void testArticleShouldBeSavedIfArticleNumberIsCorrectValue() {
        assertTrue(ParserUtils.articleShouldBeSaved(I0016MessageCreator.createBareMinimumArticle("909008098090")));
    }

    @Test
    public void testArticleShouldBeDeletedByCreationStatus() {
        assertTrue(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByStatus("08")));
    }

    @Test
    public void testArticleShouldNotBeDeletedByCreationStatus() {
        assertFalse(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByStatus("05")));
    }

    @Test
    public void testArticleShouldNotBeDeletedWithUPC() {
        assertFalse(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByUPC(I0016MessageCreator.setUomList())));
    }

    @Test
    public void testArticleShouldBeDeletedWithUPCRemoved() {
        assertTrue(ParserUtils.articleShouldBeDeleted(
                I0016MessageCreator.createBareMinimumArticleForDeletionByUPC(Collections.emptyList())));
    }
}
