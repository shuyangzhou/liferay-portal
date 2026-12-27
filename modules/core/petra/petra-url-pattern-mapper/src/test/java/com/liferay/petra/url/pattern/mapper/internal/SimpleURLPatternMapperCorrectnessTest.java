/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.petra.url.pattern.mapper.internal;

import com.liferay.petra.url.pattern.mapper.URLPatternMapper;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.CodeCoverageAssertor;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Arthur Chan
 */
public class SimpleURLPatternMapperCorrectnessTest
	extends BaseURLPatternMapperCorrectnessTestCase {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new CodeCoverageAssertor() {

				@Override
				public void appendAssertClasses(List<Class<?>> assertClasses) {
					assertClasses.add(SimpleURLPatternMapper.class);
				}

			},
			LiferayUnitTestRule.INSTANCE);

	@Test
	public void testConstructor() {
		try {
			createURLPatternMapper(
				new HashMap() {
					{
						put("", 0);
					}
				});

			Assert.fail();
		}
		catch (IllegalArgumentException illegalArgumentException) {
		}

		try {
			createURLPatternMapper(
				new HashMap() {
					{
						put(null, 0);
					}
				});

			Assert.fail();
		}
		catch (IllegalArgumentException illegalArgumentException) {
		}
	}

	@Test
	public void testExactURLPattern() {
		_testExactURLPattern("*", "");
		_testExactURLPattern("*.a.b", "/test.a.b");
		_testExactURLPattern("*.a/b", "/test.a/b");
		_testExactURLPattern("*ab", "ab");
		_testExactURLPattern("/ /*", "/ /test");
		_testExactURLPattern("/%20/*", "/%20/test");
	}

	@Override
	protected URLPatternMapper<Integer> createURLPatternMapper(
		Map<String, Integer> values) {

		return new SimpleURLPatternMapper<>(values);
	}

	private void _testExactURLPattern(String urlPattern, String otherURLPath) {
		URLPatternMapper<Integer> urlPatternMapper = createURLPatternMapper(
			Collections.singletonMap(urlPattern, 0));

		Assert.assertNull(urlPatternMapper.getValue(otherURLPath));
		Assert.assertEquals(
			Integer.valueOf(0), urlPatternMapper.getValue(urlPattern));
	}

}