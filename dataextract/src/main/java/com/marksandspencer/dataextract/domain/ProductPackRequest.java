package com.marksandspencer.dataextract.domain;

public class ProductPackRequest {

    private String url;

    private String dbQuery;

    private String allowDiskUse;

    private String extractName = "";

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDbQuery() {
        return dbQuery;
    }

    public void setDbQuery(String dbQuery) {
        this.dbQuery = dbQuery;
    }

    public String getAllowDiskUse() {
        return allowDiskUse;
    }

    public void setAllowDiskUse(String allowDiskUse) {
        this.allowDiskUse = allowDiskUse;
    }

    public String getExtractName() {
        return extractName;
    }

    public void setExtractName(String extractName) {
        this.extractName = extractName;
    }
}
