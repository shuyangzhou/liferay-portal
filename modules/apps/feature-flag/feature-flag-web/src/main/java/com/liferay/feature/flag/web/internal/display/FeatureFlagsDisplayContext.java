/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.feature.flag.web.internal.display;

import com.liferay.feature.flag.web.internal.model.FeatureFlagDisplay;
import com.liferay.frontend.taglib.clay.servlet.taglib.display.context.ManagementToolbarDisplayContext;
import com.liferay.portal.kernel.dao.search.SearchContainer;

/**
 * @author Drew Brokke
 */
public class FeatureFlagsDisplayContext {

	public String getDescription() {
		return _description;
	}

	public ManagementToolbarDisplayContext
		getManagementToolbarDisplayContext() {

		return _managementToolbarDisplayContext;
	}

	public SearchContainer<FeatureFlagDisplay> getSearchContainer() {
		return _searchContainer;
	}

	public String getTitle() {
		return _title;
	}

	public void setDescription(String description) {
		_description = description;
	}

	public void setManagementToolbarDisplayContext(
		ManagementToolbarDisplayContext managementToolbarDisplayContext) {

		_managementToolbarDisplayContext = managementToolbarDisplayContext;
	}

	public void setSearchContainer(
		SearchContainer<FeatureFlagDisplay> searchContainer) {

		_searchContainer = searchContainer;
	}

	public void setTitle(String title) {
		_title = title;
	}

	private String _description;
	private ManagementToolbarDisplayContext _managementToolbarDisplayContext;
	private SearchContainer<FeatureFlagDisplay> _searchContainer;
	private String _title;

}