package com.marksandspencer.extractor.factory.events;

import com.marksandspencer.extractor.domain.kafka.ProductPack;
import com.marksandspencer.extractor.domain.Id;

import com.marksandspencer.extractor.domain.kafka.RawProductPackEvent;

import com.marksandspencer.extractor.factory.PackFactory;


public class ProductPackInputEventFactory {

    private ProductPackInputEventFactory(){}

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";


    public static RawProductPackEvent buildInputEvent() {


        ProductPack productPack = PackFactory.getFullDocument();
        RawProductPackEvent rawProductPackEvent = new RawProductPackEvent();

        Id id = new Id();
        id.setData(ID);

        rawProductPackEvent.setId(id);
        rawProductPackEvent.setProductPack(productPack);

        return rawProductPackEvent;
    }

}
