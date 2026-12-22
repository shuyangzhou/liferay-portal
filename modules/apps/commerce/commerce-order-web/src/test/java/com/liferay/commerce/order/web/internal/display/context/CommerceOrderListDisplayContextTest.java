/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.web.internal.display.context;

import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.portlet.LiferayPortletURL;
import com.liferay.portal.kernel.portlet.PortletURLFactory;
import com.liferay.portal.kernel.portlet.PortletURLFactoryUtil;
import com.liferay.portal.kernel.test.portlet.MockRenderRequest;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class CommerceOrderListDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetBulkActionDropdownItems() {
		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, new ThemeDisplay());

		LanguageUtil languageUtil = new LanguageUtil();

		languageUtil.setLanguage(
			(Language)ProxyUtil.newProxyInstance(
				Language.class.getClassLoader(),
				new Class<?>[] {Language.class},
				(proxy, method, args) -> "translated-" + args[1]));

		PortalUtil portalUtil = new PortalUtil();

		portalUtil.setPortal(
			(Portal)ProxyUtil.newProxyInstance(
				Portal.class.getClassLoader(), new Class<?>[] {Portal.class},
				(proxy, method, args) -> mockHttpServletRequest));

		PortletURLFactoryUtil portletURLFactoryUtil =
			new PortletURLFactoryUtil();

		portletURLFactoryUtil.setPortletURLFactory(
			(PortletURLFactory)ProxyUtil.newProxyInstance(
				PortletURLFactory.class.getClassLoader(),
				new Class<?>[] {PortletURLFactory.class},
				(proxy, method, args) -> ProxyUtil.newProxyInstance(
					LiferayPortletURL.class.getClassLoader(),
					new Class<?>[] {LiferayPortletURL.class},
					(urlProxy, urlMethod, urlArgs) -> null)));

		CommerceOrderListDisplayContext commerceOrderListDisplayContext =
			new CommerceOrderListDisplayContext(null, new MockRenderRequest());

		List<DropdownItem> dropdownItems =
			commerceOrderListDisplayContext.getBulkActionDropdownItems();

		DropdownItem dropdownItem = dropdownItems.get(0);

		Assert.assertEquals("translated-delete", dropdownItem.get("label"));

		Map<?, ?> data = (Map<?, ?>)dropdownItem.get("data");

		Assert.assertEquals("delete", data.get("method"));
		Assert.assertEquals("delete", data.get("permissionKey"));

		Assert.assertEquals(dropdownItems.toString(), 1, dropdownItems.size());
	}

}