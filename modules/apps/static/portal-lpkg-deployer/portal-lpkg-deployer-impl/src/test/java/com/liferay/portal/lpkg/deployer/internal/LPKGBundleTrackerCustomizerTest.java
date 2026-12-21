/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.lpkg.deployer.internal;

import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import java.util.Properties;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleEvent;

/**
 * @author Shuyang Zhou
 */
public class LPKGBundleTrackerCustomizerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCleanTrackedBundles() throws IOException {
		Properties properties = new Properties();

		properties.setProperty("lpkg1", "location1");
		properties.setProperty("lpkg2", "location2");

		File dataFile = _createDataFile(properties);

		LPKGBundleTrackerCustomizer lpkgBundleTrackerCustomizer =
			_createLPKGBundleTrackerCustomizer(dataFile);

		lpkgBundleTrackerCustomizer.cleanTrackedBundles(
			new Bundle[] {_createBundle(null, Bundle.ACTIVE, "lpkg1")});

		properties = new Properties();

		try (InputStream inputStream = new FileInputStream(dataFile)) {
			properties.load(inputStream);
		}

		Assert.assertEquals(
			Collections.singletonMap("lpkg1", "location1"), properties);
	}

	@Test
	public void testModifiedBundle() throws IOException {
		Properties properties = new Properties();

		properties.setProperty("lpkg1", "");

		File dataFile = _createDataFile(properties);

		LPKGBundleTrackerCustomizer lpkgBundleTrackerCustomizer =
			_createLPKGBundleTrackerCustomizer(dataFile);

		Assert.assertTrue(dataFile.delete());

		Bundle bundle = _createBundle(null, Bundle.RESOLVED, "lpkg1");

		lpkgBundleTrackerCustomizer.modifiedBundle(
			bundle, new BundleEvent(BundleEvent.RESOLVED, bundle),
			new ArrayList<>());

		Assert.assertFalse(dataFile.exists());
	}

	@Rule
	public final TemporaryFolder temporaryFolder = new TemporaryFolder();

	private Bundle _createBundle(
		File dataFile, int state, String symbolicName) {

		return (Bundle)ProxyUtil.newProxyInstance(
			LPKGBundleTrackerCustomizerTest.class.getClassLoader(),
			new Class<?>[] {Bundle.class},
			(proxy, method, args) -> {
				String methodName = method.getName();

				if (Objects.equals(methodName, "getDataFile")) {
					return dataFile;
				}

				if (Objects.equals(methodName, "getState")) {
					return state;
				}

				if (Objects.equals(methodName, "getSymbolicName") ||
					Objects.equals(methodName, "toString")) {

					return symbolicName;
				}

				return null;
			});
	}

	private File _createDataFile(Properties properties) throws IOException {
		File dataFile = temporaryFolder.newFile();

		try (OutputStream outputStream = new FileOutputStream(dataFile)) {
			properties.store(outputStream, null);
		}

		return dataFile;
	}

	private LPKGBundleTrackerCustomizer _createLPKGBundleTrackerCustomizer(
		File dataFile) {

		Bundle bundle = _createBundle(dataFile, Bundle.ACTIVE, null);

		return new LPKGBundleTrackerCustomizer(
			(BundleContext)ProxyUtil.newProxyInstance(
				LPKGBundleTrackerCustomizerTest.class.getClassLoader(),
				new Class<?>[] {BundleContext.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "getBundle")) {
						return bundle;
					}

					return null;
				}),
			Collections.emptyMap(), Collections.emptySet());
	}

}