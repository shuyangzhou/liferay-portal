/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.account.internal.resource.v1_0;

import com.liferay.commerce.product.constants.CommerceChannelAccountEntryRelConstants;
import com.liferay.commerce.product.model.CommerceChannel;
import com.liferay.commerce.product.model.CommerceChannelAccountEntryRel;
import com.liferay.commerce.product.model.CommerceChannelAccountEntryRelWrapper;
import com.liferay.commerce.product.model.CommerceChannelWrapper;
import com.liferay.commerce.product.service.CommerceChannelAccountEntryRelService;
import com.liferay.commerce.product.service.CommerceChannelService;
import com.liferay.headless.commerce.admin.account.dto.v1_0.AccountChannelEntry;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.vulcan.accept.language.AcceptLanguage;
import com.liferay.portal.vulcan.dto.converter.DTOConverter;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class AccountChannelEntryResourceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testPatchAccountChannelBillingAddressId() throws Exception {
		AccountChannelEntryResourceImpl accountChannelEntryResourceImpl =
			new AccountChannelEntryResourceImpl();

		accountChannelEntryResourceImpl.setContextAcceptLanguage(
			(AcceptLanguage)ProxyUtil.newProxyInstance(
				AcceptLanguage.class.getClassLoader(),
				new Class<?>[] {AcceptLanguage.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("getPreferredLocale")) {
						return LocaleUtil.US;
					}

					if (name.equals("isAcceptAllLanguages")) {
						return false;
					}

					throw new UnsupportedOperationException(name);
				}));
		accountChannelEntryResourceImpl.setContextCompany(
			(Company)ProxyUtil.newProxyInstance(
				Company.class.getClassLoader(), new Class<?>[] {Company.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("getCompanyId")) {
						return RandomTestUtil.randomLong();
					}

					throw new UnsupportedOperationException(name);
				}));

		ReflectionTestUtil.setFieldValue(
			accountChannelEntryResourceImpl, "_accountChannelEntryDTOConverter",
			ProxyUtil.newProxyInstance(
				DTOConverter.class.getClassLoader(),
				new Class<?>[] {DTOConverter.class},
				(proxy, method, args) -> new AccountChannelEntry()));

		CommerceChannelAccountEntryRel commerceChannelAccountEntryRel =
			new CommerceChannelAccountEntryRelWrapper(null) {

				@Override
				public long getClassPK() {
					return RandomTestUtil.randomLong();
				}

				@Override
				public long getCommerceChannelAccountEntryRelId() {
					return RandomTestUtil.randomLong();
				}

				@Override
				public long getCommerceChannelId() {
					return RandomTestUtil.randomLong();
				}

				@Override
				public double getPriority() {
					return RandomTestUtil.randomDouble();
				}

				@Override
				public int getType() {
					return CommerceChannelAccountEntryRelConstants.
						TYPE_BILLING_ADDRESS;
				}

				@Override
				public boolean isOverrideEligibility() {
					return RandomTestUtil.randomBoolean();
				}

			};
		List<Object> commerceChannelIds = new ArrayList<>();

		ReflectionTestUtil.setFieldValue(
			accountChannelEntryResourceImpl,
			"_commerceChannelAccountEntryRelService",
			ProxyUtil.newProxyInstance(
				CommerceChannelAccountEntryRelService.class.getClassLoader(),
				new Class<?>[] {CommerceChannelAccountEntryRelService.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("getCommerceChannelAccountEntryRel")) {
						return commerceChannelAccountEntryRel;
					}

					if (name.equals("updateCommerceChannelAccountEntryRel")) {
						commerceChannelIds.add(args[1]);

						return commerceChannelAccountEntryRel;
					}

					throw new UnsupportedOperationException(name);
				}));

		ReflectionTestUtil.setFieldValue(
			accountChannelEntryResourceImpl, "_commerceChannelService",
			ProxyUtil.newProxyInstance(
				CommerceChannelService.class.getClassLoader(),
				new Class<?>[] {CommerceChannelService.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("fetchCommerceChannel")) {
						return _createCommerceChannel((Long)args[0]);
					}

					if (name.equals(
							"fetchCommerceChannelByExternalReferenceCode")) {

						return null;
					}

					throw new UnsupportedOperationException(name);
				}));

		AccountChannelEntry accountChannelEntry = new AccountChannelEntry();

		accountChannelEntry.setChannelId(5L);

		accountChannelEntryResourceImpl.patchAccountChannelBillingAddressId(
			RandomTestUtil.randomLong(), accountChannelEntry);

		Assert.assertEquals(5L, commerceChannelIds.get(0));
		Assert.assertEquals(
			commerceChannelIds.toString(), 1, commerceChannelIds.size());
	}

	private CommerceChannel _createCommerceChannel(long commerceChannelId) {
		return new CommerceChannelWrapper(null) {

			@Override
			public long getCommerceChannelId() {
				return commerceChannelId;
			}

		};
	}

}