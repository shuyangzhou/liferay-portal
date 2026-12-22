/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.asah.connector.internal.util;

import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.segments.asah.connector.internal.client.model.DXPVariantMetric;
import com.liferay.segments.asah.connector.internal.client.model.Experiment;
import com.liferay.segments.asah.connector.internal.client.model.Metric;
import com.liferay.segments.model.SegmentsExperimentRel;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class SegmentsExperimentUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		JSONFactoryUtil jsonFactoryUtil = new JSONFactoryUtil();

		jsonFactoryUtil.setJSONFactory(new JSONFactoryImpl());
	}

	@Test
	public void testToSegmentsExperimentRelJSONObject() throws Exception {
		Metric metric = new Metric();

		metric.setDXPVariantMetrics(
			Arrays.asList(
				_createDXPVariantMetric(false, "variant1", 10F),
				_createDXPVariantMetric(false, "variant2", 20F),
				_createDXPVariantMetric(
					true, RandomTestUtil.randomString(),
					RandomTestUtil.randomFloat())));
		metric.setProcessedDate(new Date());

		Experiment experiment = new Experiment();

		experiment.setMetrics(Collections.singletonList(metric));

		_assertSegmentsExperimentVariantImprovement(
			experiment, "variant1", "10.0");
		_assertSegmentsExperimentVariantImprovement(
			experiment, "variant2", "20.0");
	}

	private void _assertSegmentsExperimentVariantImprovement(
			Experiment experiment, String segmentsExperienceKey,
			String segmentsExperimentVariantImprovement)
		throws Exception {

		JSONObject jsonObject =
			SegmentsExperimentUtil.toSegmentsExperimentRelJSONObject(
				experiment, LocaleUtil.US,
				_createSegmentsExperimentRel(segmentsExperienceKey));

		Assert.assertEquals(
			segmentsExperimentVariantImprovement,
			jsonObject.getString("segmentsExperimentVariantImprovement"));
	}

	private DXPVariantMetric _createDXPVariantMetric(
		boolean control, String dxpVariantId, float improvement) {

		DXPVariantMetric dxpVariantMetric = new DXPVariantMetric();

		dxpVariantMetric.setControl(control);
		dxpVariantMetric.setDXPVariantId(dxpVariantId);
		dxpVariantMetric.setImprovement(improvement);

		return dxpVariantMetric;
	}

	private SegmentsExperimentRel _createSegmentsExperimentRel(
		String segmentsExperienceKey) {

		Map<String, Object> map = HashMapBuilder.<String, Object>put(
			"getName", segmentsExperienceKey
		).put(
			"getSegmentsExperienceId", RandomTestUtil.randomLong()
		).put(
			"getSegmentsExperienceKey", segmentsExperienceKey
		).put(
			"getSegmentsExperimentId", RandomTestUtil.randomLong()
		).put(
			"getSegmentsExperimentRelId", RandomTestUtil.randomLong()
		).put(
			"getSplit", RandomTestUtil.randomDouble()
		).put(
			"isControl", false
		).build();

		return (SegmentsExperimentRel)ProxyUtil.newProxyInstance(
			SegmentsExperimentUtilTest.class.getClassLoader(),
			new Class<?>[] {SegmentsExperimentRel.class},
			(proxy, method, args) -> map.get(method.getName()));
	}

}