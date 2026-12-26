/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.repository.model;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class FileEntryWrapperTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetExternalReferenceCode() {
		String externalReferenceCode = RandomTestUtil.randomString();

		FileEntryWrapper fileEntryWrapper = new FileEntryWrapper(
			new FileEntryWrapper(null) {

				@Override
				public String getExternalReferenceCode() {
					return externalReferenceCode;
				}

			});

		Assert.assertEquals(
			externalReferenceCode, fileEntryWrapper.getExternalReferenceCode());
	}

}