/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.js.loader.modules.extender.internal.resolution;

import com.liferay.frontend.js.loader.modules.extender.npm.NPMRegistry;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.Validator;

import java.util.Map;

/**
 * @author Rodolfo Roza Miranda
 */
public class BrowserModuleNameMapper {

	public static String mapModuleName(
		NPMRegistry npmRegistry, String moduleName,
		Map<String, String> dependenciesMap) {

		String mappedModuleName = moduleName;

		if (dependenciesMap != null) {
			mappedModuleName = _map(dependenciesMap, moduleName);
		}

		return npmRegistry.mapModuleName(mappedModuleName);
	}

	private static String _map(
		Map<String, String> dependenciesMap, String moduleName) {

		String mappedModuleName = dependenciesMap.get(moduleName);

		if (Validator.isNotNull(mappedModuleName)) {
			return mappedModuleName;
		}

		for (Map.Entry<String, String> entry : dependenciesMap.entrySet()) {
			String resolvedId = entry.getKey();

			if (moduleName.startsWith(resolvedId + StringPool.SLASH)) {
				return entry.getValue() +
					moduleName.substring(resolvedId.length());
			}
		}

		return moduleName;
	}

}