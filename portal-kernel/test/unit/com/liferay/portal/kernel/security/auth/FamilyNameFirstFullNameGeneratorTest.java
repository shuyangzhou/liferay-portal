/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.security.auth;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class FamilyNameFirstFullNameGeneratorTest {

	@Test
	public void testSplitFullName() {
		_testSplitFullName("", "", "", "");
		_testSplitFullName("Able", "", "", "Able");
		_testSplitFullName("Able", "", "Baker", " Baker   Able ");
		_testSplitFullName("Able", "", "Baker", "Baker Able");
		_testSplitFullName(
			"Able", "Charlie Dog", "Baker", "Baker  Able  Charlie  Dog");
		_testSplitFullName(
			"Able", "Charlie Dog", "Baker", "Baker Able Charlie Dog");
	}

	private void _testSplitFullName(
		String expectedFirstName, String expectedMiddleName,
		String expectedLastName, String fullName) {

		FullNameGenerator fullNameGenerator =
			new FamilyNameFirstFullNameGenerator();

		Assert.assertArrayEquals(
			new String[] {
				expectedFirstName, expectedMiddleName, expectedLastName
			},
			fullNameGenerator.splitFullName(fullName));
	}

}