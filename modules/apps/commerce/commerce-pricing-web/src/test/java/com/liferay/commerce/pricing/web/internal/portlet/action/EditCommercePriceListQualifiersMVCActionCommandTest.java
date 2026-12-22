/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.pricing.web.internal.portlet.action;

import com.liferay.commerce.price.list.model.CommercePriceListOrderTypeRel;
import com.liferay.commerce.price.list.service.CommercePriceListAccountRelService;
import com.liferay.commerce.price.list.service.CommercePriceListOrderTypeRelService;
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
public class EditCommercePriceListQualifiersMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDoProcessAction() throws Exception {
		EditCommercePriceListQualifiersMVCActionCommand
			editCommercePriceListQualifiersMVCActionCommand =
				new EditCommercePriceListQualifiersMVCActionCommand();

		ReflectionTestUtil.setFieldValue(
			editCommercePriceListQualifiersMVCActionCommand,
			"_commercePriceListAccountRelService",
			ProxyUtil.newProxyInstance(
				CommercePriceListAccountRelService.class.getClassLoader(),
				new Class<?>[] {CommercePriceListAccountRelService.class},
				(proxy, method, args) -> 0));

		List<Long> commercePriceListOrderTypeRelIds = new ArrayList<>();

		ReflectionTestUtil.setFieldValue(
			editCommercePriceListQualifiersMVCActionCommand,
			"_commercePriceListOrderTypeRelService",
			ProxyUtil.newProxyInstance(
				CommercePriceListOrderTypeRelService.class.getClassLoader(),
				new Class<?>[] {CommercePriceListOrderTypeRelService.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals(
							"deleteCommercePriceListOrderTypeRel")) {

						commercePriceListOrderTypeRelIds.add((Long)args[0]);

						return null;
					}

					Assert.assertEquals(
						"getCommercePriceListOrderTypeRels", methodName);
					Assert.assertEquals(1L, args[0]);

					return Arrays.asList(
						_createCommercePriceListOrderTypeRel(2),
						_createCommercePriceListOrderTypeRel(3));
				}));

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.addParameter(
			Constants.CMD, Constants.UPDATE);
		mockLiferayPortletActionRequest.addParameter(
			"commercePriceListId", "1");
		mockLiferayPortletActionRequest.addParameter(
			"orderTypeQualifiers", "all");

		editCommercePriceListQualifiersMVCActionCommand.doProcessAction(
			mockLiferayPortletActionRequest, null);

		Assert.assertEquals(
			Arrays.asList(2L, 3L), commercePriceListOrderTypeRelIds);
	}

	private CommercePriceListOrderTypeRel _createCommercePriceListOrderTypeRel(
		long commercePriceListOrderTypeRelId) {

		return (CommercePriceListOrderTypeRel)ProxyUtil.newProxyInstance(
			CommercePriceListOrderTypeRel.class.getClassLoader(),
			new Class<?>[] {CommercePriceListOrderTypeRel.class},
			(proxy, method, args) -> commercePriceListOrderTypeRelId);
	}

}