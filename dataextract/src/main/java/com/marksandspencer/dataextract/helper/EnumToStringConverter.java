package com.marksandspencer.dataextract.helper;

import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.stereotype.Component;

@Component
@WritingConverter
public class EnumToStringConverter implements Converter<EnumCustomConvertable, String> {


    @Override
    public String convert(final EnumCustomConvertable source) {
        return source.value();
    }
}
