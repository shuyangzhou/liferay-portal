/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.users.admin.item.selector.web.internal;

import com.liferay.item.selector.ItemSelectorView;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.model.User;
import com.liferay.users.admin.item.selector.UserOrganizationItemSelectorCriterion;
import com.liferay.users.admin.item.selector.web.internal.display.context.UserOrganizationItemSelectorViewDisplayContext;

import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;

/**
 * @author Eudaldo Alonso
 */
@Component(service = ItemSelectorView.class)
public class UserOrganizationItemSelectorView
	extends BaseUserItemSelectorView<UserOrganizationItemSelectorCriterion> {

	@Override
	public Class<UserOrganizationItemSelectorCriterion>
		getItemSelectorCriterionClass() {

		return UserOrganizationItemSelectorCriterion.class;
	}

	@Override
	protected SearchContainer<User> getSearchContainer(
		HttpServletRequest httpServletRequest,
		UserOrganizationItemSelectorCriterion
			userOrganizationItemSelectorCriterion,
		PortletURL portletURL) {

		UserOrganizationItemSelectorViewDisplayContext
			userOrganizationItemSelectorViewDisplayContext =
				new UserOrganizationItemSelectorViewDisplayContext(
					httpServletRequest, portletURL,
					getRenderRequest(httpServletRequest),
					getRenderResponse(httpServletRequest),
					userOrganizationItemSelectorCriterion);

		return userOrganizationItemSelectorViewDisplayContext.
			getSearchContainer();
	}

}