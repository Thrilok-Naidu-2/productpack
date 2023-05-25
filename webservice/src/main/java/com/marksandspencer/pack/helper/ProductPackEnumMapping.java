package com.marksandspencer.pack.helper;

import com.marksandspencer.pack.domain.enums.AssortmentListType;
import com.marksandspencer.pack.domain.enums.BarcodeType;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import static com.marksandspencer.utils.enumconverters.EnumMapping.putEnumValues;

@Component
public class ProductPackEnumMapping implements EnumMapping, InitializingBean {

    public void initializeEnumValues() {

        putEnumValues(TradeItemFormat.values());

        putEnumValues(BarcodeType.values());

        putEnumValues(AssortmentListType.values());

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initializeEnumValues();
    }
}