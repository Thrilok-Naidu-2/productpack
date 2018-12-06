package com.marksandspencer.pack.domain.wrappers.request;

import java.util.List;

public interface SearchableValues {
	String getSearchAttribute();

	List<String> getSearchValues();
}
