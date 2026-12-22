/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.service.impl;

import com.liferay.osb.patcher.constants.WorkflowConstants;
import com.liferay.osb.patcher.model.PatcherFixPack;
import com.liferay.osb.patcher.model.impl.PatcherFixPackImpl;
import com.liferay.osb.patcher.service.PatcherFixPackLocalService;
import com.liferay.osb.patcher.service.persistence.PatcherFixPackPersistence;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Shuyang Zhou
 */
public class PatcherFixPackLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testUpdatePatcherFixPack() throws Exception {
		PatcherFixPack patcherFixPack = new PatcherFixPackImpl();

		patcherFixPack.setPatcherFixPackId(RandomTestUtil.randomLong());
		patcherFixPack.setPatcherBuildId(RandomTestUtil.randomLong());
		patcherFixPack.setStatus(WorkflowConstants.STATUS_FIX_PACK_FROZEN);

		PatcherFixPackLocalServiceImpl patcherFixPackLocalServiceImpl =
			new PatcherFixPackLocalServiceImpl();

		ReflectionTestUtil.setFieldValue(
			patcherFixPackLocalServiceImpl, "patcherFixPackPersistence",
			ProxyUtil.newProxyInstance(
				PatcherFixPackPersistence.class.getClassLoader(),
				new Class<?>[] {PatcherFixPackPersistence.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("findByPFCI_PPVI_GtV")) {
						return Collections.emptyList();
					}

					if (methodName.equals("findByPrimaryKey")) {
						return patcherFixPack;
					}

					if (methodName.equals("update")) {
						return args[0];
					}

					throw new UnsupportedOperationException(methodName);
				}));

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();

		ServiceRegistration<PatcherFixPackLocalService> serviceRegistration =
			bundleContext.registerService(
				PatcherFixPackLocalService.class,
				patcherFixPackLocalServiceImpl, null);

		try {
			PatcherFixPack updatedPatcherFixPack =
				patcherFixPackLocalServiceImpl.updatePatcherFixPack(
					patcherFixPack.getPatcherFixPackId(), StringPool.BLANK,
					WorkflowConstants.STATUS_FIX_PACK_UNDER_DEVELOPMENT);

			Assert.assertEquals(0, updatedPatcherFixPack.getPatcherBuildId());
			Assert.assertEquals(
				WorkflowConstants.STATUS_FIX_PACK_UNDER_DEVELOPMENT,
				updatedPatcherFixPack.getStatus());
		}
		finally {
			serviceRegistration.unregister();
		}
	}

}