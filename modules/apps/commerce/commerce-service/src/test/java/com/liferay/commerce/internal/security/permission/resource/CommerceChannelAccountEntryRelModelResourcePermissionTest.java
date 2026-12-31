/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.security.permission.resource;

import com.liferay.account.model.AccountEntry;
import com.liferay.commerce.product.model.CommerceChannelAccountEntryRel;
import com.liferay.commerce.product.service.CommerceChannelAccountEntryRelService;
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
public class CommerceChannelAccountEntryRelModelResourcePermissionTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	@TestInfo("LPD-124682")
	public void testContains() throws Exception {
		CommerceChannelAccountEntryRelModelResourcePermission
			commerceChannelAccountEntryRelModelResourcePermission =
				new CommerceChannelAccountEntryRelModelResourcePermission();

		CommerceChannelAccountEntryRelService
			commerceChannelAccountEntryRelService = Mockito.mock(
				CommerceChannelAccountEntryRelService.class);

		CommerceChannelAccountEntryRel commerceChannelAccountEntryRel =
			Mockito.mock(CommerceChannelAccountEntryRel.class);

		long companyId = RandomTestUtil.randomLong();

		Mockito.when(
			commerceChannelAccountEntryRel.getCompanyId()
		).thenReturn(
			companyId
		);

		long commerceChannelAccountEntryRelId = RandomTestUtil.randomLong();

		Mockito.when(
			commerceChannelAccountEntryRelService.
				getCommerceChannelAccountEntryRel(
					commerceChannelAccountEntryRelId)
		).thenReturn(
			commerceChannelAccountEntryRel
		);

		ReflectionTestUtil.setFieldValue(
			commerceChannelAccountEntryRelModelResourcePermission,
			"_commerceChannelAccountEntryRelService",
			commerceChannelAccountEntryRelService);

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
			commerceChannelAccountEntryRelModelResourcePermission,
			"_accountEntryModelResourcePermission",
			accountEntryModelResourcePermission);

		// Account entry relation from a different company

		Assert.assertFalse(
			commerceChannelAccountEntryRelModelResourcePermission.contains(
				_mockPermissionChecker(companyId + 1, false),
				commerceChannelAccountEntryRelId, ActionKeys.VIEW));
		Assert.assertTrue(
			commerceChannelAccountEntryRelModelResourcePermission.contains(
				_mockPermissionChecker(companyId + 1, true),
				commerceChannelAccountEntryRelId, ActionKeys.VIEW));

		// Account entry relation from the same company

		Assert.assertTrue(
			commerceChannelAccountEntryRelModelResourcePermission.contains(
				_mockPermissionChecker(companyId, false),
				commerceChannelAccountEntryRelId, ActionKeys.VIEW));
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