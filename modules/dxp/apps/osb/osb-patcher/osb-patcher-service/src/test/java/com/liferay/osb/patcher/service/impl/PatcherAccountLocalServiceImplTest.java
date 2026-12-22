/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.service.impl;

import com.liferay.counter.kernel.service.CounterLocalService;
import com.liferay.osb.patcher.model.PatcherAccount;
import com.liferay.osb.patcher.model.impl.PatcherAccountImpl;
import com.liferay.osb.patcher.service.persistence.PatcherAccountPersistence;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyFactory;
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
public class PatcherAccountLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testAddPatcherAccount() throws Exception {
		PatcherAccountLocalServiceImpl patcherAccountLocalServiceImpl =
			new PatcherAccountLocalServiceImpl();

		ReflectionTestUtil.setFieldValue(
			patcherAccountLocalServiceImpl, "_userLocalService",
			ProxyUtil.newProxyInstance(
				UserLocalService.class.getClassLoader(),
				new Class<?>[] {UserLocalService.class},
				(proxy, method, args) -> ProxyFactory.newDummyInstance(
					User.class)));

		ReflectionTestUtil.setFieldValue(
			patcherAccountLocalServiceImpl, "counterLocalService",
			ProxyUtil.newProxyInstance(
				CounterLocalService.class.getClassLoader(),
				new Class<?>[] {CounterLocalService.class},
				(proxy, method, args) -> RandomTestUtil.randomLong()));

		List<PatcherAccount> updatedPatcherAccounts = new ArrayList<>();

		ReflectionTestUtil.setFieldValue(
			patcherAccountLocalServiceImpl, "patcherAccountPersistence",
			ProxyUtil.newProxyInstance(
				PatcherAccountPersistence.class.getClassLoader(),
				new Class<?>[] {PatcherAccountPersistence.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("create")) {
						PatcherAccount patcherAccount =
							new PatcherAccountImpl();

						patcherAccount.setPatcherAccountId((Long)args[0]);

						return patcherAccount;
					}

					if (methodName.equals("update")) {
						PatcherAccount patcherAccount = (PatcherAccount)args[0];

						updatedPatcherAccounts.add(patcherAccount);

						return patcherAccount;
					}

					throw new UnsupportedOperationException(methodName);
				}));

		String accountEntryCode = RandomTestUtil.randomString();

		PatcherAccount patcherAccount =
			patcherAccountLocalServiceImpl.addPatcherAccount(
				RandomTestUtil.randomLong(), RandomTestUtil.randomLong(),
				accountEntryCode);

		Assert.assertEquals(
			accountEntryCode, patcherAccount.getAccountEntryCode());
		Assert.assertSame(patcherAccount, updatedPatcherAccounts.get(0));

		Assert.assertEquals(
			updatedPatcherAccounts.toString(), 1,
			updatedPatcherAccounts.size());
	}

}