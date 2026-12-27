/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.users.admin.item.selector.web.internal;

import com.liferay.item.selector.ItemSelectorCriterion;
import com.liferay.item.selector.ItemSelectorReturnType;
import com.liferay.item.selector.ItemSelectorView;
import com.liferay.item.selector.ItemSelectorViewDescriptorRenderer;
import com.liferay.item.selector.criteria.UUIDItemSelectorReturnType;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.util.JavaConstants;

import jakarta.portlet.PortletURL;
import jakarta.portlet.RenderRequest;
import jakarta.portlet.RenderResponse;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseUserItemSelectorView<T extends ItemSelectorCriterion>
	implements ItemSelectorView<T> {

	@Override
	public List<ItemSelectorReturnType> getSupportedItemSelectorReturnTypes() {
		return _supportedItemSelectorReturnTypes;
	}

	@Override
	public String getTitle(Locale locale) {
		return language.get(locale, "users");
	}

	@Override
	public void renderHTML(
			ServletRequest servletRequest, ServletResponse servletResponse,
			T itemSelectorCriterion, PortletURL portletURL,
			String itemSelectedEventName, boolean search)
		throws IOException, ServletException {

		HttpServletRequest httpServletRequest =
			(HttpServletRequest)servletRequest;

		itemSelectorViewDescriptorRenderer.renderHTML(
			httpServletRequest, servletResponse, itemSelectorCriterion,
			portletURL, itemSelectedEventName, search,
			new UserItemSelectorViewDescriptor(
				httpServletRequest, isMultipleSelection(),
				getSearchContainer(
					httpServletRequest, itemSelectorCriterion, portletURL)));
	}

	protected RenderRequest getRenderRequest(
		HttpServletRequest httpServletRequest) {

		return (RenderRequest)httpServletRequest.getAttribute(
			JavaConstants.JAKARTA_PORTLET_REQUEST);
	}

	protected RenderResponse getRenderResponse(
		HttpServletRequest httpServletRequest) {

		return (RenderResponse)httpServletRequest.getAttribute(
			JavaConstants.JAKARTA_PORTLET_RESPONSE);
	}

	protected abstract SearchContainer<User> getSearchContainer(
		HttpServletRequest httpServletRequest, T itemSelectorCriterion,
		PortletURL portletURL);

	protected boolean isMultipleSelection() {
		return true;
	}

	@Reference
	protected ItemSelectorViewDescriptorRenderer<T>
		itemSelectorViewDescriptorRenderer;

	@Reference
	protected Language language;

	private static final List<ItemSelectorReturnType>
		_supportedItemSelectorReturnTypes = Collections.singletonList(
			new UUIDItemSelectorReturnType());

}