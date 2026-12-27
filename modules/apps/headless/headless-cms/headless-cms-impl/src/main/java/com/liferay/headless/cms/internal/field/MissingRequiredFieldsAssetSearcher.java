/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.cms.internal.field;

import com.liferay.headless.cms.internal.util.CMSSearchUtil;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.search.query.BooleanQuery;
import com.liferay.portal.search.query.QueriesUtil;
import com.liferay.portal.search.searcher.SearchRequestBuilder;
import com.liferay.portal.search.searcher.SearchRequestBuilderFactory;
import com.liferay.portal.search.searcher.SearchResponse;
import com.liferay.portal.search.searcher.Searcher;
import com.liferay.portal.vulcan.pagination.Pagination;

/**
 * @author Mikel Lorza
 */
public class MissingRequiredFieldsAssetSearcher {

	public MissingRequiredFieldsAssetSearcher(
		Searcher searcher,
		SearchRequestBuilderFactory searchRequestBuilderFactory) {

		_searcher = searcher;
		_searchRequestBuilderFactory = searchRequestBuilderFactory;
	}

	public long getCount(long companyId, Long[] groupIds) {
		SearchResponse searchResponse = _searcher.search(
			_getSearchRequestBuilder(
				companyId, groupIds
			).size(
				0
			).build());

		return searchResponse.getCount();
	}

	public SearchResponse search(
		long companyId, Long[] groupIds, String languageId,
		Pagination pagination, String search, Sort[] sorts) {

		SearchRequestBuilder searchRequestBuilder = _getSearchRequestBuilder(
			companyId, groupIds);

		return CMSSearchUtil.search(
			languageId, pagination, search,
			searchRequestBuilder.addSelectedFieldNames(
				"missingRequiredFieldsCount"),
			_searcher, sorts);
	}

	private SearchRequestBuilder _getSearchRequestBuilder(
		long companyId, Long[] groupIds) {

		BooleanQuery booleanQuery = QueriesUtil.booleanQuery();

		booleanQuery.addFilterQueryClauses(
			CMSSearchUtil.getTermsQuery("cms_section", "contents", "files"),
			QueriesUtil.exists("missingRequiredFieldsCount"),
			QueriesUtil.term("rootDescendantNode", false));

		return CMSSearchUtil.getSearchRequestBuilder(
			booleanQuery, companyId, _searchRequestBuilderFactory
		).groupIds(
			ArrayUtil.toArray(groupIds)
		);
	}

	private final SearchRequestBuilderFactory _searchRequestBuilderFactory;
	private final Searcher _searcher;

}