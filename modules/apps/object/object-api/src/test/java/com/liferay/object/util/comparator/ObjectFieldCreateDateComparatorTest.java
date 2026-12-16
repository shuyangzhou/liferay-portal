/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.util.comparator;

import com.liferay.object.model.ObjectField;
import com.liferay.object.model.ObjectFieldWrapper;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ObjectFieldCreateDateComparatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCompare() {
		ObjectField newerObjectField = _createObjectField(2000);
		ObjectField olderObjectField = _createObjectField(1000);

		ObjectFieldCreateDateComparator
			ascendingObjectFieldCreateDateComparator =
				ObjectFieldCreateDateComparator.getInstance(true);

		Assert.assertEquals(
			-1,
			Integer.signum(
				ascendingObjectFieldCreateDateComparator.compare(
					olderObjectField, newerObjectField)));
		Assert.assertEquals(
			1,
			Integer.signum(
				ascendingObjectFieldCreateDateComparator.compare(
					newerObjectField, olderObjectField)));

		ObjectFieldCreateDateComparator
			descendingObjectFieldCreateDateComparator =
				ObjectFieldCreateDateComparator.getInstance(false);

		Assert.assertEquals(
			1,
			Integer.signum(
				descendingObjectFieldCreateDateComparator.compare(
					olderObjectField, newerObjectField)));
		Assert.assertEquals(
			-1,
			Integer.signum(
				descendingObjectFieldCreateDateComparator.compare(
					newerObjectField, olderObjectField)));
	}

	private ObjectField _createObjectField(long time) {
		return new ObjectFieldWrapper(null) {

			@Override
			public Date getCreateDate() {
				return new Date(time);
			}

		};
	}

}