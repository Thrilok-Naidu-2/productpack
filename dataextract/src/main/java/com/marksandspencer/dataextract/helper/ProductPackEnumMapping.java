package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductPackEnums;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.springframework.stereotype.Component;

import static com.marksandspencer.utils.enumconverters.EnumMapping.putEnumValues;

@Component
public class ProductPackEnumMapping implements EnumMapping {

    public void initializeEnumValues() {

        putEnumValues(ProductPackEnums.TradeItemFormat.values());

        putEnumValues(ProductPackEnums.BarcodeType.values());

    }

}
