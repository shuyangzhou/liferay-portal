/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.sharepoint.rest.repository.internal.search.kql;

import com.liferay.document.library.repository.external.search.ExtRepositoryQueryMapper;
import com.liferay.portal.kernel.search.BooleanClauseOccur;
import com.liferay.portal.kernel.search.BooleanQuery;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.TermQuery;
import com.liferay.portal.kernel.search.TermRangeQuery;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class KQLQueryVisitorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testVisitQueryWithBooleanQuery() {
		BooleanQuery booleanQuery = new BooleanQuery();

		booleanQuery.add(
			new TermQuery(Field.TITLE, "a"), BooleanClauseOccur.MUST_NOT);
		booleanQuery.add(
			new TermQuery(Field.USER_NAME, "b"), BooleanClauseOccur.MUST_NOT);

		_assertKQLQuery(
			"(NOT (Title:\"a\" OR Author:\"b\"))",
			_kqlQueryVisitor.visitQuery(booleanQuery));
	}

	@Test
	public void testVisitQueryWithTermQuery() {
		_assertKQLQuery(
			"LastModifiedTime:1970-01-02T00:00:00Z",
			_kqlQueryVisitor.visitQuery(
				new TermQuery(Field.MODIFIED_DATE, "86400000")));
	}

	@Test
	public void testVisitQueryWithTermRangeQuery() {
		_assertKQLQuery(
			"Created:1970-01-01T00:00:00Z..1970-01-02T00:00:00Z",
			_kqlQueryVisitor.visitQuery(
				new TermRangeQuery(
					Field.CREATE_DATE, "0", "86400000", true, true)));
		_assertKQLQuery(
			"LastModifiedTime:1970-01-01T00:00:00Z..1970-01-02T00:00:00Z",
			_kqlQueryVisitor.visitQuery(
				new TermRangeQuery(
					Field.MODIFIED_DATE, "0", "86400000", true, true)));
	}

	private void _assertKQLQuery(String expected, KQLQuery kqlQuery) {
		Assert.assertEquals(expected, kqlQuery.toString());
	}

	private final KQLQueryVisitor _kqlQueryVisitor = new KQLQueryVisitor(
		new ExtRepositoryQueryMapper() {

			@Override
			public Date formatDateParameterValue(
				String fieldName, String fieldValue) {

				return new Date(GetterUtil.getLong(fieldValue));
			}

			@Override
			public String formatParameterValue(
				String fieldName, String fieldValue) {

				return fieldValue;
			}

		},
		RandomTestUtil.randomString());

}