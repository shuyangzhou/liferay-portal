/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.users.admin.item.selector.web.internal;

import com.liferay.item.selector.ItemSelectorView;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.model.User;
import com.liferay.users.admin.item.selector.UserOAuth2ItemSelectorCriterion;
import com.liferay.users.admin.item.selector.web.internal.display.context.UserOAuth2ItemSelectorViewDisplayContext;

import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;

/**
 * @author Eudaldo Alonso
 */
@Component(service = ItemSelectorView.class)
public class UserOAuth2ItemSelectorView
	extends BaseUserItemSelectorView<UserOAuth2ItemSelectorCriterion> {

	@Override
	public Class<UserOAuth2ItemSelectorCriterion>
		getItemSelectorCriterionClass() {

		return UserOAuth2ItemSelectorCriterion.class;
	}

	@Override
	protected SearchContainer<User> getSearchContainer(
		HttpServletRequest httpServletRequest,
		UserOAuth2ItemSelectorCriterion userOAuth2ItemSelectorCriterion,
		PortletURL portletURL) {

		UserOAuth2ItemSelectorViewDisplayContext
			userOAuth2ItemSelectorViewDisplayContext =
				new UserOAuth2ItemSelectorViewDisplayContext(
					httpServletRequest, portletURL,
					getRenderRequest(httpServletRequest));

		return userOAuth2ItemSelectorViewDisplayContext.
			getUserSearchContainer();
	}

	@Override
	protected boolean isMultipleSelection() {
		return false;
	}

}