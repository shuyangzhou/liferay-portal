/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.forms.service.impl;

import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.workflow.kaleo.forms.model.KaleoProcess;
import com.liferay.portal.workflow.kaleo.forms.service.KaleoProcessLocalService;
import com.liferay.portal.workflow.kaleo.forms.service.persistence.KaleoProcessPersistence;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class KaleoProcessLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDeleteKaleoProcess() throws Exception {
		KaleoProcess kaleoProcess = (KaleoProcess)ProxyUtil.newProxyInstance(
			KaleoProcess.class.getClassLoader(),
			new Class<?>[] {KaleoProcess.class}, (proxy, method, args) -> null);

		long kaleoProcessId = RandomTestUtil.randomLong();

		KaleoProcessLocalServiceImpl kaleoProcessLocalServiceImpl =
			new KaleoProcessLocalServiceImpl();

		ReflectionTestUtil.setFieldValue(
			kaleoProcessLocalServiceImpl, "kaleoProcessPersistence",
			ProxyUtil.newProxyInstance(
				KaleoProcessPersistence.class.getClassLoader(),
				new Class<?>[] {KaleoProcessPersistence.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("findByPrimaryKey") &&
						args[0].equals(kaleoProcessId)) {

						return kaleoProcess;
					}

					return null;
				}));

		List<KaleoProcess> deletedKaleoProcesses = new ArrayList<>();

		ReflectionTestUtil.setFieldValue(
			kaleoProcessLocalServiceImpl, "kaleoProcessLocalService",
			ProxyUtil.newProxyInstance(
				KaleoProcessLocalService.class.getClassLoader(),
				new Class<?>[] {KaleoProcessLocalService.class},
				(proxy, method, args) -> {
					deletedKaleoProcesses.add((KaleoProcess)args[0]);

					return args[0];
				}));

		Assert.assertSame(
			kaleoProcess,
			kaleoProcessLocalServiceImpl.deleteKaleoProcess(kaleoProcessId));
		Assert.assertSame(kaleoProcess, deletedKaleoProcesses.get(0));

		Assert.assertEquals(
			deletedKaleoProcesses.toString(), 1, deletedKaleoProcesses.size());
	}

}