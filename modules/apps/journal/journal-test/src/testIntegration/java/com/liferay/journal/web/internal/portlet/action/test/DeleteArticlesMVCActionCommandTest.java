/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.web.internal.portlet.action.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.journal.constants.JournalFolderConstants;
import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalService;
import com.liferay.journal.test.util.JournalTestUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Jürgen Kappler
 */
@RunWith(Arquillian.class)
public class DeleteArticlesMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();
	}

	@Test
	public void testDoProcessAction() throws Exception {
		JournalArticle articleVersion1 = JournalTestUtil.addArticle(
			_group.getGroupId(),
			JournalFolderConstants.DEFAULT_PARENT_FOLDER_ID);

		JournalArticle articleVersion2 = JournalTestUtil.updateArticle(
			articleVersion1, RandomTestUtil.randomString(),
			articleVersion1.getContent(), true, false,
			ServiceContextTestUtil.getServiceContext(_group.getGroupId()));

		_deleteArticles(articleVersion1);

		JournalArticle persistedJournalArticle =
			_journalArticleLocalService.fetchArticle(
				_group.getGroupId(), articleVersion1.getArticleId(),
				articleVersion1.getVersion());

		Assert.assertNull(persistedJournalArticle);

		persistedJournalArticle = _journalArticleLocalService.getArticle(
			_group.getGroupId(), articleVersion1.getArticleId());

		Assert.assertFalse(persistedJournalArticle.isInTrash());

		_deleteArticles(articleVersion2);

		persistedJournalArticle =
			_journalArticleLocalService.fetchLatestArticle(
				articleVersion2.getResourcePrimKey(),
				WorkflowConstants.STATUS_IN_TRASH);

		Assert.assertNotNull(persistedJournalArticle);

		_testDoProcessActionWithAllVersions();
	}

	private void _deleteArticles(JournalArticle... articles) throws Exception {
		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest() {

				@Override
				public HttpServletRequest getOriginalHttpServletRequest() {
					return new MockHttpServletRequest();
				}

			};

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setCompany(
			_companyLocalService.getCompany(_group.getCompanyId()));
		themeDisplay.setScopeGroupId(_group.getGroupId());
		themeDisplay.setUser(TestPropsValues.getUser());

		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockLiferayPortletActionRequest.setParameter(
			"groupId", String.valueOf(_group.getGroupId()));
		mockLiferayPortletActionRequest.setParameter(
			"rowIds",
			TransformUtil.transform(
				articles,
				article ->
					article.getArticleId() + "_version_" + article.getVersion(),
				String.class));

		_mvcActionCommand.processAction(
			mockLiferayPortletActionRequest,
			new MockLiferayPortletActionResponse());
	}

	private void _testDoProcessActionWithAllVersions() throws Exception {
		JournalArticle articleVersion1 = JournalTestUtil.addArticle(
			_group.getGroupId(),
			JournalFolderConstants.DEFAULT_PARENT_FOLDER_ID);

		articleVersion1.setVersion(9.9);

		articleVersion1 = _journalArticleLocalService.updateJournalArticle(
			articleVersion1);

		JournalArticle articleVersion2 = JournalTestUtil.updateArticle(
			articleVersion1, RandomTestUtil.randomString(),
			articleVersion1.getContent(), true, false,
			ServiceContextTestUtil.getServiceContext(_group.getGroupId()));

		Assert.assertEquals(10, articleVersion2.getVersion(), 0);

		_deleteArticles(articleVersion1, articleVersion2);

		Assert.assertNull(
			_journalArticleLocalService.fetchJournalArticle(
				articleVersion1.getId()));

		articleVersion2 = _journalArticleLocalService.getJournalArticle(
			articleVersion2.getId());

		Assert.assertTrue(articleVersion2.isInTrash());
	}

	@Inject
	private CompanyLocalService _companyLocalService;

	@DeleteAfterTestRun
	private Group _group;

	@Inject
	private JournalArticleLocalService _journalArticleLocalService;

	@Inject(filter = "mvc.command.name=/journal/delete_articles")
	private MVCActionCommand _mvcActionCommand;

}