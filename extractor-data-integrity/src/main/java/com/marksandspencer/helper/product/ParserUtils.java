package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.kafka.I0882Message;

/*
 * Utility File to hold all common business methods
 */
public class ParserUtils {

    private ParserUtils() {}

    public static final String SALES_SET = "10-Sales set";

    public static final String SINGLE_ARTICLE = "00-Single article";

    public static final String VARIANT_ARTICLE = "02-Variant";

    public static final String GENERIC_ARTICLE = "01-Generic article";

    public static final String PREPACK_ARTICLE = "11-Prepack";


    private static boolean mdHeaderNotEmpty(final I0882Message message) {
        return message.getPayload() != null
                && message.getPayload().getFranchiseDataSet() != null
                && message.getPayload().getFranchiseDataSet().getIdoc() != null
                && message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader() != null;
    }

    public static I0882Message.MdHeader getMdHeaderFromI0882Message(final I0882Message message) {
        if (mdHeaderNotEmpty(message)) {
            return message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader();
        } else {
            return null;
        }
    }

    public static boolean isArticleCategoryValidToProcess(String articleCategory) {
        return SALES_SET.equals(articleCategory) || SINGLE_ARTICLE.equals(articleCategory) || VARIANT_ARTICLE.equals(articleCategory) || GENERIC_ARTICLE.equals(articleCategory) || PREPACK_ARTICLE.equals(articleCategory);
    }

    public static String getMessageIDocNumber(final I0882Message message) {

        if (message.getPayload() != null
                && message.getPayload().getFranchiseDataSet() != null
                && message.getPayload().getFranchiseDataSet().getIdoc() != null
                && message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata() != null
                && message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum() != null) {
            return message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum();
        }
        return null;
    }
}
