/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.service.impl;

import com.liferay.commerce.product.service.CommerceChannelRelLocalService;
import com.liferay.portal.kernel.model.Address;
import com.liferay.portal.kernel.model.ListType;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.service.AddressLocalService;
import com.liferay.portal.kernel.service.ListTypeLocalService;
import com.liferay.portal.kernel.service.ListTypeLocalServiceUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CommerceAddressLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		ListTypeLocalServiceUtil.setService(
			(ListTypeLocalService)ProxyUtil.newProxyInstance(
				ListTypeLocalService.class.getClassLoader(),
				new Class<?>[] {ListTypeLocalService.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "getListType")) {
						return ProxyUtil.newProxyInstance(
							ListType.class.getClassLoader(),
							new Class<?>[] {ListType.class},
							(listTypeProxy, listTypeMethod, listTypeArgs) -> {
								if (Objects.equals(
										listTypeMethod.getName(),
										"getListTypeId")) {

									return RandomTestUtil.randomLong();
								}

								throw new UnsupportedOperationException(
									listTypeMethod.getName());
							});
					}

					throw new UnsupportedOperationException(method.getName());
				}));

		ReflectionTestUtil.setFieldValue(
			_commerceAddressLocalServiceImpl, "_addressLocalService",
			ProxyUtil.newProxyInstance(
				AddressLocalService.class.getClassLoader(),
				new Class<?>[] {AddressLocalService.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "searchAddresses")) {
						return new BaseModelSearchResult<>(
							_addresses, _addresses.size());
					}

					throw new UnsupportedOperationException(method.getName());
				}));

		ReflectionTestUtil.setFieldValue(
			_commerceAddressLocalServiceImpl, "_commerceChannelRelLocalService",
			ProxyUtil.newProxyInstance(
				CommerceChannelRelLocalService.class.getClassLoader(),
				new Class<?>[] {CommerceChannelRelLocalService.class},
				(proxy, method, args) -> {
					if (Objects.equals(
							method.getName(), "getCommerceChannelRelsCount")) {

						return 0;
					}

					throw new UnsupportedOperationException(method.getName());
				}));
	}

	@After
	public void tearDown() {
		ListTypeLocalServiceUtil.setService(null);
	}

	@Test
	public void testGetBillingCommerceAddressesCount() throws Exception {
		Assert.assertEquals(
			_addresses.size(),
			_commerceAddressLocalServiceImpl.getBillingCommerceAddressesCount(
				RandomTestUtil.randomLong(), RandomTestUtil.randomString(),
				RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
				RandomTestUtil.randomString()));
	}

	@Test
	public void testGetShippingCommerceAddressesCount() throws Exception {
		Assert.assertEquals(
			_addresses.size(),
			_commerceAddressLocalServiceImpl.getShippingCommerceAddressesCount(
				RandomTestUtil.randomLong(), RandomTestUtil.randomString(),
				RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
				RandomTestUtil.randomString()));
	}

	private Address _createAddress() {
		return (Address)ProxyUtil.newProxyInstance(
			Address.class.getClassLoader(), new Class<?>[] {Address.class},
			(proxy, method, args) -> null);
	}

	private final List<Address> _addresses = Arrays.asList(
		_createAddress(), _createAddress());
	private final CommerceAddressLocalServiceImpl
		_commerceAddressLocalServiceImpl =
			new CommerceAddressLocalServiceImpl();

}