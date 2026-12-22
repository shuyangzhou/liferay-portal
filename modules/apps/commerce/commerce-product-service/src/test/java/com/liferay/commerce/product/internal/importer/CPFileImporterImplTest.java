/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.importer;

import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.dynamic.data.mapping.service.DDMStructureLocalService;
import com.liferay.dynamic.data.mapping.service.DDMTemplateLocalService;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;
import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.kernel.util.TimeZoneUtil;
import com.liferay.portal.model.impl.RoleImpl;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import java.lang.reflect.InvocationHandler;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPFileImporterImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCreateJournalArticlesClosesTemplate() throws Exception {
		JSONFactoryUtil jsonFactoryUtil = new JSONFactoryUtil();

		jsonFactoryUtil.setJSONFactory(new JSONFactoryImpl());

		CPFileImporterImpl cpFileImporterImpl = new CPFileImporterImpl();

		_setService(
			DDMStructureLocalService.class, cpFileImporterImpl,
			"_ddmStructureLocalService",
			(proxy, method, args) -> _newProxyInstance(
				DDMStructure.class, (proxy2, method2, args2) -> 0L));
		_setService(
			DDMTemplateLocalService.class, cpFileImporterImpl,
			"_ddmTemplateLocalService", (proxy, method, args) -> null);
		_setService(
			JournalArticleLocalService.class, cpFileImporterImpl,
			"_journalArticleLocalService",
			(proxy, method, args) -> {
				String methodName = method.getName();

				if (methodName.equals("fetchArticle")) {
					return null;
				}

				return _newProxyInstance(
					JournalArticle.class,
					(proxy2, method2, args2) -> {
						if (method2.getReturnType() == long.class) {
							return 0L;
						}

						return null;
					});
			});
		_setService(
			Portal.class, cpFileImporterImpl, "_portal",
			(proxy, method, args) -> 0L);
		_setService(
			ResourcePermissionLocalService.class, cpFileImporterImpl,
			"_resourcePermissionLocalService", (proxy, method, args) -> null);
		_setService(
			RoleLocalService.class, cpFileImporterImpl, "_roleLocalService",
			(proxy, method, args) -> new RoleImpl());

		ServiceContext serviceContext = new ServiceContext() {

			@Override
			public Locale getLocale() {
				return LocaleUtil.US;
			}

		};

		serviceContext.setTimeZone(TimeZoneUtil.GMT);

		Set<String> closedNames = new HashSet<>();

		cpFileImporterImpl.createJournalArticles(
			JSONUtil.put(
				JSONUtil.put(
					"articleId", "ARTICLE"
				).put(
					"ddmTemplateKey", "TEMPLATE"
				).put(
					"permissions",
					JSONUtil.put(
						JSONUtil.put("roleName", RandomTestUtil.randomString()))
				)),
			new ClassLoader() {

				@Override
				public InputStream getResourceAsStream(String name) {
					return new ByteArrayInputStream(name.getBytes()) {

						@Override
						public void close() {
							closedNames.add(name);
						}

					};
				}

			},
			"dependencies/", serviceContext);

		Assert.assertEquals(
			SetUtil.fromArray(
				"dependencies/ARTICLE.xml", "dependencies/TEMPLATE.ftl"),
			closedNames);
	}

	private <T> T _newProxyInstance(
		Class<T> clazz, InvocationHandler invocationHandler) {

		return (T)ProxyUtil.newProxyInstance(
			clazz.getClassLoader(), new Class<?>[] {clazz}, invocationHandler);
	}

	private <T> void _setService(
		Class<T> clazz, CPFileImporterImpl cpFileImporterImpl, String fieldName,
		InvocationHandler invocationHandler) {

		ReflectionTestUtil.setFieldValue(
			cpFileImporterImpl, fieldName,
			_newProxyInstance(clazz, invocationHandler));
	}

}