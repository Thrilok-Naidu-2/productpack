package com.marksandspencer.dataextract.domain;


import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.enumconverters.EnumCustomConvertable;
import com.marksandspencer.utils.enumconverters.EnumMapping;
import com.marksandspencer.utils.logging.LoggingConstants;

public class ProductPackEnums {

    public enum TradeItemFormat implements EnumCustomConvertable {
        INNER_PACK("InnerPack"),
        OUTER_PACK("OuterPack"),
        DISPLAY_PACK("DisplayPack"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;

        TradeItemFormat(final String value) {
            this.value = value;
        }

        /**
         * Map the string values of TradeItemFormat types to the enum.
         *
         * @param value
         *         string name of the tradeItemFormat
         * @return enum matching the TradeItemFormat tradeItemFormat
         */
        //@JsonCreator
        public static TradeItemFormat fromValue(final String value) {
            return EnumMapping.getEnum(TradeItemFormat.class, value);
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }
    }

    public enum BarcodeType implements EnumCustomConvertable {

        BRANDED_OUTER_PACKS("brandedOuterPacks"),
        MANDS_OUTER_PACKS("mandsOuterPacks"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private String value;

        BarcodeType(final String value) {
            this.value = value;
        }

        //@JsonCreator
        public static BarcodeType fromValue(final String value) {
            return EnumMapping.getEnum(BarcodeType.class, value);
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

    }
}
