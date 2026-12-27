/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.internal.search;

import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.SearchContext;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.search.filter.TermsFilter;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.wiki.service.WikiNodeService;

/**
 * @author Shuyang Zhou
 */
public class WikiNodeIdsFilterUtil {

	public static void addNodeIdsFilter(
		BooleanFilter contextBooleanFilter, SearchContext searchContext,
		WikiNodeService wikiNodeService) {

		long[] nodeIds = searchContext.getNodeIds();

		if (ArrayUtil.isEmpty(nodeIds)) {
			return;
		}

		TermsFilter nodesIdTermsFilter = new TermsFilter(Field.NODE_ID);

		for (long nodeId : nodeIds) {
			try {
				wikiNodeService.getNode(nodeId);
			}
			catch (Exception exception) {
				if (_log.isDebugEnabled()) {
					_log.debug("Unable to get wiki node " + nodeId, exception);
				}

				continue;
			}

			nodesIdTermsFilter.addValue(String.valueOf(nodeId));
		}

		if (!nodesIdTermsFilter.isEmpty()) {
			contextBooleanFilter.add(
				nodesIdTermsFilter, BooleanClauseOccur.MUST);
		}
	}

	private static final Log _log = LogFactoryUtil.getLog(
		WikiNodeIdsFilterUtil.class);

}