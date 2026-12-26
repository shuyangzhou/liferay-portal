/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.reports.engine.console.jasper.internal.fill.manager;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.reports.engine.ReportFormat;
import com.liferay.portal.reports.engine.ReportRequest;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.text.ParseException;

import java.util.Date;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperReport;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class BaseReportFillManagerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetReportParameters() {
		JasperReport jasperReport = Mockito.mock(JasperReport.class);

		Mockito.when(
			jasperReport.getParameters()
		).thenReturn(
			new JRParameter[] {
				_createJRParameter("emptyDate"),
				_createJRParameter("invalidDate"),
				_createJRParameter("missingDate"),
				_createJRParameter("nullDate"), _createJRParameter("validDate")
			}
		);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				BaseReportFillManager.class.getName(), LoggerTestUtil.ERROR)) {

			Map<String, Object> reportParameters = ReflectionTestUtil.invoke(
				new EmptyReportFillManager(), "_getReportParameters",
				new Class<?>[] {JasperReport.class, ReportRequest.class},
				jasperReport,
				new ReportRequest(
					null, null,
					HashMapBuilder.put(
						"emptyDate", StringPool.BLANK
					).put(
						"invalidDate", "invalid"
					).put(
						"nullDate", StringPool.NULL
					).put(
						"validDate", "2026-12-21"
					).build(),
					ReportFormat.CSV.getValue()));

			Assert.assertEquals("invalid", reportParameters.get("invalidDate"));

			Date validDate = (Date)reportParameters.get("validDate");

			Assert.assertNotNull(validDate);

			Assert.assertEquals(
				reportParameters.toString(), 2, reportParameters.size());

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"invalid is not yyyy-MM-dd", logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.ERROR, logEntry.getPriority());

			Throwable throwable = logEntry.getThrowable();

			Assert.assertSame(ParseException.class, throwable.getClass());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}
	}

	private JRParameter _createJRParameter(String name) {
		return (JRParameter)ProxyUtil.newProxyInstance(
			JRParameter.class.getClassLoader(),
			new Class<?>[] {JRParameter.class},
			(proxy, method, args) -> {
				String methodName = method.getName();

				if (methodName.equals("getName")) {
					return name;
				}

				if (methodName.equals("getValueClass")) {
					return Date.class;
				}

				return null;
			});
	}

}