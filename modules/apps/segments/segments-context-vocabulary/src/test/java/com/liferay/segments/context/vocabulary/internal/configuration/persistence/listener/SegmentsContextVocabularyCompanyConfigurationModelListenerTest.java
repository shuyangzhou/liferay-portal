/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.context.vocabulary.internal.configuration.persistence.listener;

import com.liferay.portal.kernel.resource.bundle.ResourceBundleLoaderUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.ResourceBundleUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.segments.context.Context;
import com.liferay.segments.context.vocabulary.internal.configuration.SegmentsContextVocabularyCompanyConfiguration;

import java.util.Dictionary;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.Filter;
import org.osgi.framework.FrameworkUtil;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;

/**
 * @author Shuyang Zhou
 */
public class SegmentsContextVocabularyCompanyConfigurationModelListenerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@BeforeClass
	public static void setUpClass() {
		ResourceBundleLoaderUtil.setPortalResourceBundleLoader(
			locale -> ResourceBundleUtil.EMPTY_RESOURCE_BUNDLE);
	}

	@Test
	public void testOnBeforeSave() throws Exception {
		String assetVocabularyName = RandomTestUtil.randomString();
		long companyId = RandomTestUtil.randomLong();

		_setUpConfigurationAdmin(
			_getProperties(assetVocabularyName, companyId));

		_segmentsContextVocabularyCompanyConfigurationModelListener.
			onBeforeSave(
				RandomTestUtil.randomString(),
				_getProperties(assetVocabularyName, companyId + 1));

		try {
			_segmentsContextVocabularyCompanyConfigurationModelListener.
				onBeforeSave(
					RandomTestUtil.randomString(),
					_getProperties(RandomTestUtil.randomString(), companyId));

			Assert.fail();
		}
		catch (DuplicatedSegmentsContextVocabularyConfigurationModelListenerException
					duplicatedSegmentsContextVocabularyConfigurationModelListenerException) {
		}
	}

	private Dictionary<String, Object> _getProperties(
		String assetVocabularyName, long companyId) {

		return HashMapDictionaryBuilder.<String, Object>put(
			ConfigurationAdmin.SERVICE_FACTORYPID,
			SegmentsContextVocabularyCompanyConfiguration.class.getName() +
				".scoped"
		).put(
			"assetVocabularyName", assetVocabularyName
		).put(
			"companyId", companyId
		).put(
			"entityFieldName", Context.BROWSER
		).build();
	}

	private void _setUpConfigurationAdmin(
		Dictionary<String, Object> properties) {

		Configuration configuration = ProxyUtil.newDelegateProxyInstance(
			Configuration.class.getClassLoader(), Configuration.class,
			new Object() {

				public String getPid() {
					return RandomTestUtil.randomString();
				}

				public Dictionary<String, Object> getProperties() {
					return properties;
				}

			},
			null);

		ReflectionTestUtil.setFieldValue(
			_segmentsContextVocabularyCompanyConfigurationModelListener,
			"configurationAdmin",
			ProxyUtil.newDelegateProxyInstance(
				ConfigurationAdmin.class.getClassLoader(),
				ConfigurationAdmin.class,
				new Object() {

					public Configuration[] listConfigurations(
							String filterString)
						throws Exception {

						Filter filter = FrameworkUtil.createFilter(
							filterString);

						if (filter.match(properties)) {
							return new Configuration[] {configuration};
						}

						return null;
					}

				},
				null));
	}

	private final SegmentsContextVocabularyCompanyConfigurationModelListener
		_segmentsContextVocabularyCompanyConfigurationModelListener =
			new SegmentsContextVocabularyCompanyConfigurationModelListener();

}