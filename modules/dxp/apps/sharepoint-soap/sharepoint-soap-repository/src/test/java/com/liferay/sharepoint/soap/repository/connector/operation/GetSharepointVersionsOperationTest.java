/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.sharepoint.soap.repository.connector.operation;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.sharepoint.soap.repository.connector.SharepointObject;
import com.liferay.sharepoint.soap.repository.connector.SharepointVersion;

import com.microsoft.schemas.sharepoint.soap.GetVersionsResponseDocument;

import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class GetSharepointVersionsOperationTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetSharepointVersions() throws Exception {
		GetSharepointVersionsOperation getSharepointVersionsOperation =
			new GetSharepointVersionsOperation();

		List<SharepointVersion> sharepointVersions =
			getSharepointVersionsOperation.getSharepointVersions(
				new SharepointObject(
					null, null, null, false, null,
					"/" + RandomTestUtil.randomString(), Collections.emptySet(),
					1234, 0, null),
				GetVersionsResponseDocument.Factory.parse(
					StringBundler.concat(
						"<GetVersionsResponse xmlns=\"http://schemas.",
						"microsoft.com/sharepoint/soap/\"><GetVersionsResult>",
						"<results><result comments=\"\" createdBy=\"",
						RandomTestUtil.randomString(),
						"\" createdRaw=\"2026-01-01T00:00:00Z\" size=\"",
						RandomTestUtil.randomInt(), "\" url=\"http://",
						RandomTestUtil.randomString(), "\" version=\"@1.0\"/>",
						"</results></GetVersionsResult>",
						"</GetVersionsResponse>")));

		SharepointVersion sharepointVersion = sharepointVersions.get(0);

		Assert.assertEquals("1234@1.0", sharepointVersion.getId());
		Assert.assertEquals("1.0", sharepointVersion.getVersion());

		Assert.assertEquals(
			sharepointVersions.toString(), 1, sharepointVersions.size());
	}

}