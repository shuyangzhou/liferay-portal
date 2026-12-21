/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.extender.internal.configuration;

import com.liferay.portal.kernel.configuration.Configuration;
import com.liferay.portal.kernel.configuration.ConfigurationFactory;
import com.liferay.portal.kernel.configuration.ConfigurationFactoryUtil;
import com.liferay.portal.kernel.security.permission.ResourceActions;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.net.URL;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.wiring.BundleWiring;

/**
 * @author Shuyang Zhou
 */
public class PortletConfigurationExtenderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_configurationFactory =
			ConfigurationFactoryUtil.getConfigurationFactory();

		ConfigurationFactoryUtil.setConfigurationFactory(
			(ConfigurationFactory)ProxyUtil.newProxyInstance(
				ConfigurationFactory.class.getClassLoader(),
				new Class<?>[] {ConfigurationFactory.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "getConfiguration") &&
						Objects.equals(args[1], "portlet")) {

						return ProxyUtil.newProxyInstance(
							Configuration.class.getClassLoader(),
							new Class<?>[] {Configuration.class},
							(configurationProxy, configurationMethod,
							 configurationArgs) -> {

								if (Objects.equals(
										configurationMethod.getName(), "get") &&
									Objects.equals(
										configurationArgs[0],
										PropsKeys.RESOURCE_ACTIONS_CONFIGS)) {

									return _RESOURCE_ACTIONS_CONFIGURATION;
								}

								throw new UnsupportedOperationException(
									configurationMethod.toString());
							});
					}

					throw new UnsupportedOperationException(method.toString());
				}));
	}

	@After
	public void tearDown() {
		ConfigurationFactoryUtil.setConfigurationFactory(_configurationFactory);
	}

	@Test
	public void testAddingBundle() throws Exception {
		List<Boolean> checkResourceActionsValues = new ArrayList<>();

		PortletConfigurationExtender portletConfigurationExtender1 =
			_createPortletConfigurationExtender(
				checkResourceActionsValues, Collections.emptyMap());

		_addingBundle(portletConfigurationExtender1);

		PortletConfigurationExtender portletConfigurationExtender2 =
			_createPortletConfigurationExtender(
				checkResourceActionsValues,
				ReflectionTestUtil.getFieldValue(
					portletConfigurationExtender1, "_refreshedURLTimestamps"));

		_addingBundle(portletConfigurationExtender2);

		Assert.assertEquals(
			Arrays.asList(true, true), checkResourceActionsValues);
	}

	private void _addingBundle(
		PortletConfigurationExtender portletConfigurationExtender) {

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				PortletConfigurationExtender.class.getName(),
				LoggerTestUtil.ERROR)) {

			ClassLoader classLoader = new ClassLoader() {

				@Override
				public URL getResource(String name) {
					if (Objects.equals(name, _RESOURCE_ACTIONS_CONFIGURATION)) {
						return PortletConfigurationExtenderTest.class.
							getResource("dependencies/resource-actions.xml");
					}

					return null;
				}

			};

			portletConfigurationExtender.addingBundle(
				(Bundle)ProxyUtil.newProxyInstance(
					Bundle.class.getClassLoader(),
					new Class<?>[] {Bundle.class},
					(proxy, method, args) -> {
						if (Objects.equals(method.getName(), "adapt") &&
							Objects.equals(args[0], BundleWiring.class)) {

							return ProxyUtil.newProxyInstance(
								BundleWiring.class.getClassLoader(),
								new Class<?>[] {BundleWiring.class},
								(bundleWiringProxy, bundleWiringMethod,
								 bundleWiringArgs) -> {

									if (Objects.equals(
											bundleWiringMethod.getName(),
											"getClassLoader")) {

										return classLoader;
									}

									throw new UnsupportedOperationException(
										bundleWiringMethod.toString());
								});
						}

						if (Objects.equals(method.getName(), "getHeaders")) {
							return HashMapDictionaryBuilder.put(
								"Liferay-Service", "true"
							).build();
						}

						if (Objects.equals(
								method.getName(), "getSymbolicName")) {

							return RandomTestUtil.randomString();
						}

						throw new UnsupportedOperationException(
							method.toString());
					}),
				null);

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"Unable to read resource actions config in " +
					PropsKeys.RESOURCE_ACTIONS_CONFIGS,
				logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.ERROR, logEntry.getPriority());
			Assert.assertSame(_exception, logEntry.getThrowable());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}
	}

	private PortletConfigurationExtender _createPortletConfigurationExtender(
		List<Boolean> checkResourceActionsValues,
		Map<String, Long> urlTimestamps) {

		PortletConfigurationExtender portletConfigurationExtender =
			new PortletConfigurationExtender();

		ReflectionTestUtil.setFieldValue(
			portletConfigurationExtender, "_bundleContext",
			ProxyUtil.newProxyInstance(
				BundleContext.class.getClassLoader(),
				new Class<?>[] {BundleContext.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "registerService")) {
						return null;
					}

					throw new UnsupportedOperationException(method.toString());
				}));
		ReflectionTestUtil.setFieldValue(
			portletConfigurationExtender, "_resourceActions",
			ProxyUtil.newProxyInstance(
				ResourceActions.class.getClassLoader(),
				new Class<?>[] {ResourceActions.class},
				(proxy, method, args) -> {
					if (Objects.equals(
							method.getName(), "populateModelResources") &&
						(args.length == 3)) {

						checkResourceActionsValues.add((Boolean)args[2]);

						throw _exception;
					}

					throw new UnsupportedOperationException(method.toString());
				}));
		ReflectionTestUtil.setFieldValue(
			portletConfigurationExtender, "_urlTimestamps", urlTimestamps);

		return portletConfigurationExtender;
	}

	private static final String _RESOURCE_ACTIONS_CONFIGURATION =
		"resource-actions/default.xml";

	private static final RuntimeException _exception = new RuntimeException();

	private ConfigurationFactory _configurationFactory;

}