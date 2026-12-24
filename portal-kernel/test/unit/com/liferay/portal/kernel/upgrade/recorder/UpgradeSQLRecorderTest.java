/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.upgrade.recorder;

import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.test.util.PropsValuesTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;

import java.sql.Connection;
import java.sql.Statement;

import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class UpgradeSQLRecorderTest {

	@Test
	public void testGetConnectionWrapper() throws Exception {
		try (SafeCloseable safeCloseable =
				PropsValuesTestUtil.swapWithSafeCloseable(
					"UPGRADE_REPORT_SQL_STATEMENT_THRESHOLD", 0L)) {

			UpgradeSQLRecorder.start();

			String upgradeProcessClassName = RandomTestUtil.randomString();

			Connection connection = UpgradeSQLRecorder.getConnectionWrapper(
				_createConnection(), upgradeProcessClassName);

			UpgradeSQLRecorder.getConnectionWrapper(
				_createConnection(), RandomTestUtil.randomString());

			Statement statement = connection.createStatement();

			statement.execute(RandomTestUtil.randomString());

			Set<UpgradeSQLRecorder.RunningSQL> runningSQLs =
				UpgradeSQLRecorder.getRunningSQLs();

			Assert.assertEquals(runningSQLs.toString(), 1, runningSQLs.size());

			for (UpgradeSQLRecorder.RunningSQL runningSQL : runningSQLs) {
				Assert.assertEquals(
					upgradeProcessClassName,
					runningSQL.getUpgradeProcessClassName());
			}
		}
		finally {
			UpgradeSQLRecorder.stop();
		}
	}

	private Connection _createConnection() {
		return (Connection)ProxyUtil.newProxyInstance(
			UpgradeSQLRecorderTest.class.getClassLoader(),
			new Class<?>[] {Connection.class},
			(proxy, method, args) -> ProxyUtil.newProxyInstance(
				UpgradeSQLRecorderTest.class.getClassLoader(),
				new Class<?>[] {Statement.class},
				(statementProxy, statementMethod, statementArgs) -> true));
	}

}