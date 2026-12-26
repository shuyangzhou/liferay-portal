/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.util;

import com.liferay.portal.kernel.model.PortletCategory;
import com.liferay.portal.kernel.util.WebKeys;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author Brian Wing Shun Chan
 */
public class WebAppPool {

	public static Object get(Long webAppId, String key) {
		Map<String, Object> map = _webAppPool.computeIfAbsent(
			webAppId, absentWebAppId -> new ConcurrentHashMap<>());

		return map.computeIfAbsent(
			key,
			absentKey -> {
				if (Objects.equals(WebKeys.PORTLET_CATEGORY, absentKey)) {
					return new PortletCategory();
				}

				return null;
			});
	}

	public static Object remove(Long webAppId, String key) {
		Map<String, Object> map = _webAppPool.get(webAppId);

		if (map == null) {
			return null;
		}

		return map.remove(key);
	}

	private static final ConcurrentMap<Long, Map<String, Object>> _webAppPool =
		new ConcurrentHashMap<>();

}