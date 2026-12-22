/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.experiment.web.internal.product.navigation.control.menu;

import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ProxyFactory;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.segments.service.SegmentsExperienceLocalService;
import com.liferay.segments.service.SegmentsExperimentService;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class SegmentsExperimentProductNavigationControlMenuEntryTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetSegmentsExperienceIdOfMissingExperience()
		throws Exception {

		SegmentsExperimentProductNavigationControlMenuEntry
			segmentsExperimentProductNavigationControlMenuEntry =
				new SegmentsExperimentProductNavigationControlMenuEntry();

		ReflectionTestUtil.setFieldValue(
			segmentsExperimentProductNavigationControlMenuEntry,
			"_segmentsExperienceLocalService",
			ProxyFactory.newDummyInstance(
				SegmentsExperienceLocalService.class));
		ReflectionTestUtil.setFieldValue(
			segmentsExperimentProductNavigationControlMenuEntry,
			"_segmentsExperimentService",
			ProxyFactory.newDummyInstance(SegmentsExperimentService.class));

		Assert.assertEquals(
			-1,
			(long)ReflectionTestUtil.invoke(
				segmentsExperimentProductNavigationControlMenuEntry,
				"_getSegmentsExperienceId",
				new Class<?>[] {long.class, ThemeDisplay.class},
				RandomTestUtil.randomLong(), new ThemeDisplay()));
	}

}