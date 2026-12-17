/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.page.template.util.comparator;

import com.liferay.layout.page.template.model.LayoutPageTemplateCollection;
import com.liferay.layout.page.template.model.LayoutPageTemplateCollectionWrapper;
import com.liferay.layout.page.template.model.LayoutPageTemplateEntry;
import com.liferay.layout.page.template.model.LayoutPageTemplateEntryWrapper;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class LayoutPageTemplateCollectionLayoutPageTemplateEntryComparatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCreateDateComparator() {
		_assertCompare(
			LayoutPageTemplateCollectionLayoutPageTemplateEntryCreateDateComparator.
				getInstance(true),
			LayoutPageTemplateCollectionLayoutPageTemplateEntryCreateDateComparator.
				getInstance(false));
	}

	@Test
	public void testModifiedDateComparator() {
		_assertCompare(
			LayoutPageTemplateCollectionLayoutPageTemplateEntryModifiedDateComparator.
				getInstance(true),
			LayoutPageTemplateCollectionLayoutPageTemplateEntryModifiedDateComparator.
				getInstance(false));
	}

	@Test
	public void testNameComparator() {
		_assertCompare(
			LayoutPageTemplateCollectionLayoutPageTemplateEntryNameComparator.
				getInstance(true),
			LayoutPageTemplateCollectionLayoutPageTemplateEntryNameComparator.
				getInstance(false));
	}

	private void _assertCompare(
		OrderByComparator<Object> ascendingOrderByComparator,
		OrderByComparator<Object> descendingOrderByComparator) {

		_assertCompare(
			ascendingOrderByComparator, descendingOrderByComparator,
			_createLayoutPageTemplateCollection(new Date(1000), "a"),
			_createLayoutPageTemplateCollection(new Date(2000), "b"));
		_assertCompare(
			ascendingOrderByComparator, descendingOrderByComparator,
			_createLayoutPageTemplateEntry(new Date(1000), "a"),
			_createLayoutPageTemplateEntry(new Date(2000), "b"));
	}

	private void _assertCompare(
		OrderByComparator<Object> ascendingOrderByComparator,
		OrderByComparator<Object> descendingOrderByComparator, Object object1,
		Object object2) {

		Assert.assertTrue(
			ascendingOrderByComparator.compare(object1, object2) < 0);
		Assert.assertTrue(
			descendingOrderByComparator.compare(object1, object2) > 0);
	}

	private LayoutPageTemplateCollection _createLayoutPageTemplateCollection(
		Date date, String name) {

		return new LayoutPageTemplateCollectionWrapper(null) {

			@Override
			public Date getCreateDate() {
				return date;
			}

			@Override
			public Date getModifiedDate() {
				return date;
			}

			@Override
			public String getName() {
				return name;
			}

		};
	}

	private LayoutPageTemplateEntry _createLayoutPageTemplateEntry(
		Date date, String name) {

		return new LayoutPageTemplateEntryWrapper(null) {

			@Override
			public Date getCreateDate() {
				return date;
			}

			@Override
			public Date getModifiedDate() {
				return date;
			}

			@Override
			public String getName() {
				return name;
			}

		};
	}

}