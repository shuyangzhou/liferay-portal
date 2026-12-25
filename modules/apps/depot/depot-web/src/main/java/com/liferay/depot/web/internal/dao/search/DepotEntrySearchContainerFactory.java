/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.depot.web.internal.dao.search;

import com.liferay.depot.constants.DepotConstants;
import com.liferay.depot.model.DepotEntry;
import com.liferay.depot.search.DepotEntrySearch;
import com.liferay.depot.service.DepotEntryService;
import com.liferay.item.selector.criteria.group.criterion.GroupItemSelectorCriterion;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.reflect.ReflectionUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.search.BooleanClause;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.BooleanQuery;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Hits;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.search.IndexerRegistryUtil;
import com.liferay.portal.kernel.search.SearchContext;
import com.liferay.portal.kernel.search.SearchException;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.search.filter.TermsFilter;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.util.comparator.GroupNameComparator;

import jakarta.portlet.PortletRequest;
import jakarta.portlet.PortletResponse;
import jakarta.portlet.PortletURL;

import java.util.List;
import java.util.Objects;

/**
 * @author Roberto Díaz
 */
public class DepotEntrySearchContainerFactory {

	public static DepotEntrySearch create(
			DepotEntryService depotEntryService,
			GroupItemSelectorCriterion groupItemSelectorCriterion,
			Language language, PortletRequest portletRequest,
			PortletResponse portletResponse, PortletURL portletURL)
		throws PortalException {

		if (Validator.isNull(ParamUtil.getString(portletRequest, "keywords")) &&
			!groupItemSelectorCriterion.isIncludeAllVisibleGroups()) {

			return _createGroupConnectedDepotEntrySearch(
				depotEntryService,
				groupItemSelectorCriterion.getDepotEntryType(), language,
				portletRequest, portletResponse, portletURL);
		}

		return create(
			depotEntryService, groupItemSelectorCriterion.getDepotEntryType(),
			language, portletRequest, portletResponse, portletURL);
	}

	public static DepotEntrySearch create(
			DepotEntryService depotEntryService, int depotEntryType,
			Language language, PortletRequest portletRequest,
			PortletResponse portletResponse, PortletURL portletURL)
		throws PortalException {

		DepotEntrySearch depotEntrySearch = new DepotEntrySearch(
			portletRequest, portletResponse, portletURL, "depotEntries");

		depotEntrySearch.setEmptyResultsMessage(
			language.get(
				portletRequest.getLocale(),
				_getEmptyResultsMessageKey(depotEntryType)));

		Hits hits = _search(depotEntrySearch, depotEntryType, portletRequest);
		int start = depotEntrySearch.getStart();

		depotEntrySearch.setResultsAndTotal(
			() -> {
				if (start == depotEntrySearch.getStart()) {
					return _getResults(depotEntryService, hits);
				}

				return _getResults(
					depotEntryService,
					_search(depotEntrySearch, depotEntryType, portletRequest));
			},
			hits.getLength());

		return depotEntrySearch;
	}

	private static DepotEntrySearch _createGroupConnectedDepotEntrySearch(
			DepotEntryService depotEntryService, int depotEntryType,
			Language language, PortletRequest portletRequest,
			PortletResponse portletResponse, PortletURL portletURL)
		throws PortalException {

		ThemeDisplay themeDisplay = (ThemeDisplay)portletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		DepotEntrySearch depotEntrySearch = new DepotEntrySearch(
			portletRequest, portletResponse, portletURL, "depotEntries");

		depotEntrySearch.setEmptyResultsMessage(
			language.get(
				portletRequest.getLocale(),
				_getEmptyResultsMessageKey(depotEntryType)));

		GroupNameComparator groupNameComparator = new GroupNameComparator(
			!_isDescending(depotEntrySearch), themeDisplay.getLocale());

		depotEntrySearch.setResultsAndTotal(
			ListUtil.sort(
				depotEntryService.getGroupConnectedDepotEntries(
					themeDisplay.getScopeGroupId(), depotEntryType,
					QueryUtil.ALL_POS, QueryUtil.ALL_POS),
				(depotEntry1, depotEntry2) -> {
					try {
						return groupNameComparator.compare(
							depotEntry1.getGroup(), depotEntry2.getGroup());
					}
					catch (PortalException portalException) {
						return ReflectionUtil.throwException(portalException);
					}
				}));

		return depotEntrySearch;
	}

	private static BooleanClause[] _getBooleanClauses() {
		BooleanQuery booleanQuery = new BooleanQuery();

		BooleanFilter booleanFilter = new BooleanFilter();

		TermsFilter termsFilter = new TermsFilter(Field.STAGING_GROUP);

		termsFilter.addValue("false");

		booleanFilter.add(termsFilter, BooleanClauseOccur.MUST);

		booleanQuery.setPreBooleanFilter(booleanFilter);

		return new BooleanClause[] {
			new BooleanClause<>(booleanQuery, BooleanClauseOccur.MUST)
		};
	}

	private static String _getEmptyResultsMessageKey(int depotEntryType) {
		if (depotEntryType == DepotConstants.TYPE_DESIGN_LIBRARY) {
			return "no-design-libraries-were-found";
		}

		if (depotEntryType == DepotConstants.TYPE_SPACE) {
			return "no-spaces-were-found";
		}

		return "no-asset-libraries-were-found";
	}

	private static List<DepotEntry> _getResults(
			DepotEntryService depotEntryService, Hits hits)
		throws PortalException {

		return TransformUtil.transformToList(
			hits.getDocs(),
			document -> depotEntryService.getDepotEntry(
				GetterUtil.getLong(document.get(Field.ENTRY_CLASS_PK))));
	}

	private static boolean _isDescending(DepotEntrySearch depotEntrySearch) {
		return Objects.equals(depotEntrySearch.getOrderByType(), "desc");
	}

	private static Hits _search(
			DepotEntrySearch depotEntrySearch, int depotEntryType,
			PortletRequest portletRequest)
		throws SearchException {

		SearchContext searchContext = new SearchContext();

		searchContext.setAttribute(Field.TYPE, depotEntryType);
		searchContext.setBooleanClauses(_getBooleanClauses());
		searchContext.setEnd(depotEntrySearch.getEnd());
		searchContext.setSorts(
			new Sort(Field.NAME, _isDescending(depotEntrySearch)));
		searchContext.setStart(depotEntrySearch.getStart());

		ThemeDisplay themeDisplay = (ThemeDisplay)portletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		searchContext.setCompanyId(themeDisplay.getCompanyId());

		String keywords = ParamUtil.getString(portletRequest, "keywords");

		if (Validator.isNotNull(keywords)) {
			searchContext.setKeywords(keywords);
		}

		Indexer<Object> indexer = IndexerRegistryUtil.getIndexer(
			DepotEntry.class.getName());

		return indexer.search(searchContext);
	}

}