/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.map.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.osgi.service.tracker.collections.map.ScopedServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ScopedServiceTrackerMapFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory.ServiceWrapper;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Shuyang Zhou
 */
@RunWith(Arquillian.class)
public class ScopedServiceTrackerMapTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() {
		Bundle bundle = FrameworkUtil.getBundle(
			ScopedServiceTrackerMapTest.class);

		_bundleContext = bundle.getBundleContext();
	}

	@After
	public void tearDown() {
		for (ServiceRegistration<String> serviceRegistration :
				_serviceRegistrations) {

			serviceRegistration.unregister();
		}
	}

	@Test
	public void testCreate() {
		ScopedServiceTrackerMap<ServiceWrapper<String>>
			scopedServiceTrackerMap = ScopedServiceTrackerMapFactory.create(
				_bundleContext, String.class, _PROPERTY_KEY, "",
				ServiceTrackerCustomizerFactory.<String>serviceWrapper(
					_bundleContext),
				() -> null);

		try {
			ServiceRegistration<String> serviceRegistration = _registerService(
				"1", "key");

			ServiceWrapper<String> serviceWrapper =
				scopedServiceTrackerMap.getService(1, "key");

			Assert.assertEquals("key", serviceWrapper.getService());

			ServiceReference<String> serviceReference =
				serviceRegistration.getReference();
			Map<String, Object> properties = serviceWrapper.getProperties();

			Assert.assertEquals(
				serviceReference.getProperty(Constants.SERVICE_ID),
				properties.get(Constants.SERVICE_ID));

			Assert.assertNull(scopedServiceTrackerMap.getService(2, "key"));

			serviceRegistration.unregister();

			_serviceRegistrations.remove(serviceRegistration);

			Assert.assertNull(scopedServiceTrackerMap.getService(1, "key"));
		}
		finally {
			scopedServiceTrackerMap.close();
		}
	}

	@Test
	public void testKeySet() {
		ScopedServiceTrackerMap<String> scopedServiceTrackerMap =
			ScopedServiceTrackerMapFactory.create(
				_bundleContext, String.class, _PROPERTY_KEY, () -> null);

		try {
			_registerService("0", "zero");
			_registerService("1", "company1");
			_registerService("2", "company2");
			_registerService(null, "global");

			Assert.assertEquals(
				SetUtil.fromArray("company1", "global", "zero"),
				scopedServiceTrackerMap.keySet(1));
			Assert.assertEquals(
				SetUtil.fromArray("company2", "global", "zero"),
				scopedServiceTrackerMap.keySet(2));
			Assert.assertEquals(
				SetUtil.fromArray("global", "zero"),
				scopedServiceTrackerMap.keySet(3));
		}
		finally {
			scopedServiceTrackerMap.close();
		}
	}

	private ServiceRegistration<String> _registerService(
		String companyId, String key) {

		ServiceRegistration<String> serviceRegistration =
			_bundleContext.registerService(
				String.class, key,
				HashMapDictionaryBuilder.<String, Object>put(
					_PROPERTY_KEY, key
				).put(
					"companyId", () -> companyId
				).build());

		_serviceRegistrations.add(serviceRegistration);

		return serviceRegistration;
	}

	private static final String _PROPERTY_KEY = RandomTestUtil.randomString();

	private BundleContext _bundleContext;
	private final List<ServiceRegistration<String>> _serviceRegistrations =
		new ArrayList<>();

}