/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.content.web.internal.portlet.action.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.commerce.constants.CommercePortletKeys;
import com.liferay.commerce.exception.CommerceOrderImporterTypeException;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutConstants;
import com.liferay.portal.kernel.portlet.PortletConfigFactoryUtil;
import com.liferay.portal.kernel.portlet.PortletURLFactory;
import com.liferay.portal.kernel.portlet.PortletURLFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.service.PortletLocalService;
import com.liferay.portal.kernel.servlet.SessionErrors;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionResponse;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletURL;
import com.liferay.portal.kernel.test.portlet.MockPortletSession;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.upload.UploadPortletRequest;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.ContentTypes;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.SystemProperties;
import com.liferay.portal.kernel.util.TempFileEntryUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.io.ByteArrayInputStream;
import java.io.File;

import java.nio.file.Files;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Stefano Motta
 */
@RunWith(Arquillian.class)
public class ImportCSVMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@Test
	@TestInfo("LPD-120067")
	public void testProcessAction() throws Exception {
		String csv = "sku,quantity\n" + RandomTestUtil.randomString() + ",1";

		byte[] bytes = csv.getBytes();

		String fileName = RandomTestUtil.randomString() + ".csv";

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		ThemeDisplay themeDisplay = new ThemeDisplay();

		Company company = _companyLocalService.getCompany(
			TestPropsValues.getCompanyId());

		themeDisplay.setCompany(company);

		Layout layout = _layoutLocalService.createLayout(0);

		layout.setType(LayoutConstants.TYPE_CONTROL_PANEL);

		themeDisplay.setLayout(layout);

		themeDisplay.setUser(TestPropsValues.getUser());

		mockLiferayPortletActionRequest.setAttribute(
			JavaConstants.JAKARTA_PORTLET_CONFIG,
			PortletConfigFactoryUtil.create(
				_portletLocalService.getPortletById(
					CommercePortletKeys.COMMERCE_OPEN_ORDER_CONTENT),
				null));
		mockLiferayPortletActionRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		mockLiferayPortletActionRequest.setPortletSession(
			new MockPortletSession());

		ReflectionTestUtil.setFieldValue(
			_mvcActionCommand, "_portal",
			ProxyUtil.newProxyInstance(
				ImportCSVMVCActionCommandTest.class.getClassLoader(),
				new Class<?>[] {Portal.class},
				(portalProxy, portalMethod, portalArgs) -> {
					if (!Objects.equals(
							portalMethod.getName(),
							"getUploadPortletRequest")) {

						return portalMethod.invoke(_portal, portalArgs);
					}

					return ProxyUtil.newProxyInstance(
						ImportCSVMVCActionCommandTest.class.getClassLoader(),
						new Class<?>[] {UploadPortletRequest.class},
						(uploadProxy, uploadMethod, uploadArgs) -> {
							String name = uploadMethod.getName();

							if (name.equals("getContentType")) {
								return ContentTypes.TEXT_CSV;
							}
							else if (name.equals("getFileAsStream")) {
								return new ByteArrayInputStream(bytes);
							}
							else if (name.equals("getFileName")) {
								return fileName;
							}
							else if (name.equals("getSize")) {
								return Long.valueOf(bytes.length);
							}

							return null;
						});
				}));

		PortletURLFactory portletURLFactory =
			PortletURLFactoryUtil.getPortletURLFactory();
		PortletURLFactoryUtil portletURLFactoryUtil =
			new PortletURLFactoryUtil();

		portletURLFactoryUtil.setPortletURLFactory(
			(PortletURLFactory)ProxyUtil.newProxyInstance(
				ImportCSVMVCActionCommandTest.class.getClassLoader(),
				new Class<?>[] {PortletURLFactory.class},
				(proxy, method, args) -> {
					if (!Objects.equals(method.getName(), "create")) {
						return method.invoke(portletURLFactory, args);
					}

					return new MockLiferayPortletURL();
				}));

		try {
			_mvcActionCommand.processAction(
				mockLiferayPortletActionRequest,
				new MockLiferayPortletActionResponse());
		}
		finally {
			portletURLFactoryUtil.setPortletURLFactory(portletURLFactory);

			ReflectionTestUtil.setFieldValue(
				_mvcActionCommand, "_portal", _portal);
		}

		Assert.assertFalse(
			SessionErrors.contains(
				mockLiferayPortletActionRequest,
				CommerceOrderImporterTypeException.class));

		Assert.assertTrue(
			ArrayUtil.contains(
				TempFileEntryUtil.getTempFileNames(
					company.getGroupId(), TestPropsValues.getUserId(),
					"com.liferay.commerce.order.content.web.internal.portlet." +
						"action.ImportCSVMVCActionCommand"),
				fileName));

		File tempDir = new File(SystemProperties.get(SystemProperties.TMP_DIR));

		List<File> files = TransformUtil.unsafeTransformToList(
			tempDir.listFiles(),
			file -> {
				if (file.isFile() && (file.length() == bytes.length) &&
					Arrays.equals(bytes, Files.readAllBytes(file.toPath()))) {

					return file;
				}

				return null;
			});

		Assert.assertEquals(files.toString(), 0, files.size());
	}

	@Inject
	private CompanyLocalService _companyLocalService;

	@Inject
	private LayoutLocalService _layoutLocalService;

	@Inject(
		filter = "mvc.command.name=/commerce_open_order_content/import_csv",
		type = MVCActionCommand.class
	)
	private MVCActionCommand _mvcActionCommand;

	@Inject
	private Portal _portal;

	@Inject
	private PortletLocalService _portletLocalService;

}