/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.item.selector.web.internal.util;

import com.liferay.fragment.constants.FragmentConstants;
import com.liferay.fragment.item.selector.FragmentEntryItemSelectorCriterion;
import com.liferay.fragment.model.FragmentEntry;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.SetUtil;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * @author Shuyang Zhou
 */
public class FragmentEntryInputTypeUtil {

	public static boolean isMatchingInputTypes(
		FragmentEntry fragmentEntry,
		FragmentEntryItemSelectorCriterion fragmentEntryItemSelectorCriterion) {

		Set<String> inputTypes =
			fragmentEntryItemSelectorCriterion.getInputTypes();

		if (SetUtil.isEmpty(inputTypes)) {
			return true;
		}

		if (!Objects.equals(
				fragmentEntry.getType(), FragmentConstants.TYPE_INPUT)) {

			return false;
		}

		try {
			JSONObject typeOptionsJSONObject = JSONFactoryUtil.createJSONObject(
				fragmentEntry.getTypeOptions());

			Set<String> fieldTypes = JSONUtil.toStringSet(
				typeOptionsJSONObject.getJSONArray("fieldTypes"));

			return SetUtil.isNotEmpty(
				SetUtil.intersect(fieldTypes, new HashSet<>(inputTypes)));
		}
		catch (JSONException jsonException) {
			_log.error(jsonException);

			return false;
		}
	}

	private static final Log _log = LogFactoryUtil.getLog(
		FragmentEntryInputTypeUtil.class);

}