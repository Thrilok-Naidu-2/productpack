package com.marksandspencer.pack.repository;


import com.marksandspencer.pack.domain.ProductPack;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Optional;

public interface ProductPackSearchRepository {

    Page<ProductPack> listProductPackByLastUpdatedSource(Optional<Instant> updatedFrom, final Optional<Instant> updatedTo, final Pageable pageable);

}
