/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.service.impl;

import com.liferay.osb.patcher.model.PatcherFix;
import com.liferay.osb.patcher.model.PatcherFixComponent;
import com.liferay.osb.patcher.model.impl.PatcherFixComponentImpl;
import com.liferay.osb.patcher.model.impl.PatcherFixImpl;
import com.liferay.osb.patcher.service.persistence.PatcherFixComponentPersistence;
import com.liferay.osb.patcher.service.persistence.PatcherFixPackPersistence;
import com.liferay.osb.patcher.service.persistence.PatcherFixPersistence;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class PatcherFixComponentLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_patcherFixComponent.setPatcherFixComponentId(
			RandomTestUtil.randomLong());
		_patcherFixComponent.setName("foo");

		ReflectionTestUtil.setFieldValue(
			_patcherFixComponentLocalServiceImpl, "_patcherFixPackPersistence",
			ProxyUtil.newProxyInstance(
				PatcherFixPackPersistence.class.getClassLoader(),
				new Class<?>[] {PatcherFixPackPersistence.class},
				(proxy, method, args) -> Collections.emptyList()));

		PatcherFix patcherFix = new PatcherFixImpl();

		patcherFix.setDependencies("foo->bar");

		ReflectionTestUtil.setFieldValue(
			_patcherFixComponentLocalServiceImpl, "_patcherFixPersistence",
			ProxyUtil.newProxyInstance(
				PatcherFixPersistence.class.getClassLoader(),
				new Class<?>[] {PatcherFixPersistence.class},
				(proxy, method, args) -> Collections.singletonList(
					patcherFix)));

		ReflectionTestUtil.setFieldValue(
			_patcherFixComponentLocalServiceImpl,
			"patcherFixComponentPersistence",
			ProxyUtil.newProxyInstance(
				PatcherFixComponentPersistence.class.getClassLoader(),
				new Class<?>[] {PatcherFixComponentPersistence.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("fetchByName")) {
						if (args[0].equals(_patcherFixComponent.getName())) {
							return _patcherFixComponent;
						}

						return null;
					}

					if (methodName.equals("findByPrimaryKey")) {
						return _patcherFixComponent;
					}

					if (methodName.equals("update")) {
						return args[0];
					}

					throw new UnsupportedOperationException(methodName);
				}));
	}

	@Test
	public void testUpdatePatcherFixComponentWithNewName() {
		try {
			_patcherFixComponentLocalServiceImpl.updatePatcherFixComponent(
				_patcherFixComponent.getPatcherFixComponentId(), "baz");

			Assert.fail();
		}
		catch (PortalException portalException) {
			Assert.assertEquals(
				"the-component's-name-cannot-be-changed-while-it-is-in-a-fix-" +
					"dependency",
				portalException.getMessage());
		}
	}

	@Test
	public void testUpdatePatcherFixComponentWithSameName()
		throws PortalException {

		PatcherFixComponent patcherFixComponent =
			_patcherFixComponentLocalServiceImpl.updatePatcherFixComponent(
				_patcherFixComponent.getPatcherFixComponentId(), "foo");

		Assert.assertEquals("foo", patcherFixComponent.getName());
	}

	private final PatcherFixComponent _patcherFixComponent =
		new PatcherFixComponentImpl();
	private final PatcherFixComponentLocalServiceImpl
		_patcherFixComponentLocalServiceImpl =
			new PatcherFixComponentLocalServiceImpl();

}