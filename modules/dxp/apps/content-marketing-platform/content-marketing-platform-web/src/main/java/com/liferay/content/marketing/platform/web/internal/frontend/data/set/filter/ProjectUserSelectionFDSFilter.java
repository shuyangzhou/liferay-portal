/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.marketing.platform.web.internal.frontend.data.set.filter;

import com.liferay.frontend.data.set.constants.FDSEntityFieldTypes;
import com.liferay.frontend.data.set.filter.BaseSelectionFDSFilter;
import com.liferay.frontend.data.set.filter.SelectionFDSFilterItem;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.model.User;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @author José Abelenda
 */
public class ProjectUserSelectionFDSFilter extends BaseSelectionFDSFilter {

	public ProjectUserSelectionFDSFilter(
		String id, String label, Set<User> users) {

		_id = id;
		_label = label;
		_users = users;
	}

	@Override
	public String getEntityFieldType() {
		return FDSEntityFieldTypes.INTEGER;
	}

	@Override
	public String getId() {
		return _id;
	}

	@Override
	public String getLabel() {
		return _label;
	}

	@Override
	public List<SelectionFDSFilterItem> getSelectionFDSFilterItems(
		Locale locale) {

		return TransformUtil.transform(
			_users,
			user -> new SelectionFDSFilterItem(
				user.getFullName(), user.getUserId()));
	}

	private final String _id;
	private final String _label;
	private final Set<User> _users;

}