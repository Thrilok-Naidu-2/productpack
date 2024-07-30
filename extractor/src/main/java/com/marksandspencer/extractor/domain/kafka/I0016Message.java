package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;

@XStreamAlias("MnSDocument")
public class I0016Message {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        @XStreamAlias("IntegrationExtension")
        private IntegrationExtension integrationExtension;

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }

        public IntegrationExtension getIntegrationExtension() {
            return integrationExtension;
        }

        public void setIntegrationExtension(final IntegrationExtension integrationExtension) {
            this.integrationExtension = integrationExtension;
        }

    }

    public static class IntegrationExtension {

        @XStreamAlias("IDocNum")
        private String idocNum;

        public String getiDocNum() {
            return idocNum;
        }

        public void setiDocNum(final String idocNum) {
            this.idocNum = idocNum;
        }
    }

    public static class Payload {
        @XStreamAlias("ArticleHeader")
        private ArticleHeader articleHeader;

        public ArticleHeader getArticleHeader() {
            return articleHeader;
        }

        public void setArticleHeader(final ArticleHeader articleHeader) {
            this.articleHeader = articleHeader;
        }
    }

    public static class ArticleHeader {

        @XStreamImplicit(itemFieldName = "Article")
        private List<Article> article;

        public List<Article> getArticle() {
            return article;
        }

        public void setArticle(final List<Article> article) {
            this.article = article;
        }
    }

    public static class Article {

        @XStreamAlias("ArticleNo")
        private String articleNo;

        @XStreamAlias("ArticleCategory")
        private String articleCategory;

        @XStreamAlias("CreatedOn")
        private String createdOn;

        @XStreamAlias("CreationStatus")
        private String creationStatus;

        @XStreamImplicit(itemFieldName = "UOM")
        private List<Uom> uomList;

        @XStreamAlias("BaseUoM")
        private String baseUoM;

        @XStreamAlias("POUoM")
        private String poUoM;

        @XStreamAlias("AssortmentListType")
        private String assortmentListType;


        @XStreamImplicit(itemFieldName = "FoodsTrayWeight")
        private List<FoodsTrayWeight> foodsTrayWeight;

        public String getArticleNo() {
            return articleNo;
        }

        public void setArticleNo(final String articleNo) {
            this.articleNo = articleNo;
        }

        public String getArticleCategory() {
            return articleCategory;
        }

        public void setArticleCategory(final String articleCategory) {
            this.articleCategory = articleCategory;
        }

        public String getCreatedOn() {
            return createdOn;
        }

        public void setCreatedOn(final String createdOn) {
            this.createdOn = createdOn;
        }

        public String getCreationStatus() {
            return creationStatus;
        }

        public void setCreationStatus(final String creationStatus) {
            this.creationStatus = creationStatus;
        }

        public List<Uom> getUomList() {
            return uomList;
        }

        public void setUomList(final List<Uom> uomList) {
            this.uomList = uomList;
        }

        public String getBaseUoM() {
            return baseUoM;
        }

        public void setBaseUoM(final String baseUoM) {
            this.baseUoM = baseUoM;
        }

        public String getPoUoM() {
            return poUoM;
        }

        public void setPoUoM(final String poUoM) {
            this.poUoM = poUoM;
        }

        public String getAssortmentListType() {
            return assortmentListType;
        }

        public void setAssortmentListType(final String assortmentListType) {
            this.assortmentListType = assortmentListType;
        }

        public List<FoodsTrayWeight> getFoodsTrayWeight() {
            return foodsTrayWeight;
        }

        public void setFoodsTrayWeight(final List<FoodsTrayWeight> foodsTrayWeight) {
            this.foodsTrayWeight = foodsTrayWeight;
        }

    }

    public static class Ean {
        @XStreamAlias("IntlArticleNo")
        private String intlArticleNo;

        @XStreamAlias("IntlArticleNoCat")
        private String intlArticleNoCat;

        public String getIntlArticleNo() {
            return intlArticleNo;
        }

        public void setIntlArticleNo(final String intlArticleNo) {
            this.intlArticleNo = intlArticleNo;
        }

        public String getIntlArticleNoCat() {
            return intlArticleNoCat;
        }

        public void setIntlArticleNoCat(final String intlArticleNoCat) {
            this.intlArticleNoCat = intlArticleNoCat;
        }

    }

    public static class Uom {

        @XStreamImplicit(itemFieldName = "EAN")
        private List<Ean> ean;

        @XStreamAlias("UoM")
        private String uomName;

        @XStreamAlias("Length")
        private String length;

        @XStreamAlias("Height")
        private String height;

        @XStreamAlias("Width")
        private String width;

        @XStreamAlias("UoDISO")
        private String uoDiso;

        @XStreamAlias("Volume")
        private String volume;

        @XStreamAlias("VolumeUOMISO")
        private String volumeUoMiso;

        @XStreamAlias("GrossWeight")
        private String grossWeight;

        @XStreamAlias("WeightUoMISO")
        private String weightUoMiso;

        @XStreamAlias("UoMToBaseUoMNumerator")
        private String uomToBaseUoMNumerator;

        @XStreamAlias("MainIntlArticleNo")
        private String mainIntlArticleNo;

        public List<Ean> getEan() {
            return ean;
        }

        public void setEan(final List<Ean> ean) {
            this.ean = ean;
        }

        public String getUomName() {
            return uomName;
        }

        public void setUomName(final String uomName) {
            this.uomName = uomName;
        }

        public String getLength() {
            return length;
        }

        public void setLength(String length) {
            this.length = length;
        }

        public String getHeight() {
            return height;
        }

        public void setHeight(String height) {
            this.height = height;
        }

        public String getWidth() {
            return width;
        }

        public void setWidth(String width) {
            this.width = width;
        }

        public String getUoDiso() {
            return uoDiso;
        }

        public void setUoDiso(String uoDiso) {
            this.uoDiso = uoDiso;
        }

        public String getVolume() {
            return volume;
        }

        public void setVolume(String volume) {
            this.volume = volume;
        }

        public String getVolumeUoMiso() {
            return volumeUoMiso;
        }

        public void setVolumeUoMiso(String volumeUoMiso) {
            this.volumeUoMiso = volumeUoMiso;
        }

        public String getGrossWeight() {
            return grossWeight;
        }

        public void setGrossWeight(String grossWeight) {
            this.grossWeight = grossWeight;
        }

        public String getWeightUoMiso() {
            return weightUoMiso;
        }

        public void setWeightUoMiso(String weightUoMiso) {
            this.weightUoMiso = weightUoMiso;
        }

        public String getUomToBaseUoMNumerator() {
            return uomToBaseUoMNumerator;
        }

        public void setUomToBaseUoMNumerator(final String uomToBaseUoMNumerator) {
            this.uomToBaseUoMNumerator = uomToBaseUoMNumerator;
        }

        public String getMainIntlArticleNo() {
            return mainIntlArticleNo;
        }

        public void setMainIntlArticleNo(String mainIntlArticleNo) {
            this.mainIntlArticleNo = mainIntlArticleNo;
        }
    }

    public static class FoodsTrayWeight {

        @XStreamAlias("VendorNetWeight")
        private String vendorNetWeight;

        @XStreamAlias("VendorGrossWeight")
        private String vendorGrossWeight;

        @XStreamAlias("StartDate")
        public String startDate;

        @XStreamAlias("EndDate")
        public String endDate;

        public String getVendorNetWeight() {
            return vendorNetWeight;
        }

        public void setVendorNetWeight(final String vendorNetWeight) {
            this.vendorNetWeight = vendorNetWeight;
        }

        public String getVendorGrossWeight() {
            return vendorGrossWeight;
        }

        public void setVendorGrossWeight(final String vendorGrossWeight) {
            this.vendorGrossWeight = vendorGrossWeight;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(final String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(final String endDate) {
            this.endDate = endDate;
        }
    }


    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }

}