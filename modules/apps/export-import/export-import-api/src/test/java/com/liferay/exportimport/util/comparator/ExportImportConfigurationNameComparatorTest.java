/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.exportimport.util.comparator;

import com.liferay.exportimport.kernel.model.ExportImportConfiguration;
import com.liferay.exportimport.kernel.model.ExportImportConfigurationWrapper;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ExportImportConfigurationNameComparatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCompareSameName() {
		ExportImportConfiguration newerExportImportConfiguration =
			_createExportImportConfiguration(new Date(2000));
		ExportImportConfiguration olderExportImportConfiguration =
			_createExportImportConfiguration(new Date(1000));

		ExportImportConfigurationNameComparator
			exportImportConfigurationNameComparator =
				ExportImportConfigurationNameComparator.getInstance(true);

		Assert.assertEquals(
			-1,
			exportImportConfigurationNameComparator.compare(
				newerExportImportConfiguration,
				olderExportImportConfiguration));

		exportImportConfigurationNameComparator =
			ExportImportConfigurationNameComparator.getInstance(false);

		Assert.assertEquals(
			-1,
			exportImportConfigurationNameComparator.compare(
				olderExportImportConfiguration,
				newerExportImportConfiguration));
	}

	private ExportImportConfiguration _createExportImportConfiguration(
		Date createDate) {

		return new ExportImportConfigurationWrapper(null) {

			@Override
			public Date getCreateDate() {
				return createDate;
			}

			@Override
			public String getName() {
				return "name";
			}

		};
	}

}