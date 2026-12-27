/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.asset.categories.model.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.asset.kernel.model.AssetVocabularyDisplay;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.Collections;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Igor Spasic
 */
@RunWith(Arquillian.class)
public class AssetVocabularyDisplayTest {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testGetPage() {
		_testGetPage(0, 20, 0);
		_testGetPage(1, 0, 20);
		_testGetPage(2, 20, 40);
	}

	private void _testGetPage(int expectedPage, int start, int end) {
		AssetVocabularyDisplay assetVocabularyDisplay =
			new AssetVocabularyDisplay(
				Collections.emptyList(), RandomTestUtil.randomInt(), start,
				end);

		Assert.assertEquals(expectedPage, assetVocabularyDisplay.getPage());
	}

}