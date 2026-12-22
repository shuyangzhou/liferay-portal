/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.pricing.web.internal.portlet.action;

import com.liferay.commerce.discount.model.CommerceDiscountOrderTypeRel;
import com.liferay.commerce.discount.service.CommerceDiscountAccountRelService;
import com.liferay.commerce.discount.service.CommerceDiscountOrderTypeRelService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class EditCommerceDiscountQualifiersMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDoProcessAction() throws Exception {
		EditCommerceDiscountQualifiersMVCActionCommand
			editCommerceDiscountQualifiersMVCActionCommand =
				new EditCommerceDiscountQualifiersMVCActionCommand();

		ReflectionTestUtil.setFieldValue(
			editCommerceDiscountQualifiersMVCActionCommand,
			"_commerceDiscountAccountRelService",
			ProxyUtil.newProxyInstance(
				CommerceDiscountAccountRelService.class.getClassLoader(),
				new Class<?>[] {CommerceDiscountAccountRelService.class},
				(proxy, method, args) -> 0));

		List<Long> commerceDiscountOrderTypeRelIds = new ArrayList<>();

		ReflectionTestUtil.setFieldValue(
			editCommerceDiscountQualifiersMVCActionCommand,
			"_commerceDiscountOrderTypeRelService",
			ProxyUtil.newProxyInstance(
				CommerceDiscountOrderTypeRelService.class.getClassLoader(),
				new Class<?>[] {CommerceDiscountOrderTypeRelService.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals(
							"deleteCommerceDiscountOrderTypeRel")) {

						commerceDiscountOrderTypeRelIds.add((Long)args[0]);

						return null;
					}

					Assert.assertEquals(
						"getCommerceDiscountOrderTypeRels", methodName);
					Assert.assertEquals(1L, args[0]);

					return Arrays.asList(
						_createCommerceDiscountOrderTypeRel(2),
						_createCommerceDiscountOrderTypeRel(3));
				}));

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.addParameter(
			Constants.CMD, Constants.UPDATE);
		mockLiferayPortletActionRequest.addParameter("commerceDiscountId", "1");
		mockLiferayPortletActionRequest.addParameter(
			"orderTypeQualifiers", "all");

		editCommerceDiscountQualifiersMVCActionCommand.doProcessAction(
			mockLiferayPortletActionRequest, null);

		Assert.assertEquals(
			Arrays.asList(2L, 3L), commerceDiscountOrderTypeRelIds);
	}

	private CommerceDiscountOrderTypeRel _createCommerceDiscountOrderTypeRel(
		long commerceDiscountOrderTypeRelId) {

		return (CommerceDiscountOrderTypeRel)ProxyUtil.newProxyInstance(
			CommerceDiscountOrderTypeRel.class.getClassLoader(),
			new Class<?>[] {CommerceDiscountOrderTypeRel.class},
			(proxy, method, args) -> commerceDiscountOrderTypeRelId);
	}

}