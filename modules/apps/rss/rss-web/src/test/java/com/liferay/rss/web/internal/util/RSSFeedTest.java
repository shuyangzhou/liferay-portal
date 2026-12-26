/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.rss.web.internal.util;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.webcache.WebCacheItem;
import com.liferay.portal.kernel.webcache.WebCachePoolUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class RSSFeedTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetSyndFeedWithUnavailableFeed() {
		try (MockedStatic<WebCachePoolUtil> webCachePoolUtilMockedStatic =
				Mockito.mockStatic(WebCachePoolUtil.class)) {

			RSSFeed rssFeed = new RSSFeed(
				null, "http://" + RandomTestUtil.randomString() + ".com",
				RandomTestUtil.randomString());

			Assert.assertNull(rssFeed.getSyndFeed());

			webCachePoolUtilMockedStatic.verify(
				() -> WebCachePoolUtil.get(
					Mockito.anyString(), Mockito.any(WebCacheItem.class)));
		}
	}

}