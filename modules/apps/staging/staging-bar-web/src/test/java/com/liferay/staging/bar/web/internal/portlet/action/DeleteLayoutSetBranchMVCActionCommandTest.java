/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.staging.bar.web.internal.portlet.action;

import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.service.LayoutSetBranchServiceWrapper;
import com.liferay.portal.kernel.servlet.SessionMessages;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.portlet.PortletRequest;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class DeleteLayoutSetBranchMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_actionUtilMockedStatic = Mockito.mockStatic(ActionUtil.class);
		_sessionMessagesMockedStatic = Mockito.mockStatic(
			SessionMessages.class);
	}

	@After
	public void tearDown() {
		_actionUtilMockedStatic.close();
		_sessionMessagesMockedStatic.close();
	}

	@Test
	public void testDoProcessAction() throws Exception {
		DeleteLayoutSetBranchMVCActionCommand
			deleteLayoutSetBranchMVCActionCommand =
				new DeleteLayoutSetBranchMVCActionCommand();

		ReflectionTestUtil.setFieldValue(
			deleteLayoutSetBranchMVCActionCommand, "_layoutSetBranchService",
			new LayoutSetBranchServiceWrapper() {

				@Override
				public void deleteLayoutSetBranch(
					long currentLayoutPlid, long layoutSetBranchId) {
				}

			});

		Portal portal = Mockito.mock(Portal.class);
		String portletId = RandomTestUtil.randomString();

		Mockito.when(
			portal.getPortletId(Mockito.any(PortletRequest.class))
		).thenReturn(
			portletId
		);

		ReflectionTestUtil.setFieldValue(
			deleteLayoutSetBranchMVCActionCommand, "_portal", portal);

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		String layoutSetBranchId = String.valueOf(RandomTestUtil.randomLong());

		mockLiferayPortletActionRequest.addParameter(
			"currentLayoutSetBranchId", layoutSetBranchId);
		mockLiferayPortletActionRequest.addParameter(
			"layoutSetBranchId", layoutSetBranchId);

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setLayout(Mockito.mock(Layout.class));

		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		deleteLayoutSetBranchMVCActionCommand.doProcessAction(
			mockLiferayPortletActionRequest,
			new MockLiferayPortletActionResponse());

		_sessionMessagesMockedStatic.verify(
			() -> SessionMessages.add(
				mockLiferayPortletActionRequest,
				portletId + SessionMessages.KEY_SUFFIX_PORTLET_NOT_AJAXABLE));
	}

	private MockedStatic<ActionUtil> _actionUtilMockedStatic;
	private MockedStatic<SessionMessages> _sessionMessagesMockedStatic;

}