/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.product.navigation.product.menu.web.internal.portlet.action;

import com.liferay.layout.util.LayoutsTree;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutConstants;
import com.liferay.portal.kernel.model.impl.VirtualLayout;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.service.LayoutService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayResourceResponse;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.PropsValues;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.product.navigation.product.menu.helper.ProductNavigationProductMenuHelper;

import jakarta.portlet.ResourceRequest;
import jakarta.portlet.ResourceResponse;

import jakarta.servlet.http.HttpServletRequest;

import java.io.ByteArrayOutputStream;

import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Mario Leandro
 */
public class GetLayoutsMVCResourceCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDoServeResource() throws Exception {
		GetLayoutsMVCResourceCommand getLayoutsMVCResourceCommand =
			new GetLayoutsMVCResourceCommand();

		HttpServletRequest httpServletRequest = Mockito.mock(
			HttpServletRequest.class);
		Portal portal = Mockito.mock(Portal.class);
		ResourceRequest resourceRequest = Mockito.mock(ResourceRequest.class);

		Mockito.when(
			portal.getHttpServletRequest(resourceRequest)
		).thenReturn(
			httpServletRequest
		);

		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_portal", portal);
		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_productNavigationProductMenuHelper",
			Mockito.mock(ProductNavigationProductMenuHelper.class));

		ResourceResponse resourceResponse = Mockito.mock(
			ResourceResponse.class);

		getLayoutsMVCResourceCommand.doServeResource(
			resourceRequest, resourceResponse);

		Mockito.verifyNoInteractions(resourceResponse);

		_testDoServeResourceWithUserGroupLayout();
	}

	private void _testDoServeResourceWithUserGroupLayout() throws Exception {
		GetLayoutsMVCResourceCommand getLayoutsMVCResourceCommand =
			new GetLayoutsMVCResourceCommand();

		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_jsonFactory",
			JSONFactoryUtil.getJSONFactory());

		LayoutLocalService layoutLocalService = Mockito.mock(
			LayoutLocalService.class);

		Layout layout = Mockito.mock(Layout.class);
		long userGroupGroupId = RandomTestUtil.randomLong();

		Mockito.when(
			layout.getGroupId()
		).thenReturn(
			userGroupGroupId
		);

		long selPlid = RandomTestUtil.randomLong();

		Mockito.when(
			layoutLocalService.fetchLayout(selPlid)
		).thenReturn(
			layout
		);

		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_layoutLocalService",
			layoutLocalService);

		LayoutService layoutService = Mockito.mock(LayoutService.class);
		long scopeGroupId = RandomTestUtil.randomLong();

		Mockito.when(
			layoutService.getLayouts(
				scopeGroupId, false, LayoutConstants.DEFAULT_PARENT_LAYOUT_ID)
		).thenReturn(
			List.of(new VirtualLayout(layout, Mockito.mock(Group.class)))
		);

		long parentLayoutId = RandomTestUtil.randomLong();

		Mockito.when(
			layoutService.getLayoutsCount(
				userGroupGroupId, false, parentLayoutId)
		).thenReturn(
			PropsValues.LAYOUT_MANAGE_PAGES_INITIAL_CHILDREN + 1
		);

		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_layoutService", layoutService);

		ThemeDisplay themeDisplay = Mockito.mock(ThemeDisplay.class);

		Mockito.when(
			themeDisplay.getScopeGroupId()
		).thenReturn(
			scopeGroupId
		);

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockHttpServletRequest.setParameter(
			"parentLayoutId", String.valueOf(parentLayoutId));
		mockHttpServletRequest.setParameter("selPlid", String.valueOf(selPlid));

		JSONArray jsonArray = JSONUtil.put(RandomTestUtil.randomString());
		LayoutsTree layoutsTree = Mockito.mock(LayoutsTree.class);

		Mockito.when(
			layoutsTree.getLayoutsJSONArray(
				null, userGroupGroupId, mockHttpServletRequest, true, true,
				true, parentLayoutId, false, "productMenuPagesTree")
		).thenReturn(
			jsonArray
		);

		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_layoutsTree", layoutsTree);

		Portal portal = Mockito.mock(Portal.class);
		ResourceRequest resourceRequest = Mockito.mock(ResourceRequest.class);

		Mockito.when(
			portal.getHttpServletRequest(resourceRequest)
		).thenReturn(
			mockHttpServletRequest
		);

		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_portal", portal);

		ProductNavigationProductMenuHelper productNavigationProductMenuHelper =
			Mockito.mock(ProductNavigationProductMenuHelper.class);

		Mockito.when(
			productNavigationProductMenuHelper.isShowProductMenu(
				mockHttpServletRequest)
		).thenReturn(
			true
		);

		ReflectionTestUtil.setFieldValue(
			getLayoutsMVCResourceCommand, "_productNavigationProductMenuHelper",
			productNavigationProductMenuHelper);

		MockLiferayResourceResponse mockLiferayResourceResponse =
			new MockLiferayResourceResponse();

		getLayoutsMVCResourceCommand.doServeResource(
			resourceRequest, mockLiferayResourceResponse);

		ByteArrayOutputStream byteArrayOutputStream =
			(ByteArrayOutputStream)
				mockLiferayResourceResponse.getPortletOutputStream();

		JSONObject jsonObject = JSONFactoryUtil.createJSONObject(
			byteArrayOutputStream.toString());

		Assert.assertTrue(jsonObject.getBoolean("hasMoreElements"));
		Assert.assertEquals(
			jsonArray.toString(),
			String.valueOf(jsonObject.getJSONArray("items")));
	}

}