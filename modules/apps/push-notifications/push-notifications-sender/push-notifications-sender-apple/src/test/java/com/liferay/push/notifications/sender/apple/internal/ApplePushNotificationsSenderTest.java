/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.push.notifications.sender.apple.internal;

import com.eatthepath.pushy.apns.PushNotificationResponse;
import com.eatthepath.pushy.apns.util.SimpleApnsPushNotification;

import com.liferay.portal.kernel.messaging.Message;
import com.liferay.portal.kernel.messaging.MessageBus;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.push.notifications.constants.PushNotificationsDestinationNames;

import java.time.Instant;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ApplePushNotificationsSenderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testHandleNotificationResponseRejected() {
		ApplePushNotificationsSender applePushNotificationsSender =
			new ApplePushNotificationsSender();

		List<Message> messages = new ArrayList<>();

		ReflectionTestUtil.setFieldValue(
			applePushNotificationsSender, "_messageBus",
			ProxyUtil.newProxyInstance(
				MessageBus.class.getClassLoader(),
				new Class<?>[] {MessageBus.class},
				(proxy, method, arguments) -> {
					if (Objects.equals(method.getName(), "sendMessage") &&
						Objects.equals(
							arguments[0],
							PushNotificationsDestinationNames.
								PUSH_NOTIFICATION_RESPONSE)) {

						messages.add((Message)arguments[1]);
					}

					return null;
				}));

		String token = RandomTestUtil.randomString();

		SimpleApnsPushNotification simpleApnsPushNotification =
			new SimpleApnsPushNotification(
				token, RandomTestUtil.randomString(),
				RandomTestUtil.randomString());

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				ApplePushNotificationsSender.class.getName(),
				LoggerTestUtil.WARN)) {

			ReflectionTestUtil.invoke(
				applePushNotificationsSender, "_handleNotificationResponse",
				new Class<?>[] {CompletableFuture.class},
				CompletableFuture.completedFuture(
					new PushNotificationResponse<SimpleApnsPushNotification>() {

						@Override
						public UUID getApnsId() {
							return null;
						}

						@Override
						public SimpleApnsPushNotification
							getPushNotification() {

							return simpleApnsPushNotification;
						}

						@Override
						public String getRejectionReason() {
							return "BadDeviceToken";
						}

						@Override
						public Optional<Instant>
							getTokenInvalidationTimestamp() {

							return Optional.empty();
						}

						@Override
						public boolean isAccepted() {
							return false;
						}

					}));

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			Assert.assertEquals(
				"The token is invalid as of unknown: BadDeviceToken",
				logEntry.getMessage());
			Assert.assertEquals(LoggerTestUtil.WARN, logEntry.getPriority());
			Assert.assertNull(logEntry.getThrowable());

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}

		Message message = messages.get(0);

		AppleResponse appleResponse = (AppleResponse)message.getPayload();

		Assert.assertEquals(token, appleResponse.getToken());

		Assert.assertEquals(messages.toString(), 1, messages.size());
	}

}