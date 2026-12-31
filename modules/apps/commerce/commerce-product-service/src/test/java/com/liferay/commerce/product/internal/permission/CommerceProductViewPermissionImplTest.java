/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.permission;

import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.service.CPDefinitionLocalService;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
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
public class CommerceProductViewPermissionImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	@TestInfo("LPD-124682")
	public void testContains() throws Exception {
		CommerceProductViewPermissionImpl commerceProductViewPermissionImpl =
			new CommerceProductViewPermissionImpl();

		CPDefinitionLocalService cpDefinitionLocalService = Mockito.mock(
			CPDefinitionLocalService.class);

		long companyId = RandomTestUtil.randomLong();
		CPDefinition cpDefinition = Mockito.mock(CPDefinition.class);

		Mockito.when(
			cpDefinition.getCompanyId()
		).thenReturn(
			companyId
		);

		long cpDefinitionId = RandomTestUtil.randomLong();

		Mockito.when(
			cpDefinitionLocalService.getCPDefinition(cpDefinitionId)
		).thenReturn(
			cpDefinition
		);

		ReflectionTestUtil.setFieldValue(
			commerceProductViewPermissionImpl, "_cpDefinitionLocalService",
			cpDefinitionLocalService);

		long commerceAccountId = RandomTestUtil.randomLong();

		// Commerce product definition from a different company

		Assert.assertFalse(
			commerceProductViewPermissionImpl.contains(
				_mockPermissionChecker(companyId + 1, false), commerceAccountId,
				cpDefinitionId));

		long groupId = RandomTestUtil.randomLong();

		Assert.assertFalse(
			commerceProductViewPermissionImpl.contains(
				_mockPermissionChecker(companyId + 1, false), commerceAccountId,
				groupId, cpDefinitionId));

		Assert.assertTrue(
			commerceProductViewPermissionImpl.contains(
				_mockPermissionChecker(companyId + 1, true), commerceAccountId,
				cpDefinitionId));
		Assert.assertTrue(
			commerceProductViewPermissionImpl.contains(
				_mockPermissionChecker(companyId + 1, true), commerceAccountId,
				groupId, cpDefinitionId));

		// Commerce product definition from the same company

		Assert.assertTrue(
			commerceProductViewPermissionImpl.contains(
				_mockPermissionChecker(companyId, false), commerceAccountId,
				cpDefinitionId));
		Assert.assertTrue(
			commerceProductViewPermissionImpl.contains(
				_mockPermissionChecker(companyId, false), commerceAccountId,
				groupId, cpDefinitionId));

		// Without a permission checker

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(companyId)) {

			Assert.assertTrue(
				commerceProductViewPermissionImpl.contains(
					null, commerceAccountId, cpDefinitionId));
		}

		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					companyId + 1)) {

			Assert.assertFalse(
				commerceProductViewPermissionImpl.contains(
					null, commerceAccountId, cpDefinitionId));
		}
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

		Mockito.when(
			permissionChecker.isSignedIn()
		).thenReturn(
			true
		);

		return permissionChecker;
	}

}