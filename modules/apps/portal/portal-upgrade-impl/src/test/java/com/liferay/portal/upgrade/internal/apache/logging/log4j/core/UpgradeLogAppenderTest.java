/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.upgrade.internal.apache.logging.log4j.core;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.dao.db.DBManager;
import com.liferay.portal.kernel.dao.db.DBManagerUtil;
import com.liferay.portal.kernel.dao.db.DBType;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.upgrade.internal.recorder.UpgradeRecorder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.message.SimpleMessage;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class UpgradeLogAppenderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		DBManagerUtil.setDBManager(
			(DBManager)ProxyUtil.newProxyInstance(
				DBManager.class.getClassLoader(),
				new Class<?>[] {DBManager.class},
				(proxy, method, args) -> {
					if (Objects.equals(method.getName(), "getDBType")) {
						return DBType.HYPERSONIC;
					}

					throw new UnsupportedOperationException(method.toString());
				}));
	}

	@After
	public void tearDown() {
		DBManagerUtil.reset();
	}

	@Test
	public void testAppendNullMessage() {
		List<String> messages = new ArrayList<>();
		UpgradeLogAppender upgradeLogAppender = new UpgradeLogAppender();

		ReflectionTestUtil.setFieldValue(
			upgradeLogAppender, "_upgradeRecorder",
			new UpgradeRecorder() {

				@Override
				public void recordErrorMessage(
					String loggerName, String message, Throwable throwable) {

					messages.add(message);
				}

			});

		upgradeLogAppender.append(
			Log4jLogEvent.newBuilder(
			).setLevel(
				Level.ERROR
			).setLoggerName(
				UpgradeLogAppenderTest.class.getName()
			).setMessage(
				new SimpleMessage(StringPool.NULL)
			).build());
		upgradeLogAppender.append(
			Log4jLogEvent.newBuilder(
			).setLevel(
				Level.ERROR
			).setLoggerName(
				UpgradeLogAppenderTest.class.getName()
			).setMessage(
				new SimpleMessage(StringPool.NULL)
			).setThrown(
				new Exception()
			).build());
		upgradeLogAppender.append(
			Log4jLogEvent.newBuilder(
			).setLevel(
				Level.ERROR
			).setLoggerName(
				UpgradeLogAppenderTest.class.getName()
			).setMessage(
				new SimpleMessage(StringPool.NULL)
			).setThrown(
				new Exception("message")
			).build());

		Assert.assertEquals(
			Arrays.asList(StringPool.NULL, StringPool.NULL, "message"),
			messages);
	}

}