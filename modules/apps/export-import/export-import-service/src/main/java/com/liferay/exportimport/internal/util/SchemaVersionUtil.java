/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.exportimport.internal.util;

import com.liferay.exportimport.constants.ExportImportConstants;
import com.liferay.portal.kernel.plugin.Version;
import com.liferay.portal.kernel.util.GetterUtil;

import java.util.Objects;

/**
 * @author Shuyang Zhou
 */
public class SchemaVersionUtil {

	public static boolean isCompatible(String importSchemaVersion) {
		Version currentVersion = Version.getInstance(
			ExportImportConstants.EXPORT_IMPORT_SCHEMA_VERSION);
		Version importVersion = Version.getInstance(importSchemaVersion);

		if (!Objects.equals(
				currentVersion.getMajor(), importVersion.getMajor())) {

			return false;
		}

		int currentMinorVersion = GetterUtil.getInteger(
			currentVersion.getMinor(), -1);
		int importMinorVersion = GetterUtil.getInteger(
			importVersion.getMinor(), -1);

		if (((currentMinorVersion == -1) && (importMinorVersion == -1)) ||
			(currentMinorVersion < importMinorVersion)) {

			return false;
		}

		return true;
	}

}