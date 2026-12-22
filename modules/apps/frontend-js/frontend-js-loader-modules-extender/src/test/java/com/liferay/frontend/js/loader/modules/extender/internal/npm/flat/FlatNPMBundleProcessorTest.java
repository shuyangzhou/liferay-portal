/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.js.loader.modules.extender.internal.npm.flat;

import com.liferay.frontend.js.loader.modules.extender.npm.JSBundle;
import com.liferay.frontend.js.loader.modules.extender.npm.JSModule;
import com.liferay.frontend.js.loader.modules.extender.npm.JSModuleAlias;
import com.liferay.frontend.js.loader.modules.extender.npm.JSPackage;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;

/**
 * @author Shuyang Zhou
 */
public class FlatNPMBundleProcessorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testProcess() throws Exception {
		_addEntry("/META-INF/resources/manifest.json", "{\"packages\": {}}");
		_addEntry(
			"/META-INF/resources/package.json",
			"{\"name\": \"root\", \"version\": \"1.0.0\"}");

		for (String version : new String[] {"1.0.1", "1.0.10", "1.0.11"}) {
			String location = "/META-INF/resources/node_modules/foo@" + version;

			_addEntry(
				location + "/lib/package.json", "{\"main\": \"main.js\"}");
			_addEntry(
				location + "/package.json",
				"{\"name\": \"foo\", \"version\": \"" + version + "\"}");
			_addEntry(
				location + "/x.js",
				"Liferay.Loader.define(\"foo@" + version +
					"/x\", [], function () {});");
		}

		FlatNPMBundleProcessor flatNPMBundleProcessor =
			new FlatNPMBundleProcessor();

		ExecutorService executorService = Executors.newSingleThreadExecutor();

		ReflectionTestUtil.setFieldValue(
			flatNPMBundleProcessor, "_executorService", executorService);

		ReflectionTestUtil.setFieldValue(
			flatNPMBundleProcessor, "_jsonFactory", new JSONFactoryImpl());

		try {
			JSBundle jsBundle = flatNPMBundleProcessor.process(_getBundle());

			Map<String, String> packages = new TreeMap<>();

			for (JSPackage jsPackage : jsBundle.getJSPackages()) {
				List<String> names = new ArrayList<>();

				for (JSModule jsModule : jsPackage.getJSModules()) {
					names.add(jsModule.getName());
				}

				for (JSModuleAlias jsModuleAlias :
						jsPackage.getJSModuleAliases()) {

					names.add(
						jsModuleAlias.getAlias() + "->" +
							jsModuleAlias.getModuleName());
				}

				Collections.sort(names);

				packages.put(
					jsPackage.getName() + StringPool.AT +
						jsPackage.getVersion(),
					names.toString());
			}

			Assert.assertEquals(
				"{foo@1.0.1=[lib->lib/main, x], foo@1.0.10=[lib->lib/main, " +
					"x], foo@1.0.11=[lib->lib/main, x], root@1.0.0=[]}",
				packages.toString());
		}
		finally {
			executorService.shutdownNow();
		}
	}

	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	private void _addEntry(String path, String content) throws Exception {
		_entries.put(
			path,
			new URL(
				"bundleentry", "1.fwk1", -1, path,
				new URLStreamHandler() {

					@Override
					protected URLConnection openConnection(URL url) {
						return new URLConnection(url) {

							@Override
							public void connect() {
							}

							@Override
							public InputStream getInputStream() {
								return new ByteArrayInputStream(
									content.getBytes(StandardCharsets.UTF_8));
							}

						};
					}

				}));
	}

	private Bundle _getBundle() throws Exception {
		File dataFolder = temporaryFolder.newFolder();

		BundleContext bundleContext = (BundleContext)ProxyUtil.newProxyInstance(
			BundleContext.class.getClassLoader(),
			new Class<?>[] {BundleContext.class},
			(proxy, method, arguments) -> new File(
				dataFolder, (String)arguments[0]));

		return (Bundle)ProxyUtil.newProxyInstance(
			Bundle.class.getClassLoader(), new Class<?>[] {Bundle.class},
			(proxy, method, arguments) -> {
				String methodName = method.getName();

				if (methodName.equals("findEntries")) {
					String suffix = StringPool.SLASH + arguments[1];

					if (suffix.startsWith("/*")) {
						suffix = suffix.substring(2);
					}

					List<URL> urls = new ArrayList<>();

					for (Map.Entry<String, URL> entry : _entries.entrySet()) {
						String path = entry.getKey();

						if (!path.endsWith(suffix)) {
							continue;
						}

						urls.add(entry.getValue());
					}

					return Collections.enumeration(urls);
				}

				if (methodName.equals("getBundleContext")) {
					return bundleContext;
				}

				if (methodName.equals("getBundleId")) {
					return 1L;
				}

				if (methodName.equals("getEntry")) {
					String path = (String)arguments[0];

					if (!path.startsWith(StringPool.SLASH)) {
						path = StringPool.SLASH + path;
					}

					return _entries.get(path);
				}

				if (methodName.equals("getLastModified")) {
					return 1L;
				}

				if (methodName.equals("toString")) {
					return "test bundle";
				}

				return null;
			});
	}

	private final Map<String, URL> _entries = new LinkedHashMap<>();

}