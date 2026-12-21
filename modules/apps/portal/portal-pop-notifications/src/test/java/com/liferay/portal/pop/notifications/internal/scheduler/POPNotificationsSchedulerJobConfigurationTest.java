/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.pop.notifications.internal.scheduler;

import com.liferay.mail.kernel.service.MailService;
import com.liferay.petra.function.UnsafeConsumer;
import com.liferay.petra.function.UnsafeRunnable;
import com.liferay.portal.kernel.service.CompanyLocalServiceWrapper;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class POPNotificationsSchedulerJobConfigurationTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetJobExecutorUnsafeRunnable() throws Exception {
		POPNotificationsSchedulerJobConfiguration
			popNotificationsSchedulerJobConfiguration =
				new POPNotificationsSchedulerJobConfiguration();

		ReflectionTestUtil.setFieldValue(
			popNotificationsSchedulerJobConfiguration, "_companyLocalService",
			new CompanyLocalServiceWrapper() {

				@Override
				public <E extends Exception> void forEachCompanyId(
						UnsafeConsumer<Long, E> unsafeConsumer)
					throws E {

					unsafeConsumer.accept(1L);
					unsafeConsumer.accept(2L);
				}

			});

		List<Long> companyIds = new ArrayList<>();
		RuntimeException runtimeException = new RuntimeException();

		ReflectionTestUtil.setFieldValue(
			popNotificationsSchedulerJobConfiguration, "_mailService",
			ProxyUtil.newProxyInstance(
				MailService.class.getClassLoader(),
				new Class<?>[] {MailService.class},
				(proxy, method, args) -> {
					if (Objects.equals(
							method.getName(),
							"isPOPServerNotificationsEnabled")) {

						return true;
					}

					if (Objects.equals(method.getName(), "getSession")) {
						companyIds.add((Long)args[0]);

						throw runtimeException;
					}

					throw new UnsupportedOperationException(method.toString());
				}));

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				POPNotificationsSchedulerJobConfiguration.class.getName(),
				LoggerTestUtil.ERROR)) {

			UnsafeRunnable<Exception> unsafeRunnable =
				popNotificationsSchedulerJobConfiguration.
					getJobExecutorUnsafeRunnable();

			unsafeRunnable.run();

			List<LogEntry> logEntries = logCapture.getLogEntries();

			for (int i = 0; i < logEntries.size(); i++) {
				LogEntry logEntry = logEntries.get(i);

				Assert.assertEquals(
					"Unable to get POP notifications for company " + (i + 1),
					logEntry.getMessage());
				Assert.assertEquals(
					LoggerTestUtil.ERROR, logEntry.getPriority());
				Assert.assertSame(runtimeException, logEntry.getThrowable());
			}

			Assert.assertEquals(logEntries.toString(), 2, logEntries.size());
		}

		Assert.assertEquals(Arrays.asList(1L, 2L), companyIds);
	}

}