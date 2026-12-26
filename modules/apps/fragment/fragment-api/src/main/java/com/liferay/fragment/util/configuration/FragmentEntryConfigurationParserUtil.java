/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.util.configuration;

import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.module.service.Snapshot;

import java.util.List;

/**
 * @author Lourdes Fernández Besada
 */
public class FragmentEntryConfigurationParserUtil {

	public static List<FragmentConfigurationField>
		getFragmentConfigurationFields(JSONObject configurationJSONObject) {

		FragmentEntryConfigurationParser fragmentEntryConfigurationParser =
			_fragmentEntryConfigurationParserSnapshot.get();

		return fragmentEntryConfigurationParser.getFragmentConfigurationFields(
			configurationJSONObject);
	}

	private static final Snapshot<FragmentEntryConfigurationParser>
		_fragmentEntryConfigurationParserSnapshot = new Snapshot<>(
			FragmentEntryConfigurationParserUtil.class,
			FragmentEntryConfigurationParser.class);

}