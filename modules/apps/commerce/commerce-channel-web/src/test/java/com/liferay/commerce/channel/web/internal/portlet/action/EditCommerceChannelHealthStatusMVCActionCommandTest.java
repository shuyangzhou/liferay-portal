/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.channel.web.internal.portlet.action;

import com.liferay.commerce.product.channel.CommerceChannelHealthStatusRegistry;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class EditCommerceChannelHealthStatusMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDoProcessActionWithUnknownKey() throws Exception {
		EditCommerceChannelHealthStatusMVCActionCommand
			editCommerceChannelHealthStatusMVCActionCommand =
				new EditCommerceChannelHealthStatusMVCActionCommand();

		ReflectionTestUtil.setFieldValue(
			editCommerceChannelHealthStatusMVCActionCommand,
			"_commerceChannelHealthStatusRegistry",
			ProxyUtil.newProxyInstance(
				CommerceChannelHealthStatusRegistry.class.getClassLoader(),
				new Class<?>[] {CommerceChannelHealthStatusRegistry.class},
				(proxy, method, args) -> null));

		ReflectionTestUtil.setFieldValue(
			editCommerceChannelHealthStatusMVCActionCommand, "_portal",
			ProxyUtil.newProxyInstance(
				Portal.class.getClassLoader(), new Class<?>[] {Portal.class},
				(proxy, method, args) -> RandomTestUtil.randomLong()));

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.addParameter(
			"commerceChannelHealthStatusKey", RandomTestUtil.randomString());

		editCommerceChannelHealthStatusMVCActionCommand.doProcessAction(
			mockLiferayPortletActionRequest, null);
	}

}