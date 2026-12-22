/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.model.impl;

import com.liferay.commerce.product.model.CPDefinitionLocalization;
import com.liferay.portal.kernel.model.ModelHints;
import com.liferay.portal.kernel.model.ModelHintsUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Objects;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPDefinitionImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_modelHints = ModelHintsUtil.getModelHints();

		ModelHintsUtil modelHintsUtil = new ModelHintsUtil();

		modelHintsUtil.setModelHints(
			(ModelHints)ProxyUtil.newProxyInstance(
				ModelHints.class.getClassLoader(),
				new Class<?>[] {ModelHints.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "getMaxLength") &&
						Objects.equals(
							args[0],
							CPDefinitionLocalization.class.getName()) &&
						Objects.equals(args[1], "metaKeywords")) {

						return 255;
					}

					return Integer.MAX_VALUE;
				}));
	}

	@After
	public void tearDown() {
		ModelHintsUtil modelHintsUtil = new ModelHintsUtil();

		modelHintsUtil.setModelHints(_modelHints);
	}

	@Test
	public void testValidateMetaKeyword() {
		Assert.assertNull(
			CPDefinitionImpl.validateMetaKeyword(
				RandomTestUtil.randomString(255)));
		Assert.assertNotNull(
			CPDefinitionImpl.validateMetaKeyword(
				RandomTestUtil.randomString(256)));
	}

	private ModelHints _modelHints;

}