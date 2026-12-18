/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.initializer.extender.internal;

import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutConstants;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;
import com.liferay.portal.kernel.zip.ZipWriter;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.File;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author Shuyang Zhou
 */
public class SiteInitializerSerializerImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@BeforeClass
	public static void setUpClass() {
		JSONFactoryUtil jsonFactoryUtil = new JSONFactoryUtil();

		jsonFactoryUtil.setJSONFactory(new JSONFactoryImpl());
	}

	@Test
	public void testSerializeLayout() throws Exception {
		String typeSettings =
			"privateLayout=false\nurl=https://www.liferay.com/?a=b\n";

		Layout layout = (Layout)ProxyUtil.newProxyInstance(
			Layout.class.getClassLoader(), new Class<?>[] {Layout.class},
			(proxy, method, arguments) -> {
				String methodName = method.getName();

				if (methodName.equals("getType")) {
					return LayoutConstants.TYPE_URL;
				}

				if (methodName.equals("getTypeSettings")) {
					return typeSettings;
				}

				if (methodName.equals("getTypeSettingsProperties")) {
					return UnicodePropertiesBuilder.fastLoad(
						typeSettings
					).build();
				}

				Class<?> returnType = method.getReturnType();

				if (returnType == boolean.class) {
					return false;
				}

				if (returnType == int.class) {
					return 0;
				}

				return null;
			});

		Map<String, String> entries = new HashMap<>();

		ReflectionTestUtil.invoke(
			new SiteInitializerSerializerImpl(), "_serializeLayout",
			new Class<?>[] {Layout.class, String.class, ZipWriter.class},
			layout, "layouts/test",
			new ZipWriter(
				new File(
					temporaryFolder.getRoot(), RandomTestUtil.randomString())) {

				@Override
				public void addEntry(String name, String s) {
					entries.put(name, s);
				}

			});

		JSONObject jsonObject = JSONFactoryUtil.createJSONObject(
			entries.get("site-initializer/layouts/test/page.json"));

		JSONArray jsonArray = jsonObject.getJSONArray("typeSettings");

		Map<String, String> typeSettingsMap = new HashMap<>();

		for (int i = 0; i < jsonArray.length(); i++) {
			JSONObject typeSettingJSONObject = jsonArray.getJSONObject(i);

			typeSettingsMap.put(
				typeSettingJSONObject.getString("key"),
				typeSettingJSONObject.getString("value"));
		}

		Assert.assertEquals(
			HashMapBuilder.put(
				"privateLayout", "false"
			).put(
				"url", "https://www.liferay.com/?a=b"
			).build(),
			typeSettingsMap);
	}

	@Rule
	public final TemporaryFolder temporaryFolder = new TemporaryFolder();

}