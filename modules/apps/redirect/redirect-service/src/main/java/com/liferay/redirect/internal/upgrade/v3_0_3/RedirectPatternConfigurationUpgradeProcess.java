/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.redirect.internal.upgrade.v3_0_3;

import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.upgrade.UpgradeProcess;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.redirect.constants.RedirectConstants;

import java.util.Dictionary;

import org.osgi.framework.Constants;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;

/**
 * @author Alicia García
 */
public class RedirectPatternConfigurationUpgradeProcess extends UpgradeProcess {

	public RedirectPatternConfigurationUpgradeProcess(
		ConfigurationAdmin configurationAdmin) {

		_configurationAdmin = configurationAdmin;
	}

	@Override
	protected void doUpgrade() throws Exception {
		Configuration[] configurations = _configurationAdmin.listConfigurations(
			String.format(
				"(%s=%s*)", Constants.SERVICE_PID,
				"com.liferay.redirect.internal.configuration." +
					"RedirectPatternConfiguration"));

		if (ArrayUtil.isEmpty(configurations)) {
			return;
		}

		for (Configuration configuration : configurations) {
			Dictionary<String, Object> properties =
				configuration.getProperties();

			if (properties == null) {
				continue;
			}

			String[] patternStrings = (String[])properties.get(
				"patternStrings");

			if (ArrayUtil.isEmpty(patternStrings)) {
				continue;
			}

			for (int index = 0; index < patternStrings.length; index++) {
				String patternString = StringUtil.trim(patternStrings[index]);

				String[] parts = patternString.split("\\s+", 3);

				if (parts.length != 2) {
					continue;
				}

				patternStrings[index] = StringBundler.concat(
					parts[0], StringPool.SPACE, parts[1], StringPool.SPACE,
					RedirectConstants.USER_AGENT_ALL);
			}

			properties.put("patternStrings", patternStrings);

			configuration.update(properties);
		}
	}

	private final ConfigurationAdmin _configurationAdmin;

}