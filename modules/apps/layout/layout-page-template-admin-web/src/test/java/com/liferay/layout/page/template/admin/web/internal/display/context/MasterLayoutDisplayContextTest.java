/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.page.template.admin.web.internal.display.context;

import com.liferay.layout.page.template.constants.LayoutPageTemplateEntryTypeConstants;
import com.liferay.layout.page.template.model.LayoutPageTemplateEntry;
import com.liferay.layout.page.template.service.LayoutPageTemplateEntryLocalServiceUtil;
import com.liferay.layout.page.template.service.LayoutPageTemplateEntryServiceUtil;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.portlet.PortalPreferences;
import com.liferay.portal.kernel.portlet.PortletPreferencesFactoryUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletRenderRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletRenderResponse;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class MasterLayoutDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		LanguageUtil languageUtil = new LanguageUtil();

		languageUtil.setLanguage(Mockito.mock(Language.class));

		Mockito.when(
			_httpServletRequest.getAttribute(WebKeys.THEME_DISPLAY)
		).thenReturn(
			Mockito.mock(ThemeDisplay.class)
		);

		Mockito.when(
			_httpServletRequest.getParameter("orderByCol")
		).thenReturn(
			"name"
		);

		Mockito.when(
			_httpServletRequest.getParameter("orderByType")
		).thenReturn(
			"asc"
		);

		_layoutPageTemplateEntryLocalServiceUtilMockedStatic.when(
			() ->
				LayoutPageTemplateEntryLocalServiceUtil.
					createLayoutPageTemplateEntry(0)
		).thenReturn(
			Mockito.mock(LayoutPageTemplateEntry.class)
		);

		_layoutPageTemplateEntryServiceUtilMockedStatic.when(
			() ->
				LayoutPageTemplateEntryServiceUtil.getLayoutPageTemplateEntries(
					Mockito.anyLong(),
					Mockito.eq(
						LayoutPageTemplateEntryTypeConstants.MASTER_LAYOUT),
					Mockito.anyInt(), Mockito.anyInt(),
					Mockito.<OrderByComparator<LayoutPageTemplateEntry>>any())
		).thenAnswer(
			invocation -> {
				List<LayoutPageTemplateEntry> layoutPageTemplateEntries =
					new ArrayList<>();

				for (int i = invocation.getArgument(2, Integer.class);
					 i < invocation.getArgument(3, Integer.class); i++) {

					layoutPageTemplateEntries.add(
						Mockito.mock(LayoutPageTemplateEntry.class));
				}

				return layoutPageTemplateEntries;
			}
		);

		_layoutPageTemplateEntryServiceUtilMockedStatic.when(
			() ->
				LayoutPageTemplateEntryServiceUtil.
					getLayoutPageTemplateEntriesCount(
						Mockito.anyLong(),
						Mockito.eq(
							LayoutPageTemplateEntryTypeConstants.MASTER_LAYOUT))
		).thenReturn(
			10
		);

		_portletPreferencesFactoryUtilMockedStatic.when(
			() -> PortletPreferencesFactoryUtil.getPortalPreferences(
				_httpServletRequest)
		).thenReturn(
			Mockito.mock(PortalPreferences.class)
		);
	}

	@After
	public void tearDown() {
		_layoutPageTemplateEntryLocalServiceUtilMockedStatic.close();
		_layoutPageTemplateEntryServiceUtilMockedStatic.close();
		_portletPreferencesFactoryUtilMockedStatic.close();
	}

	@Test
	public void testGetMasterLayoutsSearchContainer() {
		_assertResultsSize(1);
		_assertResultsSize(2);
		_assertResultsSize(3);
	}

	private void _assertResultsSize(int cur) {
		MockLiferayPortletRenderRequest mockLiferayPortletRenderRequest =
			new MockLiferayPortletRenderRequest();

		mockLiferayPortletRenderRequest.setParameter(
			"cur", String.valueOf(cur));
		mockLiferayPortletRenderRequest.setParameter("delta", "4");

		MasterLayoutDisplayContext masterLayoutDisplayContext =
			new MasterLayoutDisplayContext(
				_httpServletRequest, mockLiferayPortletRenderRequest,
				new MockLiferayPortletRenderResponse());

		SearchContainer<LayoutPageTemplateEntry> searchContainer =
			masterLayoutDisplayContext.getMasterLayoutsSearchContainer();

		List<LayoutPageTemplateEntry> layoutPageTemplateEntries =
			searchContainer.getResults();

		Assert.assertEquals(
			layoutPageTemplateEntries.toString(), 4,
			layoutPageTemplateEntries.size());
	}

	private final HttpServletRequest _httpServletRequest = Mockito.mock(
		HttpServletRequest.class);
	private final MockedStatic<LayoutPageTemplateEntryLocalServiceUtil>
		_layoutPageTemplateEntryLocalServiceUtilMockedStatic =
			Mockito.mockStatic(LayoutPageTemplateEntryLocalServiceUtil.class);
	private final MockedStatic<LayoutPageTemplateEntryServiceUtil>
		_layoutPageTemplateEntryServiceUtilMockedStatic = Mockito.mockStatic(
			LayoutPageTemplateEntryServiceUtil.class);
	private final MockedStatic<PortletPreferencesFactoryUtil>
		_portletPreferencesFactoryUtilMockedStatic = Mockito.mockStatic(
			PortletPreferencesFactoryUtil.class);

}