/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.users.admin.item.selector.web.internal.display.context;

import com.liferay.portal.kernel.dao.search.RowChecker;
import com.liferay.portal.kernel.service.UserLocalServiceUtil;
import com.liferay.users.admin.search.UserSearch;
import com.liferay.users.admin.search.UserSearchTerms;

import jakarta.portlet.PortletRequest;
import jakarta.portlet.PortletURL;

import java.util.LinkedHashMap;

/**
 * @author Shuyang Zhou
 */
public class UserSearchUtil {

	public static UserSearch getUserSearch(
		long companyId, PortletRequest portletRequest, PortletURL portletURL,
		RowChecker rowChecker, LinkedHashMap<String, Object> userParams) {

		UserSearch userSearch = new UserSearch(portletRequest, portletURL);

		UserSearchTerms userSearchTerms =
			(UserSearchTerms)userSearch.getSearchTerms();

		userSearch.setResultsAndTotal(
			() -> UserLocalServiceUtil.search(
				companyId, userSearchTerms.getKeywords(),
				userSearchTerms.getStatus(), userParams, userSearch.getStart(),
				userSearch.getEnd(), userSearch.getOrderByComparator()),
			UserLocalServiceUtil.searchCount(
				companyId, userSearchTerms.getKeywords(),
				userSearchTerms.getStatus(), userParams));

		userSearch.setRowChecker(rowChecker);

		return userSearch;
	}

}