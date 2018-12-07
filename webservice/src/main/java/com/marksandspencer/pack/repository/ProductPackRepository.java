package com.marksandspencer.pack.repository;

import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPackRepository extends MongoRepository<ProductPack, String>, ProductPackSearchRepository {

    List<ProductPack> findProductPacksByProductId(String productId);

    List<ProductPack> findProductPacksByProductIdInAndTradeItemFormat(List<String> productPackList, TradeItemFormat tradeItemFormat);

    ProductPack findProductPackByPackID(String packID);

    List<ProductPack> findProductPackByProductIdIn(List<String> productId);

}
