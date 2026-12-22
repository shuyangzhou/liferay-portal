/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.options.web.internal.portlet.action;

import com.liferay.commerce.product.exception.DuplicateCPSpecificationOptionKeyException;
import com.liferay.commerce.product.service.CPSpecificationOptionService;
import com.liferay.portal.kernel.service.ServiceContextFactory;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.Localization;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class EditCPSpecificationOptionMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDoProcessActionWithDuplicateKey() throws Exception {
		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		PortalUtil portalUtil = new PortalUtil();

		portalUtil.setPortal(
			(Portal)ProxyUtil.newProxyInstance(
				Portal.class.getClassLoader(), new Class<?>[] {Portal.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("getLiferayPortletRequest")) {
						return args[0];
					}

					if (method.getReturnType() == HttpServletRequest.class) {
						return mockHttpServletRequest;
					}

					return null;
				}));

		EditCPSpecificationOptionMVCActionCommand
			editCPSpecificationOptionMVCActionCommand =
				new EditCPSpecificationOptionMVCActionCommand();

		ReflectionTestUtil.setFieldValue(
			editCPSpecificationOptionMVCActionCommand,
			"_cpSpecificationOptionService",
			ProxyUtil.newProxyInstance(
				CPSpecificationOptionService.class.getClassLoader(),
				new Class<?>[] {CPSpecificationOptionService.class},
				(proxy, method, args) -> {
					throw new DuplicateCPSpecificationOptionKeyException();
				}));
		ReflectionTestUtil.setFieldValue(
			editCPSpecificationOptionMVCActionCommand, "_localization",
			ProxyUtil.newProxyInstance(
				Localization.class.getClassLoader(),
				new Class<?>[] {Localization.class},
				(proxy, method, args) -> null));

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.addParameter(
			Constants.CMD, Constants.ADD);

		try (MockedStatic<ServiceContextFactory>
				serviceContextFactoryMockedStatic = Mockito.mockStatic(
					ServiceContextFactory.class)) {

			editCPSpecificationOptionMVCActionCommand.doProcessAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse());
		}

		Assert.assertTrue(
			SessionErrors.contains(
				mockLiferayPortletActionRequest,
				DuplicateCPSpecificationOptionKeyException.class));
	}

}