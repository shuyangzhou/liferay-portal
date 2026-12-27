/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.users.admin.item.selector.web.internal;

import com.liferay.item.selector.ItemSelectorView;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.model.User;
import com.liferay.users.admin.item.selector.UserSiteMembershipItemSelectorCriterion;
import com.liferay.users.admin.item.selector.web.internal.display.context.UserSiteMembershipItemSelectorViewDisplayContext;

import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;

/**
 * @author Eudaldo Alonso
 */
@Component(service = ItemSelectorView.class)
public class UserSiteMembershipItemSelectorView
	extends BaseUserItemSelectorView<UserSiteMembershipItemSelectorCriterion> {

	@Override
	public Class<UserSiteMembershipItemSelectorCriterion>
		getItemSelectorCriterionClass() {

		return UserSiteMembershipItemSelectorCriterion.class;
	}

	@Override
	protected SearchContainer<User> getSearchContainer(
		HttpServletRequest httpServletRequest,
		UserSiteMembershipItemSelectorCriterion
			userSiteMembershipItemSelectorCriterion,
		PortletURL portletURL) {

		UserSiteMembershipItemSelectorViewDisplayContext
			userSiteMembershipItemSelectorViewDisplayContext =
				new UserSiteMembershipItemSelectorViewDisplayContext(
					httpServletRequest, portletURL,
					getRenderRequest(httpServletRequest),
					getRenderResponse(httpServletRequest),
					userSiteMembershipItemSelectorCriterion);

		return userSiteMembershipItemSelectorViewDisplayContext.
			getUserSearchContainer();
	}

}