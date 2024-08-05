package com.marksandspencer.pack.domain;

import com.marksandspencer.pack.domain.enums.BarcodeType;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class BarcodeByType {

    @Schema(description = "Mapping  is from I0016/ArticleHeader/Article/UoM/EAN/IntlArticleNoCat where UoM is UnitDef and ZW, ZX, ZY, ZZ, ZU are gTIN. If IntlArticleNoCat ZW,ZX,ZY,ZZ then barcodeType = brandedOuterPacks. If IntlArticleNoCat is ZU then barcodeType = mandsOuterPacks ")
    private BarcodeType barcodeType;

    @Schema(description = "Defines the type of barcode - GTIN. Mapping  is from I0016/ArticleHeader/Article/UoM/EAN/IntlArticleNoCat where UoM is UnitDef and ZW, ZX, ZY, ZZ, ZU are gTIN ")
    private String outerPackGtin;

    public BarcodeType getBarcodeType() {
        return barcodeType;
    }

    public void setBarcodeType(final BarcodeType barcodeType) {
        this.barcodeType = barcodeType;
    }

    public String getOuterPackGtin() {
        return outerPackGtin;
    }

    public void setOuterPackGtin(final String outerPackGtin) {
        this.outerPackGtin = outerPackGtin;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof BarcodeByType)) {
            return false;
        }

        final BarcodeByType that = (BarcodeByType) o;

        return new EqualsBuilder()
                .append(getBarcodeType(), that.getBarcodeType())
                .append(getOuterPackGtin(), that.getOuterPackGtin())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(getBarcodeType())
                .append(getOuterPackGtin())
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("barcodeType", barcodeType)
                .append("outerPackGtin", outerPackGtin)
                .toString();
    }
}
