/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.security.permission.resource;

import com.liferay.account.model.AccountEntry;
import com.liferay.commerce.model.CommerceShippingOptionAccountEntryRel;
import com.liferay.commerce.service.CommerceShippingOptionAccountEntryRelService;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class CommerceShippingOptionAccountEntryRelModelResourcePermissionTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	@TestInfo("LPD-124682")
	public void testContains() throws Exception {
		CommerceShippingOptionAccountEntryRelModelResourcePermission
			commerceShippingOptionAccountEntryRelModelResourcePermission =
				new CommerceShippingOptionAccountEntryRelModelResourcePermission();

		CommerceShippingOptionAccountEntryRelService
			commerceShippingOptionAccountEntryRelService = Mockito.mock(
				CommerceShippingOptionAccountEntryRelService.class);

		CommerceShippingOptionAccountEntryRel
			commerceShippingOptionAccountEntryRel = Mockito.mock(
				CommerceShippingOptionAccountEntryRel.class);

		long companyId = RandomTestUtil.randomLong();

		Mockito.when(
			commerceShippingOptionAccountEntryRel.getCompanyId()
		).thenReturn(
			companyId
		);

		long commerceShippingOptionAccountEntryRelId =
			RandomTestUtil.randomLong();

		Mockito.when(
			commerceShippingOptionAccountEntryRelService.
				getCommerceShippingOptionAccountEntryRel(
					commerceShippingOptionAccountEntryRelId)
		).thenReturn(
			commerceShippingOptionAccountEntryRel
		);

		ReflectionTestUtil.setFieldValue(
			commerceShippingOptionAccountEntryRelModelResourcePermission,
			"_commerceShippingOptionAccountEntryRelService",
			commerceShippingOptionAccountEntryRelService);

		ModelResourcePermission<AccountEntry>
			accountEntryModelResourcePermission = Mockito.mock(
				ModelResourcePermission.class);

		Mockito.when(
			accountEntryModelResourcePermission.contains(
				Mockito.any(), Mockito.anyLong(), Mockito.eq(ActionKeys.VIEW))
		).thenReturn(
			true
		);

		ReflectionTestUtil.setFieldValue(
			commerceShippingOptionAccountEntryRelModelResourcePermission,
			"_accountEntryModelResourcePermission",
			accountEntryModelResourcePermission);

		// Account entry relation from a different company

		Assert.assertFalse(
			commerceShippingOptionAccountEntryRelModelResourcePermission.
				contains(
					_mockPermissionChecker(companyId + 1, false),
					commerceShippingOptionAccountEntryRelId, ActionKeys.VIEW));
		Assert.assertTrue(
			commerceShippingOptionAccountEntryRelModelResourcePermission.
				contains(
					_mockPermissionChecker(companyId + 1, true),
					commerceShippingOptionAccountEntryRelId, ActionKeys.VIEW));

		// Account entry relation from the same company

		Assert.assertTrue(
			commerceShippingOptionAccountEntryRelModelResourcePermission.
				contains(
					_mockPermissionChecker(companyId, false),
					commerceShippingOptionAccountEntryRelId, ActionKeys.VIEW));
	}

	private PermissionChecker _mockPermissionChecker(
		long companyId, boolean omniadmin) {

		PermissionChecker permissionChecker = Mockito.mock(
			PermissionChecker.class);

		Mockito.when(
			permissionChecker.getCompanyId()
		).thenReturn(
			companyId
		);

		Mockito.when(
			permissionChecker.isOmniadmin()
		).thenReturn(
			omniadmin
		);

		return permissionChecker;
	}

}