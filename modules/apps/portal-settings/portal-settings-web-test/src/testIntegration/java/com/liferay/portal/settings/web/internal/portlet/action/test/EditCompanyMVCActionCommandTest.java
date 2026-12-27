/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.settings.web.internal.portlet.action.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.CompanyVirtualHostException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.ListType;
import com.liferay.portal.kernel.model.ListTypeConstants;
import com.liferay.portal.kernel.model.Website;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.service.ListTypeLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.WebsiteLocalService;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.portlet.MockPortletSession;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.PrefsPropsUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PermissionCheckerMethodTestRule;

import jakarta.portlet.PortletPreferences;

import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Mariano Álvaro Sáiz
 */
@RunWith(Arquillian.class)
public class EditCompanyMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(),
			PermissionCheckerMethodTestRule.INSTANCE);

	@Before
	public void setUp() throws Exception {
		PortletPreferences portletPreferences = PrefsPropsUtil.getPreferences(
			TestPropsValues.getCompanyId());

		portletPreferences.setValue(_LEGACY_KEY, _LEGACY_VALUE);

		portletPreferences.store();
	}

	@After
	public void tearDown() throws Exception {
		PortletPreferences portletPreferences = PrefsPropsUtil.getPreferences(
			TestPropsValues.getCompanyId());

		portletPreferences.reset(_LEGACY_KEY);

		portletPreferences.store();
	}

	@Test
	public void testProcessAction() throws Exception {
		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			_getMockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.addParameter(
			"virtualHostname", "-" + RandomTestUtil.randomString());

		Assert.assertFalse(
			_editCompanyMVCActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse()));

		Assert.assertTrue(
			SessionErrors.contains(
				mockLiferayPortletActionRequest,
				CompanyVirtualHostException.class.getName()));

		Assert.assertEquals(
			_LEGACY_VALUE,
			PrefsPropsUtil.getString(
				TestPropsValues.getCompanyId(), _LEGACY_KEY));

		Assert.assertTrue(
			_editCompanyMVCActionCommand.processAction(
				_getMockLiferayPortletActionRequest(),
				new MockLiferayPortletActionResponse()));

		Assert.assertNull(
			PrefsPropsUtil.getString(
				TestPropsValues.getCompanyId(), _LEGACY_KEY));

		_testProcessActionWithWebsite();
	}

	private MockLiferayPortletActionRequest
			_getMockLiferayPortletActionRequest()
		throws Exception {

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest() {

				@Override
				public String[] getParameterValues(String name) {
					Map<String, String[]> parameterMap = getParameterMap();

					return parameterMap.get(name);
				}

			};

		mockLiferayPortletActionRequest.addParameter(
			"discardLegacyKey", "adminEmailUserAddedBody");
		mockLiferayPortletActionRequest.addParameter(
			Constants.CMD, Constants.UPDATE);
		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.COMPANY_ID, TestPropsValues.getCompanyId());

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setLayout(
			_layoutLocalService.getLayout(
				_portal.getControlPanelPlid(TestPropsValues.getCompanyId())));

		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockLiferayPortletActionRequest.setPortletSession(
			new MockPortletSession());

		return mockLiferayPortletActionRequest;
	}

	private void _testProcessActionWithWebsite() throws Exception {
		List<ListType> listTypes = _listTypeLocalService.getListTypes(
			TestPropsValues.getCompanyId(), ListTypeConstants.COMPANY_WEBSITE);

		ListType listType = listTypes.get(0);

		Website website = _websiteLocalService.addWebsite(
			RandomTestUtil.randomString(), TestPropsValues.getUserId(),
			Company.class.getName(), TestPropsValues.getCompanyId(),
			"http://" + RandomTestUtil.randomString() + ".example.com",
			listType.getListTypeId(), false, new ServiceContext());

		List<Website> websites = _updateWebsites(
			"http://www.example.org", website);

		Website updatedWebsite = websites.get(0);

		Assert.assertEquals(
			website.getExternalReferenceCode(),
			updatedWebsite.getExternalReferenceCode());
		Assert.assertEquals("http://www.example.org", updatedWebsite.getUrl());

		Assert.assertEquals(websites.toString(), 1, websites.size());

		websites = _updateWebsites(StringPool.BLANK, website);

		Assert.assertEquals(websites.toString(), 0, websites.size());
	}

	private List<Website> _updateWebsites(String url, Website website)
		throws Exception {

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			_getMockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.addParameter(
			"websiteId0", String.valueOf(website.getWebsiteId()));
		mockLiferayPortletActionRequest.addParameter(
			"websiteListTypeId0", String.valueOf(website.getListTypeId()));
		mockLiferayPortletActionRequest.addParameter("websitesIndexes", "0");
		mockLiferayPortletActionRequest.addParameter("websiteUrl0", url);

		Assert.assertTrue(
			_editCompanyMVCActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse()));

		return _websiteLocalService.getWebsites(
			TestPropsValues.getCompanyId(), Company.class.getName(),
			TestPropsValues.getCompanyId());
	}

	private static final String _LEGACY_KEY = "adminEmailUserAddedBody_en_US";

	private static final String _LEGACY_VALUE = RandomTestUtil.randomString();

	@Inject(filter = "mvc.command.name=/portal_settings/edit_company")
	private MVCActionCommand _editCompanyMVCActionCommand;

	@Inject
	private LayoutLocalService _layoutLocalService;

	@Inject
	private ListTypeLocalService _listTypeLocalService;

	@Inject
	private Portal _portal;

	@Inject
	private WebsiteLocalService _websiteLocalService;

}