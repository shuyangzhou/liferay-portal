/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.web.internal.display.context.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.module.util.BundleUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletRenderRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletRenderResponse;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletURL;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;
import com.liferay.portlet.test.MockActionURL;
import com.liferay.trash.TrashHelper;
import com.liferay.wiki.model.WikiNode;
import com.liferay.wiki.model.WikiPage;
import com.liferay.wiki.service.WikiPageLocalService;
import com.liferay.wiki.test.util.WikiTestUtil;

import jakarta.portlet.ActionURL;
import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Constructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Shuyang Zhou
 */
@RunWith(Arquillian.class)
public class WikiListPagesDisplayContextTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		_group = GroupTestUtil.addGroup();

		Bundle bundle = FrameworkUtil.getBundle(
			WikiListPagesDisplayContextTest.class);

		bundle = BundleUtil.getBundle(
			bundle.getBundleContext(), "com.liferay.wiki.web");

		Class<?> clazz = bundle.loadClass(
			"com.liferay.wiki.web.internal.display.context." +
				"WikiListPagesDisplayContext");

		_constructor = clazz.getConstructor(
			HttpServletRequest.class, TrashHelper.class, WikiNode.class);
	}

	@Test
	public void testGetActionDropdownItemsDiscardDraft() throws Exception {
		WikiNode wikiNode = WikiTestUtil.addNode(_group.getGroupId());

		WikiPage approvedWikiPage = WikiTestUtil.addPage(
			_group.getGroupId(), wikiNode.getNodeId(), true);

		WikiPage draftWikiPage = WikiTestUtil.updatePage(
			approvedWikiPage, TestPropsValues.getUserId(),
			approvedWikiPage.getTitle(), RandomTestUtil.randomString(), false,
			ServiceContextTestUtil.getServiceContext(_group.getGroupId()));

		Assert.assertTrue(draftWikiPage.isDraft());

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		MockLiferayPortletRenderRequest mockLiferayPortletRenderRequest =
			new MockLiferayPortletRenderRequest(mockHttpServletRequest);

		mockLiferayPortletRenderRequest.setAttribute(
			mockLiferayPortletRenderRequest.getPortletName() + "-" +
				WebKeys.CURRENT_PORTLET_URL,
			new MockLiferayPortletURL());

		mockHttpServletRequest.removeAttribute(
			JavaConstants.JAKARTA_PORTLET_CONFIG);
		mockHttpServletRequest.setAttribute(
			JavaConstants.JAKARTA_PORTLET_REQUEST,
			mockLiferayPortletRenderRequest);

		List<MockActionURL> mockActionURLs = new ArrayList<>();

		mockHttpServletRequest.setAttribute(
			JavaConstants.JAKARTA_PORTLET_RESPONSE,
			new MockLiferayPortletRenderResponse() {

				@Override
				public <T extends PortletURL & ActionURL> T createActionURL() {
					MockActionURL mockActionURL = new MockActionURL();

					mockActionURLs.add(mockActionURL);

					return (T)mockActionURL;
				}

			});

		ThemeDisplay themeDisplay = _getThemeDisplay();

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		List<Map<String, Object>> actionDropdownItems =
			ReflectionTestUtil.invoke(
				_constructor.newInstance(
					mockHttpServletRequest, _trashHelper, wikiNode),
				"getActionDropdownItems", new Class<?>[] {WikiPage.class},
				draftWikiPage);

		MockActionURL deleteMockActionURL = null;

		for (Map<String, Object> actionDropdownItem : actionDropdownItems) {
			Map<String, Object> data =
				(Map<String, Object>)actionDropdownItem.get("data");

			if ((data == null) ||
				!Objects.equals(data.get("action"), "delete")) {

				continue;
			}

			for (MockActionURL mockActionURL : mockActionURLs) {
				if (!Objects.equals(
						mockActionURL.toString(), data.get("deleteURL"))) {

					continue;
				}

				deleteMockActionURL = mockActionURL;
			}
		}

		Assert.assertNotNull(deleteMockActionURL);

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);
		mockLiferayPortletActionRequest.setParameters(
			deleteMockActionURL.getParameterMap());

		_mvcActionCommand.processAction(
			mockLiferayPortletActionRequest,
			new MockLiferayPortletActionResponse());

		WikiPage wikiPage = _wikiPageLocalService.fetchPage(
			wikiNode.getNodeId(), approvedWikiPage.getTitle());

		Assert.assertEquals(
			approvedWikiPage.getVersion(), wikiPage.getVersion(), 0);

		Assert.assertNull(
			_wikiPageLocalService.fetchPage(
				wikiNode.getNodeId(), approvedWikiPage.getTitle(),
				draftWikiPage.getVersion()));
	}

	private ThemeDisplay _getThemeDisplay() throws Exception {
		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setCompany(
			_companyLocalService.getCompany(_group.getCompanyId()));

		Layout layout = _layoutLocalService.getLayout(
			_portal.getControlPanelPlid(_group.getCompanyId()));

		themeDisplay.setLayout(layout);
		themeDisplay.setLayoutSet(layout.getLayoutSet());

		themeDisplay.setLocale(LocaleUtil.getDefault());
		themeDisplay.setPermissionChecker(
			PermissionThreadLocal.getPermissionChecker());
		themeDisplay.setScopeGroupId(_group.getGroupId());
		themeDisplay.setSiteGroupId(_group.getGroupId());
		themeDisplay.setUser(TestPropsValues.getUser());

		return themeDisplay;
	}

	@Inject
	private CompanyLocalService _companyLocalService;

	private Constructor<?> _constructor;

	@DeleteAfterTestRun
	private Group _group;

	@Inject
	private LayoutLocalService _layoutLocalService;

	@Inject(filter = "mvc.command.name=/wiki/edit_page")
	private MVCActionCommand _mvcActionCommand;

	@Inject
	private Portal _portal;

	@Inject
	private TrashHelper _trashHelper;

	@Inject
	private WikiPageLocalService _wikiPageLocalService;

}