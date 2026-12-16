/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.friendly.url.util.comparator;

import com.liferay.friendly.url.model.FriendlyURLEntryLocalization;
import com.liferay.friendly.url.model.FriendlyURLEntryLocalizationWrapper;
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
public class FriendlyURLEntryLocalizationComparatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCompare() {
		_assertSort(true, 1L, 2L, 3L);
		_assertSort(false, 3L, 2L, 1L);
	}

	private void _assertSort(
		boolean ascending, long... expectedFriendlyURLEntryLocalizationIds) {

		List<FriendlyURLEntryLocalization> friendlyURLEntryLocalizations =
			new ArrayList<>(
				Arrays.asList(
					_createFriendlyURLEntryLocalization(2L),
					_createFriendlyURLEntryLocalization(3L),
					_createFriendlyURLEntryLocalization(1L)));

		friendlyURLEntryLocalizations.sort(
			FriendlyURLEntryLocalizationComparator.getInstance(ascending));

		long[] friendlyURLEntryLocalizationIds =
			new long[friendlyURLEntryLocalizations.size()];

		for (int i = 0; i < friendlyURLEntryLocalizations.size(); i++) {
			FriendlyURLEntryLocalization friendlyURLEntryLocalization =
				friendlyURLEntryLocalizations.get(i);

			friendlyURLEntryLocalizationIds[i] =
				friendlyURLEntryLocalization.
					getFriendlyURLEntryLocalizationId();
		}

		Assert.assertArrayEquals(
			expectedFriendlyURLEntryLocalizationIds,
			friendlyURLEntryLocalizationIds);
	}

	private FriendlyURLEntryLocalization _createFriendlyURLEntryLocalization(
		long friendlyURLEntryLocalizationId) {

		return new FriendlyURLEntryLocalizationWrapper(null) {

			@Override
			public long getFriendlyURLEntryLocalizationId() {
				return friendlyURLEntryLocalizationId;
			}

		};
	}

}