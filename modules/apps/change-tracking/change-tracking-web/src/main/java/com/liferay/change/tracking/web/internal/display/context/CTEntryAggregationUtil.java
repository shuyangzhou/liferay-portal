/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.web.internal.display.context;

import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.model.CTEntryTable;
import com.liferay.change.tracking.service.CTEntryLocalServiceUtil;
import com.liferay.change.tracking.spi.display.CTDisplayRendererRegistry;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.util.CollatorUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.search.aggregation.Aggregation;
import com.liferay.portal.search.aggregation.AggregationResult;
import com.liferay.portal.search.aggregation.Aggregations;
import com.liferay.portal.search.aggregation.bucket.Bucket;
import com.liferay.portal.search.aggregation.bucket.FilterAggregation;
import com.liferay.portal.search.aggregation.bucket.FilterAggregationResult;
import com.liferay.portal.search.aggregation.bucket.TermsAggregation;
import com.liferay.portal.search.aggregation.bucket.TermsAggregationResult;
import com.liferay.portal.search.aggregation.metrics.TopHitsAggregation;
import com.liferay.portal.search.aggregation.metrics.TopHitsAggregationResult;
import com.liferay.portal.search.hits.SearchHit;
import com.liferay.portal.search.hits.SearchHits;
import com.liferay.portal.search.query.QueriesUtil;
import com.liferay.portal.search.searcher.SearchRequestBuilder;
import com.liferay.portal.search.searcher.SearchRequestBuilderFactory;
import com.liferay.portal.search.searcher.SearchResponse;
import com.liferay.portal.search.searcher.Searcher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * @author Shuyang Zhou
 */
public class CTEntryAggregationUtil {

	public static Map<Long, Map<Long, Integer>> getCTEntryCountsMap(
		long companyId, long ctCollectionId, boolean showHideable) {

		Map<Long, Map<Long, Integer>> ctEntryCountsMap = new HashMap<>();

		Aggregations aggregations = _aggregationsSnapshot.get();

		TermsAggregation termsAggregation = aggregations.terms(
			"sites", Field.GROUP_ID);

		termsAggregation.setMissing("-1");
		termsAggregation.setSize(10000);

		List<Long> modelClassNameIds = CTEntryLocalServiceUtil.dslQuery(
			DSLQueryFactoryUtil.selectDistinct(
				CTEntryTable.INSTANCE.modelClassNameId
			).from(
				CTEntryTable.INSTANCE
			).where(
				CTEntryTable.INSTANCE.ctCollectionId.eq(ctCollectionId)
			));

		List<Aggregation> filterAggregations = TransformUtil.transform(
			modelClassNameIds,
			modelClassNameId -> {
				FilterAggregation filterAggregation = aggregations.filter(
					modelClassNameId.toString(),
					QueriesUtil.term(
						"modelClassNameId", modelClassNameId.toString()));

				filterAggregation.addChildAggregation(termsAggregation);

				return filterAggregation;
			});

		SearchResponse searchResponse = _search(
			filterAggregations, companyId, ctCollectionId, showHideable);

		Map<String, AggregationResult> aggregationResultsMap =
			searchResponse.getAggregationResultsMap();

		for (AggregationResult aggregationResult :
				aggregationResultsMap.values()) {

			FilterAggregationResult filterAggregationResult =
				(FilterAggregationResult)aggregationResult;

			if (filterAggregationResult.getDocCount() == 0) {
				continue;
			}

			Map<Long, Integer> countsMap = new HashMap<>();

			TermsAggregationResult termsAggregationResult =
				(TermsAggregationResult)
					filterAggregationResult.getChildAggregationResult("sites");

			for (Bucket bucket : termsAggregationResult.getBuckets()) {
				countsMap.put(
					GetterUtil.getLong(bucket.getKey()),
					(int)bucket.getDocCount());
			}

			ctEntryCountsMap.put(
				GetterUtil.getLong(filterAggregationResult.getName()),
				countsMap);
		}

		return ctEntryCountsMap;
	}

	public static Map<Long, String> getSiteNamesMap(
		long companyId, long ctCollectionId, String languageId,
		boolean showHideable) {

		Aggregations aggregations = _aggregationsSnapshot.get();

		TopHitsAggregation topHitsAggregation = aggregations.topHits("names");

		String localizedGroupName = Field.getLocalizedName(
			languageId, "groupName");

		topHitsAggregation.setFetchSourceInclude(
			new String[] {"groupName", localizedGroupName});

		topHitsAggregation.setSize(1);

		TermsAggregation termsAggregation = aggregations.terms(
			"sites", Field.GROUP_ID);

		termsAggregation.addChildAggregation(topHitsAggregation);
		termsAggregation.setSize(10000);

		SearchResponse searchResponse = _search(
			Collections.singletonList(termsAggregation), companyId,
			ctCollectionId, showHideable);

		TermsAggregationResult termsAggregationResult =
			(TermsAggregationResult)searchResponse.getAggregationResult(
				"sites");

		if (termsAggregationResult == null) {
			return Collections.emptyMap();
		}

		Map<Long, String> siteNamesMap = new HashMap<>();

		for (Bucket bucket : termsAggregationResult.getBuckets()) {
			TopHitsAggregationResult topHitsAggregationResult =
				(TopHitsAggregationResult)bucket.getChildAggregationResult(
					"names");

			SearchHits searchHits = topHitsAggregationResult.getSearchHits();

			for (SearchHit searchHit : searchHits.getSearchHits()) {
				Map<String, Object> sourcesMap = searchHit.getSourcesMap();

				siteNamesMap.put(
					GetterUtil.getLong(bucket.getKey()),
					MapUtil.getString(
						sourcesMap, localizedGroupName,
						MapUtil.getString(sourcesMap, "groupName")));
			}
		}

		return _getSortedNamesMap(
			LocaleUtil.fromLanguageId(languageId), siteNamesMap);
	}

	public static Map<Long, String> getTypeNamesMap(
		Set<Long> classNameIds, Locale locale) {

		CTDisplayRendererRegistry ctDisplayRendererRegistry =
			_ctDisplayRendererRegistrySnapshot.get();

		Map<Long, String> typeNamesMap = new HashMap<>();

		for (long classNameId : classNameIds) {
			typeNamesMap.put(
				classNameId,
				GetterUtil.getString(
					ctDisplayRendererRegistry.getTypeName(locale, classNameId),
					String.valueOf(classNameId)));
		}

		return _getSortedNamesMap(locale, typeNamesMap);
	}

	private static Map<Long, String> _getSortedNamesMap(
		Locale locale, Map<Long, String> namesMap) {

		Map<Long, String> sortedNamesMap = new LinkedHashMap<>();

		List<Map.Entry<Long, String>> entries = new ArrayList<>(
			namesMap.entrySet());

		entries.sort(
			Map.Entry.comparingByValue(CollatorUtil.getInstance(locale)));

		for (Map.Entry<Long, String> entry : entries) {
			sortedNamesMap.put(entry.getKey(), entry.getValue());
		}

		return sortedNamesMap;
	}

	private static SearchResponse _search(
		List<Aggregation> aggregations, long companyId, long ctCollectionId,
		boolean showHideable) {

		SearchRequestBuilderFactory searchRequestBuilderFactory =
			_searchRequestBuilderFactorySnapshot.get();

		SearchRequestBuilder searchRequestBuilder =
			searchRequestBuilderFactory.builder(
			).companyId(
				companyId
			).emptySearchEnabled(
				true
			).entryClassNames(
				CTEntry.class.getName()
			).size(
				0
			).withSearchContext(
				searchContext -> {
					searchContext.setAttribute(
						"ctCollectionId", ctCollectionId);
					searchContext.setAttribute("showHideable", showHideable);
				}
			);

		for (Aggregation aggregation : aggregations) {
			searchRequestBuilder.addAggregation(aggregation);
		}

		Searcher searcher = _searcherSnapshot.get();

		return searcher.search(searchRequestBuilder.build());
	}

	private CTEntryAggregationUtil() {
	}

	private static final Snapshot<Aggregations> _aggregationsSnapshot =
		new Snapshot<>(CTEntryAggregationUtil.class, Aggregations.class);
	private static final Snapshot<CTDisplayRendererRegistry>
		_ctDisplayRendererRegistrySnapshot = new Snapshot<>(
			CTEntryAggregationUtil.class, CTDisplayRendererRegistry.class);
	private static final Snapshot<SearchRequestBuilderFactory>
		_searchRequestBuilderFactorySnapshot = new Snapshot<>(
			CTEntryAggregationUtil.class, SearchRequestBuilderFactory.class);
	private static final Snapshot<Searcher> _searcherSnapshot = new Snapshot<>(
		CTEntryAggregationUtil.class, Searcher.class);

}