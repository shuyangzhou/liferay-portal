/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.analytics.reports.web.internal.portlet.action;

import com.liferay.analytics.reports.web.internal.model.ReferringURL;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class GetReferralTrafficSourcesMVCResourceCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetReferringURLsJSONArray() {
		List<ReferringURL> referringURLs = new ArrayList<>();

		for (int i = 1; i <= 12; i++) {
			referringURLs.add(new ReferringURL(i, "https://url" + i));
		}

		JSONArray jsonArray = ReflectionTestUtil.invoke(
			new GetReferralTrafficSourcesMVCResourceCommand(),
			"_getReferringURLsJSONArray", new Class<?>[] {List.class},
			referringURLs);

		for (int i = 0; i < jsonArray.length(); i++) {
			JSONObject jsonObject = jsonArray.getJSONObject(i);

			Assert.assertEquals(12 - i, jsonObject.getInt("trafficAmount"));
			Assert.assertEquals(
				"https://url" + (12 - i), jsonObject.getString("url"));
		}

		Assert.assertEquals(jsonArray.toString(), 10, jsonArray.length());
	}

}