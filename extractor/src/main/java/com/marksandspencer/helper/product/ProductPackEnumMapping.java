package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.enums.BarcodeEnum;
import com.marksandspencer.extractor.domain.enums.BarcodeType;
import com.marksandspencer.extractor.domain.enums.TradeItemFormat;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.springframework.stereotype.Component;

import static com.marksandspencer.utils.enumconverters.EnumMapping.putEnumValues;

@Component
public class ProductPackEnumMapping implements EnumMapping {

    public void initializeEnumValues() {

        putEnumValues(TradeItemFormat.values());

        putEnumValues(BarcodeType.values());

        putEnumValues(BarcodeEnum.values());

    }
}