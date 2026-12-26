/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.analytics.settings.rest.internal.client.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author Riccardo Ferrari
 */
public class AnalyticsDataSource {

	public Long getId() {
		return _id;
	}

	@JsonProperty("groupIds")
	public Long[] getSiteIds() {
		return _siteIds;
	}

	public void setId(Long id) {
		_id = id;
	}

	public void setSiteIds(Long[] siteIds) {
		_siteIds = siteIds;
	}

	private Long _id;
	private Long[] _siteIds;

}