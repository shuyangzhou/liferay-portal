/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.search.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.knowledge.base.model.KBArticle;
import com.liferay.knowledge.base.service.KBArticleLocalServiceUtil;
import com.liferay.knowledge.base.test.util.KBTestUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.Hits;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.search.IndexerRegistryUtil;
import com.liferay.portal.kernel.search.Summary;
import com.liferay.portal.kernel.search.highlight.HighlightUtil;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.SearchContextTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Akhash Ramprakash
 */
@RunWith(Arquillian.class)
public class KBArticleIndexerTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();
		_indexer = IndexerRegistryUtil.getIndexer(KBArticle.class);
	}

	@Test
	public void testGetSummary() throws Exception {
		KBArticle kbArticle = KBTestUtil.addKBArticle(_group.getGroupId());

		Document document = _indexer.getDocument(kbArticle);

		String title = StringBundler.concat(
			HighlightUtil.HIGHLIGHT_TAG_OPEN, kbArticle.getTitle(),
			HighlightUtil.HIGHLIGHT_TAG_CLOSE);

		document.addText(
			Field.SNIPPET + StringPool.UNDERLINE + Field.TITLE, title);

		String content = StringBundler.concat(
			HighlightUtil.HIGHLIGHT_TAG_OPEN, "match",
			HighlightUtil.HIGHLIGHT_TAG_CLOSE);

		document.addText(Field.SNIPPET, content);

		Summary summary = _indexer.getSummary(
			document, LocaleUtil.US, document.get(Field.SNIPPET));

		Assert.assertNotNull(summary);
		Assert.assertEquals(title, summary.getTitle());
		Assert.assertEquals(content, summary.getContent());
	}

	@Test
	public void testSearchWithDraft() throws Exception {
		KBArticle kbArticle = KBTestUtil.addKBArticle(_group.getGroupId());

		ServiceContext serviceContext =
			ServiceContextTestUtil.getServiceContext(_group.getGroupId());

		serviceContext.setWorkflowAction(WorkflowConstants.ACTION_SAVE_DRAFT);

		KBArticleLocalServiceUtil.updateKBArticle(
			kbArticle.getUserId(), kbArticle.getResourcePrimKey(),
			RandomTestUtil.randomString(), kbArticle.getContent(),
			kbArticle.getDescription(), null, null, kbArticle.getDisplayDate(),
			null, null, null, null, serviceContext);

		_assertSearch(kbArticle.getTitle());

		_indexer.reindex(
			KBArticle.class.getName(), kbArticle.getResourcePrimKey());

		_assertSearch(kbArticle.getTitle());

		_indexer.reindexCompany(kbArticle.getCompanyId());

		_assertSearch(kbArticle.getTitle());
	}

	@Test
	public void testSearchWithExpiredKBArticle() throws Exception {
		KBArticle kbArticle = KBTestUtil.addKBArticle(_group.getGroupId());

		_assertSearch(kbArticle.getTitle());

		KBArticleLocalServiceUtil.expireKBArticle(
			kbArticle.getUserId(), kbArticle.getResourcePrimKey(),
			ServiceContextTestUtil.getServiceContext(_group.getGroupId()));

		_assertSearch();
	}

	private void _assertSearch(String... titles) throws Exception {
		Hits hits = _indexer.search(
			SearchContextTestUtil.getSearchContext(_group.getGroupId()));

		List<String> documentTitles = TransformUtil.transformToList(
			hits.getDocs(), document -> document.get(Field.TITLE));

		Assert.assertEquals(Arrays.asList(titles), documentTitles);
	}

	@DeleteAfterTestRun
	private Group _group;

	private Indexer<KBArticle> _indexer;

}