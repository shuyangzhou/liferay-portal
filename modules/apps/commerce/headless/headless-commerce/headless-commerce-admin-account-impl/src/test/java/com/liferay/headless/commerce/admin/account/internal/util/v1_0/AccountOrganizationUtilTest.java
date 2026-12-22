/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.account.internal.util.v1_0;

import com.liferay.headless.commerce.admin.account.dto.v1_0.AccountOrganization;
import com.liferay.portal.kernel.exception.NoSuchOrganizationException;
import com.liferay.portal.kernel.service.OrganizationLocalService;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class AccountOrganizationUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetOrganizationId() throws Exception {
		List<Object> organizationIds = new ArrayList<>();

		try {
			AccountOrganizationUtil.getOrganizationId(
				(OrganizationLocalService)ProxyUtil.newProxyInstance(
					OrganizationLocalService.class.getClassLoader(),
					new Class<?>[] {OrganizationLocalService.class},
					(proxy, method, args) -> {
						String name = method.getName();

						if (!name.equals("getOrganization")) {
							throw new UnsupportedOperationException(name);
						}

						organizationIds.add(args[0]);

						throw new NoSuchOrganizationException();
					}),
				new AccountOrganization(), RandomTestUtil.randomLong());

			Assert.fail();
		}
		catch (NoSuchOrganizationException noSuchOrganizationException) {
			Assert.assertEquals(0L, organizationIds.get(0));
			Assert.assertEquals(
				organizationIds.toString(), 1, organizationIds.size());
		}
	}

}