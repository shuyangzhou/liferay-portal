/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.content.marketing.platform.web.internal.display.context;

import com.liferay.frontend.taglib.clay.servlet.taglib.util.TabsItem;
import com.liferay.object.model.ObjectEntry;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ViewProjectMembersSummarySectionDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetTabsItems() throws Exception {
		ViewProjectMembersSummarySectionDisplayContext
			viewProjectMembersSummarySectionDisplayContext =
				new ViewProjectMembersSummarySectionDisplayContext(
					(GroupLocalService)ProxyUtil.newProxyInstance(
						GroupLocalService.class.getClassLoader(),
						new Class<?>[] {GroupLocalService.class},
						(proxy, method, args) -> null),
					null,
					(HttpServletRequest)ProxyUtil.newProxyInstance(
						HttpServletRequest.class.getClassLoader(),
						new Class<?>[] {HttpServletRequest.class},
						(proxy, method, args) -> null),
					(Language)ProxyUtil.newProxyInstance(
						Language.class.getClassLoader(),
						new Class<?>[] {Language.class},
						(proxy, method, args) -> args[1]),
					(ObjectEntry)ProxyUtil.newProxyInstance(
						ObjectEntry.class.getClassLoader(),
						new Class<?>[] {ObjectEntry.class},
						(proxy, method, args) -> 0L),
					null, null);

		List<TabsItem> tabsItems =
			viewProjectMembersSummarySectionDisplayContext.getTabsItems();

		TabsItem tabsItem = tabsItems.get(0);

		Assert.assertEquals(Boolean.TRUE, tabsItem.get("active"));
		Assert.assertEquals("users", tabsItem.get("label"));

		tabsItem = tabsItems.get(1);

		Assert.assertNull(tabsItem.get("active"));
		Assert.assertEquals("user-groups", tabsItem.get("label"));

		Assert.assertEquals(tabsItems.toString(), 2, tabsItems.size());
	}

}