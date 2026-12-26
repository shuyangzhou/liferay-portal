/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.web.internal.servlet.taglib.util;

import com.liferay.fragment.model.FragmentEntry;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Eudaldo Alonso
 */
public class InheritedFragmentEntryActionDropdownItemsProviderTest
	extends BaseActionDropdownItemsProviderTestCase {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetActionDropdowns() throws Exception {
		_testGetActionDropdowns("copy-to", "export");

		Mockito.when(
			_fragmentEntry.isTypeReact()
		).thenReturn(
			true
		);

		_testGetActionDropdowns("copy-to");

		Mockito.when(
			_fragmentEntry.isMarketplace()
		).thenReturn(
			true
		);

		_testGetActionDropdowns();
	}

	private void _testGetActionDropdowns(String... labels) throws Exception {
		setUpFragmentPermission(true);

		InheritedFragmentEntryActionDropdownItemsProvider
			inheritedFragmentEntryActionDropdownItemsProvider =
				new InheritedFragmentEntryActionDropdownItemsProvider(
					_fragmentEntry, renderRequest, renderResponse);

		assertDropdownItemsInCorrectOrder(
			inheritedFragmentEntryActionDropdownItemsProvider.
				getActionDropdownItems(),
			labels);
	}

	private final FragmentEntry _fragmentEntry = Mockito.mock(
		FragmentEntry.class);

}