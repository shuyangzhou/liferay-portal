/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.map;

import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory.ServiceWrapper;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ServiceTrackerCustomizerFactoryTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testAscending() {
		_assertSort(
			ServiceWrapper.ascending("order"), Integer.MIN_VALUE, -1000, -1, 0,
			2, 3L, 9, 10, 100, Integer.MAX_VALUE);
	}

	@Test
	public void testAscendingWhenPropertyValuesAreDoubles() {
		_assertSort(
			ServiceWrapper.ascending("order"), Integer.MIN_VALUE, -1.5D, -1, 0,
			0.5F, 1L, 1.5D, 2, 6.5F, 100);
	}

	@Test
	public void testAscendingWhenPropertyValuesAreMissing() {
		Comparator<ServiceWrapper<Object>> comparator =
			ServiceWrapper.ascending("order");

		_assertSort(comparator, -1, 0, Integer.MAX_VALUE, null);

		ServiceWrapper<Object> serviceWrapper1 = _createServiceWrapper(
			Collections.singletonMap("order", Integer.MAX_VALUE));
		ServiceWrapper<Object> serviceWrapper2 = _createServiceWrapper(
			Collections.emptyMap());

		int compare = comparator.compare(serviceWrapper1, serviceWrapper2);

		Assert.assertTrue(compare < 0);

		compare = comparator.compare(serviceWrapper2, serviceWrapper1);

		Assert.assertTrue(compare > 0);

		Assert.assertEquals(
			0,
			comparator.compare(
				serviceWrapper2,
				_createServiceWrapper(Collections.emptyMap())));
		Assert.assertEquals(
			0,
			comparator.compare(
				serviceWrapper2,
				_createServiceWrapper(
					Collections.singletonMap("order", "abc"))));
	}

	@Test
	public void testAscendingWhenPropertyValuesAreNonnumeric() {
		Comparator<ServiceWrapper<Object>> comparator =
			ServiceWrapper.ascending("order");

		_assertNonnumeric(comparator, " ");
		_assertNonnumeric(comparator, "");
		_assertNonnumeric(comparator, "1,000");
		_assertNonnumeric(comparator, "1.2.3");
		_assertNonnumeric(comparator, "NaN");
		_assertNonnumeric(comparator, "abc");
		_assertNonnumeric(comparator, Boolean.TRUE);
		_assertNonnumeric(comparator, new String[] {"1"});
	}

	@Test
	public void testAscendingWhenPropertyValuesAreStrings() {
		_assertSort(
			ServiceWrapper.ascending("order"), "-1000", " -1", "0", "+0.5",
			" 6.1 ", "9", "10", "2147483646");
	}

	@Test
	public void testAscendingWhenServiceWrappersAreNull() {
		Comparator<ServiceWrapper<Object>> comparator =
			ServiceWrapper.ascending("order");

		Assert.assertEquals(0, comparator.compare(null, null));

		ServiceWrapper<Object> serviceWrapper = _createServiceWrapper(
			Collections.emptyMap());

		int compare = comparator.compare(serviceWrapper, null);

		Assert.assertTrue(compare < 0);

		compare = comparator.compare(null, serviceWrapper);

		Assert.assertTrue(compare > 0);
	}

	private void _assertNonnumeric(
		Comparator<ServiceWrapper<Object>> comparator, Object propertyValue) {

		_assertSort(comparator, Integer.MAX_VALUE, propertyValue);

		Assert.assertEquals(
			0,
			comparator.compare(
				_createServiceWrapper(
					Collections.singletonMap("order", propertyValue)),
				_createServiceWrapper(Collections.emptyMap())));
	}

	private void _assertSort(
		Comparator<ServiceWrapper<Object>> comparator,
		Object... propertyValues) {

		List<ServiceWrapper<Object>> serviceWrappers = new ArrayList<>();

		for (Object propertyValue : propertyValues) {
			serviceWrappers.add(
				0,
				_createServiceWrapper(
					Collections.singletonMap("order", propertyValue)));
		}

		serviceWrappers.sort(comparator);

		List<Object> sortedPropertyValues = new ArrayList<>();

		for (ServiceWrapper<Object> serviceWrapper : serviceWrappers) {
			Map<String, Object> properties = serviceWrapper.getProperties();

			sortedPropertyValues.add(properties.get("order"));
		}

		Assert.assertEquals(
			Arrays.asList(propertyValues), sortedPropertyValues);
	}

	private ServiceWrapper<Object> _createServiceWrapper(
		Map<String, Object> properties) {

		return new ServiceWrapper<Object>() {

			@Override
			public Map<String, Object> getProperties() {
				return properties;
			}

			@Override
			public Object getService() {
				return null;
			}

		};
	}

}