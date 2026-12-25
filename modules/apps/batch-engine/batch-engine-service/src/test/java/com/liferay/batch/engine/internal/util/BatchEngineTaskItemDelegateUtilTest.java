/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.internal.util;

import com.liferay.batch.engine.BaseBatchEngineTaskItemDelegate;
import com.liferay.batch.engine.BatchEngineTaskItemDelegate;
import com.liferay.batch.engine.pagination.Page;
import com.liferay.batch.engine.pagination.Pagination;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.search.filter.Filter;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.Serializable;

import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Shuyang Zhou
 */
public class BatchEngineTaskItemDelegateUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetItemClassName() {
		Assert.assertEquals(
			"com.liferay.test.Item",
			BatchEngineTaskItemDelegateUtil.getItemClassName(
				null,
				_createServiceReference(
					HashMapBuilder.<String, Object>put(
						"batch.engine.entity.class.name",
						"com.liferay.test.Item"
					).build()),
				null));
		Assert.assertEquals(
			"com.liferay.test.Item",
			BatchEngineTaskItemDelegateUtil.getItemClassName(
				null,
				_createServiceReference(
					HashMapBuilder.<String, Object>put(
						"batch.engine.entity.class.name",
						"com.liferay.test.Item#Test"
					).put(
						"batch.engine.task.item.delegate.class.name",
						"com.liferay.test.Item"
					).build()),
				null));
	}

	@Test
	public void testGetItemClassNameWithoutServiceProperties() {
		BatchEngineTaskItemDelegate<String> batchEngineTaskItemDelegate =
			new BaseBatchEngineTaskItemDelegate<String>() {

				@Override
				public Page<String> read(
					Filter filter, Pagination pagination, Sort[] sorts,
					Map<String, Serializable> parameters, String search) {

					return null;
				}

			};

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();

		ServiceRegistration<?> serviceRegistration =
			bundleContext.registerService(
				BatchEngineTaskItemDelegate.class.getName(),
				batchEngineTaskItemDelegate, null);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				BatchEngineTaskItemDelegateUtil.class.getName(),
				LoggerTestUtil.WARN)) {

			Assert.assertEquals(
				String.class.getName(),
				BatchEngineTaskItemDelegateUtil.getItemClassName(
					bundleContext, serviceRegistration.getReference(), null));

			List<LogEntry> logEntries = logCapture.getLogEntries();

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(LoggerTestUtil.WARN, logEntry.getPriority());

			Class<?> clazz = batchEngineTaskItemDelegate.getClass();

			Assert.assertEquals(
				StringBundler.concat(
					"Add the service property batch.engine.entity.class.name=",
					String.class.getName(),
					" to batch engine task item delegate ", clazz.getName()),
				logEntry.getMessage());

			Assert.assertNull(logEntry.getThrowable());
		}
		finally {
			serviceRegistration.unregister();
		}
	}

	private ServiceReference<Object> _createServiceReference(
		Map<String, Object> properties) {

		return new ServiceReference<Object>() {

			@Override
			public int compareTo(Object reference) {
				return 0;
			}

			@Override
			public Bundle getBundle() {
				return null;
			}

			@Override
			public Object getProperty(String key) {
				return properties.get(key);
			}

			@Override
			public String[] getPropertyKeys() {
				return null;
			}

			@Override
			public Bundle[] getUsingBundles() {
				return null;
			}

			@Override
			public boolean isAssignableTo(Bundle bundle, String className) {
				return false;
			}

		};
	}

}