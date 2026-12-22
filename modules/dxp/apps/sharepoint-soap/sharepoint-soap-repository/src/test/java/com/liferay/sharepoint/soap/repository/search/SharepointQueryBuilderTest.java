/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.sharepoint.soap.repository.search;

import com.liferay.document.library.repository.external.search.ExtRepositoryQueryMapper;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.BooleanQuery;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.SearchContext;
import com.liferay.portal.kernel.search.TermQuery;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.sharepoint.soap.repository.SharepointWSRepository;
import com.liferay.sharepoint.soap.repository.connector.SharepointConnection;
import com.liferay.sharepoint.soap.repository.connector.SharepointConnectionInfo;

import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class SharepointQueryBuilderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetQueryWithMustNotClauses() throws Exception {
		SharepointConnection sharepointConnection = Mockito.mock(
			SharepointConnection.class);

		Mockito.when(
			sharepointConnection.getSharepointConnectionInfo()
		).thenReturn(
			new SharepointConnectionInfo(
				SharepointConnection.ServerVersion.SHAREPOINT_2013, "http",
				RandomTestUtil.randomString(), RandomTestUtil.randomInt(), "",
				RandomTestUtil.randomString(), RandomTestUtil.randomString(),
				RandomTestUtil.randomString(), RandomTestUtil.randomString())
		);

		BooleanQuery booleanQuery = new BooleanQuery();

		booleanQuery.add(
			new TermQuery(Field.NAME, "a"), BooleanClauseOccur.MUST_NOT);
		booleanQuery.add(
			new TermQuery(Field.NAME, "b"), BooleanClauseOccur.MUST_NOT);

		SharepointQueryBuilder sharepointQueryBuilder =
			new SharepointQueryBuilder(
				new SharepointWSRepository() {

					@Override
					public SharepointConnection getSharepointConnection() {
						return sharepointConnection;
					}

				},
				new SearchContext(), booleanQuery,
				new ExtRepositoryQueryMapper() {

					@Override
					public Date formatDateParameterValue(
						String fieldName, String fieldValue) {

						return null;
					}

					@Override
					public String formatParameterValue(
						String fieldName, String fieldValue) {

						return fieldValue;
					}

				});

		Assert.assertEquals(
			StringBundler.concat(
				"<Query><Where><And><Neq><FieldRef Name=\"FileLeafRef\">",
				"</FieldRef><Value Type=\"TEXT\">a</Value></Neq><Neq>",
				"<FieldRef Name=\"FileLeafRef\"></FieldRef><Value ",
				"Type=\"TEXT\">b</Value></Neq></And></Where></Query>"),
			String.valueOf(sharepointQueryBuilder.getQuery()));
	}

}