/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.web.internal.portlet.action;

import com.liferay.osb.patcher.exception.NoSuchPatcherAccountException;
import com.liferay.osb.patcher.exception.NoSuchPatcherFixException;
import com.liferay.osb.patcher.service.PatcherAccountLocalService;
import com.liferay.osb.patcher.service.PatcherFixLocalService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletRenderRequest;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class NoSuchModelMVCRenderCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		PortalUtil portalUtil = new PortalUtil();

		portalUtil.setPortal(
			(Portal)ProxyUtil.newProxyInstance(
				Portal.class.getClassLoader(), new Class<?>[] {Portal.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("getHttpServletRequest")) {
						return _mockLiferayPortletRenderRequest.
							getHttpServletRequest();
					}

					if (methodName.equals("getLiferayPortletRequest")) {
						return _mockLiferayPortletRenderRequest;
					}

					if (methodName.equals("getOriginalServletRequest")) {
						return args[0];
					}

					throw new UnsupportedOperationException(methodName);
				}));
	}

	@Test
	public void testRender() throws Exception {
		_assertRender(
			new EditCommentsFieldFixesMVCRenderCommand(),
			new NoSuchPatcherFixException(), PatcherFixLocalService.class);
		_assertRender(
			new EditFixPackFieldsFixesMVCRenderCommand(),
			new NoSuchPatcherFixException(), PatcherFixLocalService.class);
		_assertRender(
			new EditFixesMVCRenderCommand(), new NoSuchPatcherFixException(),
			PatcherFixLocalService.class);
		_assertRender(
			new ViewAccountsMVCRenderCommand(),
			new NoSuchPatcherAccountException(),
			PatcherAccountLocalService.class);
		_assertRender(
			new ViewBuildsFixesMVCRenderCommand(),
			new NoSuchPatcherFixException(), PatcherFixLocalService.class);
		_assertRender(
			new ViewFixesFixesMVCRenderCommand(),
			new NoSuchPatcherFixException(), PatcherFixLocalService.class);
		_assertRender(
			new ViewFixesMVCRenderCommand(), new NoSuchPatcherFixException(),
			PatcherFixLocalService.class);
	}

	private void _assertRender(
			MVCRenderCommand mvcRenderCommand, PortalException portalException,
			Class<?> serviceClass)
		throws Exception {

		ReflectionTestUtil.setFieldValue(
			mvcRenderCommand,
			"_" + StringUtil.lowerCaseFirstLetter(serviceClass.getSimpleName()),
			ProxyUtil.newProxyInstance(
				serviceClass.getClassLoader(), new Class<?>[] {serviceClass},
				(proxy, method, args) -> {
					throw portalException;
				}));

		SessionErrors.clear(_mockLiferayPortletRenderRequest);

		Assert.assertEquals(
			"/osb_patcher/views/error.jsp",
			mvcRenderCommand.render(_mockLiferayPortletRenderRequest, null));
		Assert.assertTrue(
			SessionErrors.contains(
				_mockLiferayPortletRenderRequest, portalException.getClass()));
	}

	private final MockLiferayPortletRenderRequest
		_mockLiferayPortletRenderRequest =
			new MockLiferayPortletRenderRequest();

}