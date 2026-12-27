/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.pop.notifications.internal.scheduler;

import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.pop.MessageListener;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.MimeMessage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Shuyang Zhou
 */
public class POPNotificationsSchedulerJobConfigurationTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testNotifyMessageListenersWithUnreadableMessage()
		throws Exception {

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();
		String id = RandomTestUtil.randomString();
		List<String> senders = new ArrayList<>();

		ServiceRegistration<MessageListener> serviceRegistration =
			bundleContext.registerService(
				MessageListener.class,
				new MessageListener() {

					@Override
					public boolean accept(
						String from, List<String> recipients, Message message) {

						return true;
					}

					@Override
					public void deliver(
						String from, List<String> recipients, Message message) {

						senders.add(from);
					}

					@Override
					public String getId() {
						return id;
					}

				},
				null);

		POPNotificationsSchedulerJobConfiguration
			popNotificationsSchedulerJobConfiguration =
				new POPNotificationsSchedulerJobConfiguration();

		popNotificationsSchedulerJobConfiguration.activate(bundleContext);

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				POPNotificationsSchedulerJobConfiguration.class.getName(),
				LoggerTestUtil.ERROR)) {

			ReflectionTestUtil.invoke(
				popNotificationsSchedulerJobConfiguration,
				"_notifyMessageListeners", new Class<?>[] {Message[].class},
				(Object)new Message[] {
					_createMessage(
						"one@liferay.com", RandomTestUtil.randomString()),
					_createMessage("<two@liferay.com", "<2@liferay.com>"),
					_createMessage(
						"three@liferay.com", RandomTestUtil.randomString())
				});

			Assert.assertEquals(
				Arrays.asList("one@liferay.com", "three@liferay.com"), senders);

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"Unable to process message <2@liferay.com>",
				logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.ERROR, logEntry.getPriority());

			Throwable throwable = logEntry.getThrowable();

			Assert.assertEquals(AddressException.class, throwable.getClass());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}
		finally {
			popNotificationsSchedulerJobConfiguration.deactivate();

			serviceRegistration.unregister();
		}
	}

	private Message _createMessage(String from, String messageId)
		throws Exception {

		Message message = new MimeMessage((Session)null);

		message.setHeader("From", from);
		message.setHeader("Message-ID", messageId);

		return message;
	}

}