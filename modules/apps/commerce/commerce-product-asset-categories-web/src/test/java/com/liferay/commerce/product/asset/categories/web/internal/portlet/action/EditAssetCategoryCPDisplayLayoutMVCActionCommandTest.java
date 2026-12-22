/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.asset.categories.web.internal.portlet.action;

import com.liferay.commerce.product.service.CPDisplayLayoutService;
import com.liferay.portal.kernel.exception.NoSuchLayoutException;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.portlet.MockLiferayPortletActionRequest;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class EditAssetCategoryCPDisplayLayoutMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDoProcessActionWithDeletedLayout() throws Exception {
		EditAssetCategoryCPDisplayLayoutMVCActionCommand
			editAssetCategoryCPDisplayLayoutMVCActionCommand =
				new EditAssetCategoryCPDisplayLayoutMVCActionCommand();

		NoSuchLayoutException noSuchLayoutException1 =
			new NoSuchLayoutException();

		ReflectionTestUtil.setFieldValue(
			editAssetCategoryCPDisplayLayoutMVCActionCommand,
			"_cpDisplayLayoutService",
			ProxyUtil.newProxyInstance(
				CPDisplayLayoutService.class.getClassLoader(),
				new Class<?>[] {CPDisplayLayoutService.class},
				(proxy, method, args) -> {
					Assert.assertEquals(
						"updateCPDisplayLayout", method.getName());

					throw noSuchLayoutException1;
				}));

		MockLiferayPortletActionRequest mockLiferayPortletActionRequest =
			new MockLiferayPortletActionRequest();

		mockLiferayPortletActionRequest.addParameter(
			Constants.CMD, Constants.UPDATE);
		mockLiferayPortletActionRequest.addParameter("classPK", "2");
		mockLiferayPortletActionRequest.addParameter("cpDisplayLayoutId", "1");

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				EditAssetCategoryCPDisplayLayoutMVCActionCommand.class.
					getName(),
				LoggerTestUtil.ERROR)) {

			try {
				editAssetCategoryCPDisplayLayoutMVCActionCommand.
					doProcessAction(mockLiferayPortletActionRequest, null);

				Assert.fail();
			}
			catch (NoSuchLayoutException noSuchLayoutException2) {
				Assert.assertSame(
					noSuchLayoutException1, noSuchLayoutException2);
			}

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals("null", logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.ERROR, logEntry.getPriority());
			Assert.assertSame(noSuchLayoutException1, logEntry.getThrowable());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}
	}

}