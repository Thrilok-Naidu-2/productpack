package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductPack;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class ProductPackExtractQueries implements DataExtractQueries<ProductPack> {

	private final ProductPackRepository productPackRepository;

	@Autowired
	public ProductPackExtractQueries(final ProductPackRepository productPackRepository) {
		this.productPackRepository = productPackRepository;
	}

	@Override
	public long count() {
		return productPackRepository.count();
	}

	@Override
	public Page<ProductPack> findAll(final Pageable pageable) {
		return productPackRepository.findAll(pageable);
	}
}
