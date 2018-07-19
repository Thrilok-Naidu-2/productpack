package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductPackConstants;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;

/*
 * Utility File to hold all common business methods
 */
public class ParserUtils {

    public static List<I0016Message.Article> getArticlesFromI0016Message(final I0016Message message) {
        List<I0016Message.Article> articles = Collections.emptyList();
        if (i0016MessageNotEmpty(message)) {
            final I0016Message.ArticleHeader articleHeader = message.getPayload().getArticleHeader();
            articles = getArticlesFromArticleHeader(articleHeader);
        }
        return articles;
    }

    private static List<I0016Message.Article> getArticlesFromArticleHeader(final I0016Message.ArticleHeader header) {
        final List<I0016Message.Article> articles = header.getArticle();
        return notEmptyCollection(articles) ? articles : Collections.emptyList();
    }

    /**
     * We want to only process certain category types. This has been defined by use cases.
     *
     * @param articleCategory
     * 		the category Id from the product.
     * @return true if the article should be processed
     */

    public static boolean isArticleCategoryToProcess(final String articleCategory) {
        return StringUtils.equals(articleCategory, "00")
                || StringUtils.equals(articleCategory, "02")
                || StringUtils.equals(articleCategory, "10");
    }

    public static boolean articleShouldBeSaved(final I0016Message.Article article) {
        return articleShouldBeSavedByCreationStatus(article) && articleShouldBeSavedByInternationalArticleNumber(article)
                && articleWithValidArticleNoShouldBeSaved(article);
    }

    public static boolean articleShouldBeDeleted(final I0016Message.Article article) {
        return articleShouldBeDeletedByCreationStatus(article) || articleShouldBeDeletedByInternationalArticleNumber(article);
    }

    private static boolean articleShouldBeDeletedByCreationStatus(final I0016Message.Article article) {
        return ProductPackConstants.STATUS_CODES_NOT_AVAILABLE.contains(article.getCreationStatus());
    }

    private static boolean articleShouldBeDeletedByInternationalArticleNumber(final I0016Message.Article article) {
        final List<I0016Message.Uom> uomList = article.getUomList();
        return uomList == null || uomList.isEmpty() || (uomList != null && uomList.stream().anyMatch(ParserUtils::uomShouldBeDeletedByInternationalArticleNumber));
    }

    private static boolean uomShouldBeDeletedByInternationalArticleNumber(final I0016Message.Uom uom) {
        final List<I0016Message.Ean> eanList = uom.getEan();
        return eanList == null || eanList.isEmpty() || (eanList != null && eanList.stream().anyMatch(ean -> ean.getIntlArticleNo() != null
                && ProductPackConstants.UPC_BARCODE_INTL_ARTICLE_LIST.contains(ean.getIntlArticleNo())));

    }

    private static boolean articleWithValidArticleNoShouldBeSaved(final I0016Message.Article article) {
        return article.getArticleNo() != null && article.getArticleNo().matches("\\d+");
    }

    private static boolean articleShouldBeSavedByCreationStatus(final I0016Message.Article article) {
        return ProductPackConstants.STATUS_CODES_AVAILABLE.contains(article.getCreationStatus());
    }

    private static boolean articleShouldBeSavedByInternationalArticleNumber(final I0016Message.Article article) {
        final List<I0016Message.Uom> uomList = article.getUomList();
        return uomList != null && uomList.stream().anyMatch(ParserUtils::uomShouldBeSavedByInternationalArticleNumber);
    }

    private static boolean uomShouldBeSavedByInternationalArticleNumber(final I0016Message.Uom uom) {
        final List<I0016Message.Ean> eanList = uom.getEan();
        return eanList != null && eanList.stream().anyMatch(ean -> ean.getIntlArticleNo() != null);
    }

    private static boolean i0016MessageNotEmpty(final I0016Message message) {
        return message.getPayload() != null
                && message.getPayload().getArticleHeader() != null
                && message.getPayload().getArticleHeader().getArticle() != null
                && message.getPayload().getArticleHeader().getArticle().size() > 0;
    }

}
