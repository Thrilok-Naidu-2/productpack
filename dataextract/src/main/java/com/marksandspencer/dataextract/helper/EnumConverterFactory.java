package com.marksandspencer.dataextract.helper;

import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class EnumConverterFactory implements ConverterFactory<String, EnumCustomConvertable> {
    private static class StringToEnumConverter<T extends EnumCustomConvertable>
            implements Converter<String, T> {

        private Class<T> enumType;

        public StringToEnumConverter(Class<T> enumType) {
            this.enumType = enumType;
        }

        public T convert(String source) {
            if (source == null) {
                return  null;
            }
            return EnumMapping.getEnum(this.enumType, source.trim());
        }
    }

    @Override
    public <T extends EnumCustomConvertable> Converter<String, T> getConverter(
            Class<T> targetType) {
        return new StringToEnumConverter(targetType);
    }
}