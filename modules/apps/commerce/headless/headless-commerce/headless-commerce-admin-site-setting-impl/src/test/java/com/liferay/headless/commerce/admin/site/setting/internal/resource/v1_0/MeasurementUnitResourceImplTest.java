/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.admin.site.setting.internal.resource.v1_0;

import com.liferay.commerce.product.exception.CPMeasurementUnitTypeException;
import com.liferay.headless.commerce.admin.site.setting.dto.v1_0.MeasurementUnit;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class MeasurementUnitResourceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testPostMeasurementUnitWithUnknownType() throws Exception {
		MeasurementUnit measurementUnit = new MeasurementUnit();

		measurementUnit.setRate(RandomTestUtil.randomDouble());

		String type = RandomTestUtil.randomString();

		measurementUnit.setType(type);

		try {
			MeasurementUnitResourceImpl measurementUnitResourceImpl =
				new MeasurementUnitResourceImpl();

			measurementUnitResourceImpl.postMeasurementUnit(measurementUnit);

			Assert.fail();
		}
		catch (CPMeasurementUnitTypeException cpMeasurementUnitTypeException) {
			Assert.assertEquals(
				"Unable to find measurement unit with type " + type,
				cpMeasurementUnitTypeException.getMessage());
		}
	}

}