/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.opener.google.drive.web.internal.display.context;

import com.liferay.document.library.display.context.DLUIItemKeys;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownGroupItemBuilder;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class DLOpenerGoogleDriveDLViewFileVersionDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testAddEditInGoogleDocsDropdownItem() {
		DropdownItem downloadDropdownItem = new DropdownItem();

		downloadDropdownItem.setKey(RandomTestUtil.randomString());

		DropdownItem editDropdownItem = new DropdownItem();

		editDropdownItem.setKey(DLUIItemKeys.EDIT);

		List<DropdownItem> groupDropdownItems = new ArrayList<>();

		groupDropdownItems.add(downloadDropdownItem);
		groupDropdownItems.add(editDropdownItem);

		List<DropdownItem> dropdownItems = new ArrayList<>();

		dropdownItems.add(
			DropdownGroupItemBuilder.setDropdownItems(
				groupDropdownItems
			).build());

		DLOpenerGoogleDriveDLViewFileVersionDisplayContext
			dlOpenerGoogleDriveDLViewFileVersionDisplayContext =
				new DLOpenerGoogleDriveDLViewFileVersionDisplayContext(
					null,
					(HttpServletRequest)ProxyUtil.newProxyInstance(
						HttpServletRequest.class.getClassLoader(),
						new Class<?>[] {HttpServletRequest.class},
						(proxy, method, args) -> new ThemeDisplay()),
					null, null, null, null, null, null, null);

		DropdownItem editInGoogleDocsDropdownItem = new DropdownItem();

		ReflectionTestUtil.invoke(
			dlOpenerGoogleDriveDLViewFileVersionDisplayContext,
			"_addEditInGoogleDocsDropdownItem",
			new Class<?>[] {List.class, DropdownItem.class}, dropdownItems,
			editInGoogleDocsDropdownItem);

		Assert.assertEquals(dropdownItems.toString(), 1, dropdownItems.size());
		Assert.assertSame(
			editInGoogleDocsDropdownItem, groupDropdownItems.get(2));

		Assert.assertEquals(
			groupDropdownItems.toString(), 3, groupDropdownItems.size());
	}

}