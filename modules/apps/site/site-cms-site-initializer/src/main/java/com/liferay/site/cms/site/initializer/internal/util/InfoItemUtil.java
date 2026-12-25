/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.util;

import com.liferay.depot.model.DepotEntry;
import com.liferay.depot.service.DepotEntryLocalServiceUtil;
import com.liferay.info.constants.InfoDisplayWebKeys;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.model.ObjectEntryFolder;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.DateUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Date;
import java.util.Map;

/**
 * @author Roberto Díaz
 */
public class InfoItemUtil {

	public static String getDateValue(
		Date date, HttpServletRequest httpServletRequest,
		String infoFieldUniqueId, ThemeDisplay themeDisplay) {

		String restoredInfoFieldValue = _getRestoredInfoFieldValue(
			httpServletRequest, infoFieldUniqueId);

		if (restoredInfoFieldValue != null) {
			return restoredInfoFieldValue;
		}

		if (date == null) {
			return null;
		}

		return DateUtil.getDate(
			date, "yyyy-MM-dd'T'HH:mm", themeDisplay.getLocale(),
			themeDisplay.getTimeZone());
	}

	public static long getDepotEntryId(HttpServletRequest httpServletRequest) {
		Object object = httpServletRequest.getAttribute(
			InfoDisplayWebKeys.INFO_ITEM);

		DepotEntry depotEntry =
			object instanceof DepotEntry ? (DepotEntry)object : null;

		if (depotEntry == null) {
			depotEntry = DepotEntryLocalServiceUtil.fetchGroupDepotEntry(
				getGroupId(httpServletRequest));
		}

		if (depotEntry != null) {
			return depotEntry.getDepotEntryId();
		}

		return 0;
	}

	public static long getGroupId(HttpServletRequest httpServletRequest) {
		Object object = httpServletRequest.getAttribute(
			InfoDisplayWebKeys.INFO_ITEM);

		if (object instanceof DepotEntry depotEntry) {
			return depotEntry.getGroupId();
		}

		if (object instanceof ObjectEntry objectEntry) {
			return objectEntry.getGroupId();
		}

		if (object instanceof ObjectEntryFolder objectEntryFolder) {
			return objectEntryFolder.getGroupId();
		}

		return 0;
	}

	private static Map<String, Object> _getInfoFormParameterMap(
		HttpServletRequest httpServletRequest) {

		Map<String, Object> cachedMap =
			(Map<String, Object>)httpServletRequest.getAttribute(
				_INFO_FORM_PARAMETER_MAP);

		if (cachedMap != null) {
			return cachedMap;
		}

		for (String key : SessionMessages.keySet(httpServletRequest)) {
			if (!key.startsWith("infoFormParameterMap")) {
				continue;
			}

			Object value = SessionMessages.get(httpServletRequest, key);

			if (value instanceof Map map) {
				httpServletRequest.setAttribute(_INFO_FORM_PARAMETER_MAP, map);

				return map;
			}
		}

		return null;
	}

	private static String _getRestoredInfoFieldValue(
		HttpServletRequest httpServletRequest, String infoFieldUniqueId) {

		Map<String, Object> infoFormParameterMap = _getInfoFormParameterMap(
			httpServletRequest);

		if (infoFormParameterMap == null) {
			return null;
		}

		Object restoredValue = infoFormParameterMap.get(infoFieldUniqueId);

		if (restoredValue == null) {
			return null;
		}

		return String.valueOf(restoredValue);
	}

	private static final String _INFO_FORM_PARAMETER_MAP =
		InfoItemUtil.class.getName() + "#infoFormParameterMap";

}