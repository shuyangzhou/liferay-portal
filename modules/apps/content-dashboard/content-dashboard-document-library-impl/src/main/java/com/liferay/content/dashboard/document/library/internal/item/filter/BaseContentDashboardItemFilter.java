/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.dashboard.document.library.internal.item.filter;

import com.liferay.content.dashboard.item.filter.ContentDashboardItemFilter;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemBuilder;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.util.HttpComponentsUtil;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Portal;

import jakarta.portlet.PortletResponse;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseContentDashboardItemFilter
	implements ContentDashboardItemFilter {

	public BaseContentDashboardItemFilter(
		HttpServletRequest httpServletRequest, Language language,
		Portal portal) {

		this.httpServletRequest = httpServletRequest;
		this.language = language;

		_portal = portal;
	}

	@Override
	public String getIcon() {
		return null;
	}

	@Override
	public List<String> getParameterValues() {
		return Arrays.asList(
			ParamUtil.getStringValues(httpServletRequest, getParameterName()));
	}

	@Override
	public Type getType() {
		return Type.SUBMENU;
	}

	@Override
	public String getURL() {
		return null;
	}

	protected DropdownItem getDropdownItem(String label, String value) {
		return DropdownItemBuilder.setActive(
			_isSelected(value)
		).setHref(
			_getURL(value)
		).setLabel(
			label
		).build();
	}

	protected final HttpServletRequest httpServletRequest;
	protected final Language language;

	private String _getURL(String value) {
		PortletResponse portletResponse =
			(PortletResponse)httpServletRequest.getAttribute(
				JavaConstants.JAKARTA_PORTLET_RESPONSE);

		String url = HttpComponentsUtil.removeParameter(
			_portal.getCurrentCompleteURL(httpServletRequest),
			portletResponse.getNamespace() + getParameterName());

		return HttpComponentsUtil.addParameter(
			url, portletResponse.getNamespace() + getParameterName(), value);
	}

	private boolean _isSelected(String value) {
		List<String> parameterValues = getParameterValues();

		if (ListUtil.isEmpty(parameterValues)) {
			return false;
		}

		return Objects.equals(parameterValues.get(0), value);
	}

	private final Portal _portal;

}