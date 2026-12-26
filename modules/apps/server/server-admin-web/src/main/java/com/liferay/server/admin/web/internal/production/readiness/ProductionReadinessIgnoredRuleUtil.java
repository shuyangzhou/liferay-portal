/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.server.admin.web.internal.production.readiness;

import com.liferay.portal.configuration.metatype.bnd.util.ConfigurableUtil;
import com.liferay.portal.configuration.module.configuration.ConfigurationProviderUtil;
import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.util.HashMapDictionary;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.server.admin.web.internal.configuration.ProductionReadinessConfiguration;

import java.util.Set;

import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;

/**
 * @author Lily Chi
 */
public class ProductionReadinessIgnoredRuleUtil {

	public static synchronized void addIgnoredRule(String ruleKey)
		throws Exception {

		Set<String> ignoredRules = getIgnoredRules();

		if (!ignoredRules.add(ruleKey)) {
			return;
		}

		_saveIgnoredRules(ignoredRules);
	}

	public static Set<String> getIgnoredRules() throws Exception {
		ConfigurationAdmin configurationAdmin =
			_configurationAdminSnapshot.get();

		Configuration[] configurations = configurationAdmin.listConfigurations(
			"(service.pid=" + ProductionReadinessConfiguration.class.getName() +
				")");

		ProductionReadinessConfiguration productionReadinessConfiguration =
			ConfigurableUtil.createConfigurable(
				ProductionReadinessConfiguration.class,
				(configurations != null) ? configurations[0].getProperties() :
					new HashMapDictionary<>());

		return SetUtil.fromArray(
			productionReadinessConfiguration.ignoredRules());
	}

	public static synchronized void removeIgnoredRule(String ruleKey)
		throws Exception {

		Set<String> ignoredRules = getIgnoredRules();

		if (!ignoredRules.remove(ruleKey)) {
			return;
		}

		if (ignoredRules.isEmpty()) {
			ConfigurationProviderUtil.deleteSystemConfiguration(
				ProductionReadinessConfiguration.class);
		}
		else {
			_saveIgnoredRules(ignoredRules);
		}
	}

	private static void _saveIgnoredRules(Set<String> ignoredRules)
		throws Exception {

		ConfigurationProviderUtil.saveSystemConfiguration(
			ProductionReadinessConfiguration.class,
			HashMapDictionaryBuilder.<String, Object>put(
				"ignoredRules", ignoredRules.toArray(new String[0])
			).build());
	}

	private static final Snapshot<ConfigurationAdmin>
		_configurationAdminSnapshot = new Snapshot<>(
			ProductionReadinessIgnoredRuleUtil.class, ConfigurationAdmin.class);

}