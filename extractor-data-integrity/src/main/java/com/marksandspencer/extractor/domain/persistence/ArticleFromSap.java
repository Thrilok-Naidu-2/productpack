package com.marksandspencer.extractor.domain.persistence;

import java.time.Instant;
import java.util.List;

public class ArticleFromSap {

    private String idocNumber;

    private Instant createdTimeStamp;

    private List<String> articles;

    private String productId;

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(final Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }

    public List<String> getArticles() {
        return articles;
    }

    public void setArticles(final List<String> articles) {
        this.articles = articles;
    }

    @Override
    public String toString() {
        return "ArticleFromSap{"
                + "idocNumber='" + idocNumber + '\''
                + ", createdTimeStamp=" + createdTimeStamp
                + ", articles=" + articles
                + '}';
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }
}
