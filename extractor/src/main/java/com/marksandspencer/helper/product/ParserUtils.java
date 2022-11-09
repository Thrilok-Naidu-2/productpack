package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.kafka.ProductPackConstants;
import com.marksandspencer.extractor.domain.persistence.FilteredProductPack;
import org.apache.commons.lang3.StringUtils;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

import java.util.Collections;
import java.util.List;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;

/*
 * Utility File to hold all common business methods
 */
public class ParserUtils {

    private static final String BARCODE_NOT_FOUND = "Article has no barcode.";

    private static final String NOT_VALID_ARTICLE = "Article number is not valid.";

    private static final String CATEGORY_MISMATCH = "Article category mismatch.";

    private static final String STATUS_CODE = "Article status code is 08.";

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

    public static boolean articleShouldBeSaved(final I0016Message.Article article, final FilteredProductPack.FilteredIdWithReason filteredIdWithReason) {
        return articleShouldBeSavedByCreationStatus(article, filteredIdWithReason) && articleHasUpcBarcode(article, filteredIdWithReason)
                && articleWithValidArticleNoShouldBeSaved(article, filteredIdWithReason);
    }

    public static boolean articleShouldBeDeleted(final I0016Message.Article article, final FilteredProductPack.FilteredIdWithReason filteredIdWithReason) {
        return articleShouldBeDeletedByCreationStatus(article, filteredIdWithReason) || !articleHasUpcBarcode(article, filteredIdWithReason);
    }

    private static boolean articleShouldBeDeletedByCreationStatus(final I0016Message.Article article, final FilteredProductPack.FilteredIdWithReason filteredIdWithReason) {
        if (ProductPackConstants.STATUS_CODES_DELETE.contains(article.getCreationStatus())) {
            filteredIdWithReason.setProductId(article.getArticleNo());
            filteredIdWithReason.setReason(STATUS_CODE);
            return true;
        } else {
            return false;
        }
    }

    private static boolean articleHasUpcBarcode(final I0016Message.Article article, final FilteredProductPack.FilteredIdWithReason filteredIdWithReason) {
        final List<I0016Message.Uom> uomList = article.getUomList();
        if (uomList != null && uomList.stream().anyMatch(ParserUtils::uomHasUpcBarcode)) {
            return true;
        } else {
            filteredIdWithReason.setProductId(article.getArticleNo());
            filteredIdWithReason.setReason(BARCODE_NOT_FOUND);
            return false;
        }
    }

    private static boolean uomHasUpcBarcode(final I0016Message.Uom uom) {
        final List<I0016Message.Ean> eanList = uom.getEan();
        return eanList != null && eanList.stream().anyMatch(ean -> isNotBlank(ean.getIntlArticleNo()) && ProductPackConstants.UPC_BARCODE_INTL_ARTICLE_NOCAT_LIST.contains(ean.getIntlArticleNoCat()));
    }

    private static boolean articleWithValidArticleNoShouldBeSaved(final I0016Message.Article article, final FilteredProductPack.FilteredIdWithReason filteredIdWithReason) {
        if (article.getArticleNo() != null && article.getArticleNo().matches("\\d+")) {
            return true;
        } else {
            filteredIdWithReason.setProductId(article.getArticleNo());
            filteredIdWithReason.setReason(NOT_VALID_ARTICLE);
            return false;
        }
    }

    private static boolean articleShouldBeSavedByCreationStatus(final I0016Message.Article article, final FilteredProductPack.FilteredIdWithReason filteredIdWithReason) {
        if (ProductPackConstants.STATUS_CODES_AVAILABLE.contains(article.getCreationStatus())) {
            return true;
        } else {
            filteredIdWithReason.setProductId(article.getArticleNo());
            filteredIdWithReason.setReason(STATUS_CODE);
            return false;
        }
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
