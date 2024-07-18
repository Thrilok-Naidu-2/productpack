package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.factory.ProductPackFactory;
import com.marksandspencer.extractor.repository.ProductPackRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class I0016DeletionParserTest {

    private static ProductPack EXPECTED_PRODUCT_PACK = ProductPackFactory.getDefaultProductPack();

    private static String CREATION_STATUS_TO_DELETE = "08";

    private static String CREATION_STATUS_TO_SAVE = "05";

    private I0016DeletionParser i0016DeletionParser = new I0016DeletionParser();

    private ProductPackRepository repository = mock(ProductPackRepository.class);

    private I0016Message message = createBareMinimumI0016Message();

    private List<String> deletionIds;


    @Test
    public void shouldNotParseForDeletionProductWithExpectedAttributes() {
        parseMessage();

        assertResponseIsEmpty();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithCreationStatusToDelete() {
        mockExistingProductPack(EXPECTED_PRODUCT_PACK);

        setMessageCreationStatus(CREATION_STATUS_TO_DELETE);

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithEmptyUPC() {

        setUPCEmpty();

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithEmptyEAN() {

        setEANEmpty();

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithOutArticleNo() {

        setEanIntlArticleNoNull();

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    @Test
    public void shouldParseForDeletionExistingProductWithInvalidArticleNoCat() {

        setInvalidInt1ArticleNoCat();

        parseMessage();

        assertResponseContainsOnlyExpectedProduct();
    }

    private void parseMessage() {
        deletionIds = i0016DeletionParser.parse(message);
    }

    private I0016Message createBareMinimumI0016Message() {
        final I0016Message message = new I0016Message();
        final I0016Message.Payload payload = new I0016Message.Payload();
        final I0016Message.ArticleHeader articleHeader = new I0016Message.ArticleHeader();
        final List<I0016Message.Article> articleList = new ArrayList<>();
        final I0016Message.Article article = createBareMinimumArticle();
        articleList.add(article);
        articleHeader.setArticle(articleList);
        payload.setArticleHeader(articleHeader);
        message.setPayload(payload);
        return message;
    }

    private I0016Message.Article createBareMinimumArticle() {
        final I0016Message.Article article = new I0016Message.Article();
        article.setArticleNo(EXPECTED_PRODUCT_PACK.getProductId());
        article.setCreationStatus(CREATION_STATUS_TO_SAVE);
        article.setUomList(createUomList());
        return article;
    }

    private List<I0016Message.Uom> createUomList() {
        final List<I0016Message.Uom> uomList = new ArrayList<>();
        final I0016Message.Uom uom = new I0016Message.Uom();
        final I0016Message.Ean ean = new I0016Message.Ean();
        ean.setIntlArticleNo("123456");
        ean.setIntlArticleNoCat("ZA");
        uom.setEan(Arrays.asList(ean));
        uomList.add(uom);
        return uomList;
    }

    private I0016Message.Article getArticleFromMessage() {
        return message.getPayload().getArticleHeader().getArticle().get(0);
    }

    private void setMessageCreationStatus(final String creationStatus) {
        final I0016Message.Article article = getArticleFromMessage();
        article.setCreationStatus(creationStatus);
    }

    private void setUPCEmpty() {
        final I0016Message.Article article = getArticleFromMessage();
        article.setUomList(Collections.emptyList());
    }

    private void setEANEmpty() {
        final I0016Message.Article article = getArticleFromMessage();
        article.getUomList().get(0).setEan(Collections.emptyList());
    }

    private void setEanIntlArticleNoNull() {
        final I0016Message.Article article = getArticleFromMessage();
        article.getUomList().get(0).getEan().get(0).setIntlArticleNo(null);
    }

    private void setInvalidInt1ArticleNoCat() {
        final I0016Message.Article article = getArticleFromMessage();
        article.getUomList().get(0).getEan().get(0).setIntlArticleNoCat("IIII");
    }

    private void mockExistingProductPack(final ProductPack productPack) {
        when(repository.findFirstByProductId(productPack.getProductId())).thenReturn(productPack);
    }

    private void assertResponseContainsOnlyExpectedProduct() {
        assertEquals(1, deletionIds.size());
        assertEquals(EXPECTED_PRODUCT_PACK.getProductId(), deletionIds.get(0));
    }

    private void assertResponseIsEmpty() {
        assertEquals(0, deletionIds.size());
    }
}
