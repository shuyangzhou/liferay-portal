/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.initializer.extender.internal;

import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutConstants;
import com.liferay.portal.kernel.service.LayoutLocalServiceWrapper;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.zip.ZipWriter;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.File;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
	public void testSerializeLayouts() throws Exception {
		Layout childLayout = _createLayout(3, "Child");
		Layout firstLayout = _createLayout(1, "First");
		Layout secondLayout = _createLayout(2, "Second");

		SiteInitializerSerializerImpl siteInitializerSerializerImpl =
			new SiteInitializerSerializerImpl();

		ReflectionTestUtil.setFieldValue(
			siteInitializerSerializerImpl, "_layoutLocalService",
			new LayoutLocalServiceWrapper() {

				@Override
				public List<Layout> getLayouts(
					long groupId, boolean privateLayout, long parentLayoutId) {

					if (privateLayout) {
						return Collections.emptyList();
					}

					if (parentLayoutId ==
							LayoutConstants.DEFAULT_PARENT_LAYOUT_ID) {

						return Arrays.asList(firstLayout, secondLayout);
					}

					if (parentLayoutId == firstLayout.getLayoutId()) {
						return Collections.singletonList(childLayout);
					}

					return Collections.emptyList();
				}

			});

		Set<String> names = new HashSet<>();

		ReflectionTestUtil.invoke(
			siteInitializerSerializerImpl, "_serializeLayouts",
			new Class<?>[] {long.class, String.class, ZipWriter.class},
			RandomTestUtil.randomLong(), "layouts",
			new ZipWriter(
				new File(
					temporaryFolder.getRoot(), RandomTestUtil.randomString())) {

				@Override
				public void addEntry(String name, String s) {
					names.add(name);
				}

			});

		Assert.assertEquals(
			SetUtil.fromArray(
				"site-initializer/layouts/first/child/page.json",
				"site-initializer/layouts/first/page.json",
				"site-initializer/layouts/second/page.json"),
			names);
	}

	@Rule
	public final TemporaryFolder temporaryFolder = new TemporaryFolder();

	private Layout _createLayout(long layoutId, String name) {
		return (Layout)ProxyUtil.newProxyInstance(
			Layout.class.getClassLoader(), new Class<?>[] {Layout.class},
			(proxy, method, arguments) -> {
				String methodName = method.getName();

				if (methodName.equals("getLayoutId")) {
					return layoutId;
				}

				if (methodName.equals("getName")) {
					return name;
				}

				if (methodName.equals("getType")) {
					return LayoutConstants.TYPE_PORTLET;
				}

				Class<?> returnType = method.getReturnType();

				if (returnType == boolean.class) {
					return false;
				}

				if (returnType == int.class) {
					return 0;
				}

				if (returnType == long.class) {
					return 0L;
				}

				return null;
			});
	}

}