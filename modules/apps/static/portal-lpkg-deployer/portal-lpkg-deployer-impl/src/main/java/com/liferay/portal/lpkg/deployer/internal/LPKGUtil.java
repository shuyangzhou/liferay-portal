/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.lpkg.deployer.internal;

import java.io.IOException;
import java.io.InputStream;

import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * @author Shuyang Zhou
 */
public class LPKGUtil {

	public static Properties getMarketplaceProperties(ZipFile zipFile)
		throws IOException {

		ZipEntry zipEntry = zipFile.getEntry("liferay-marketplace.properties");

		if (zipEntry == null) {
			return null;
		}

		Properties properties = new Properties();

		try (InputStream inputStream = zipFile.getInputStream(zipEntry)) {
			properties.load(inputStream);
		}

		return properties;
	}

}