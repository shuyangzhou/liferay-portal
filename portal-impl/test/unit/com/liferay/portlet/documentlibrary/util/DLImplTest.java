/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portlet.documentlibrary.util;

import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class DLImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testCompareVersions() {
		DLImpl dlImpl = new DLImpl();

		Assert.assertEquals(-1, dlImpl.compareVersions("1.0~a", "1.1~b"));
		Assert.assertEquals(0, dlImpl.compareVersions("1.1~a", "1.1~b"));
		Assert.assertEquals(-1, dlImpl.compareVersions("1.1~a.index", "1.0~b"));
		Assert.assertEquals(-1, dlImpl.compareVersions("1.9~a", "1.10~b"));
	}

}