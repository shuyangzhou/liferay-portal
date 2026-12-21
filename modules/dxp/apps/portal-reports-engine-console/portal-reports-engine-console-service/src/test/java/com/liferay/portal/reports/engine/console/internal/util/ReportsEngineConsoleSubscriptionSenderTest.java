/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.reports.engine.console.internal.util;

import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ReportsEngineConsoleSubscriptionSenderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testSendNotificationToCurrentUser() throws Exception {
		TestReportsEngineConsoleSubscriptionSender
			testReportsEngineConsoleSubscriptionSender =
				new TestReportsEngineConsoleSubscriptionSender();

		long userId = RandomTestUtil.randomLong();

		testReportsEngineConsoleSubscriptionSender.setCurrentUserId(userId);

		testReportsEngineConsoleSubscriptionSender.send(
			(User)ProxyUtil.newProxyInstance(
				User.class.getClassLoader(), new Class<?>[] {User.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("getUserId")) {
						return userId;
					}

					throw new UnsupportedOperationException(name);
				}));

		Assert.assertEquals(
			Arrays.asList("sendEmailNotification"),
			testReportsEngineConsoleSubscriptionSender.getNotifications());
	}

	private static class TestReportsEngineConsoleSubscriptionSender
		extends ReportsEngineConsoleSubscriptionSender {

		public List<String> getNotifications() {
			return _notifications;
		}

		public void send(User user) throws Exception {
			sendNotification(user, true);
		}

		@Override
		protected void sendEmailNotification(User user) {
			_notifications.add("sendEmailNotification");
		}

		@Override
		protected void sendUserNotification(
			User user, boolean notifyImmediately) {

			_notifications.add("sendUserNotification");
		}

		private final List<String> _notifications = new ArrayList<>();

	}

}