/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.upgrade.v2_0_0;

import com.liferay.commerce.product.internal.upgrade.v2_0_0.util.CPInstanceOptionValueRelTable;
import com.liferay.commerce.product.model.impl.CPInstanceModelImpl;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.dao.jdbc.AutoBatchPreparedStatementUtil;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.upgrade.UpgradeProcess;
import com.liferay.portal.kernel.upgrade.UpgradeProcessFactory;
import com.liferay.portal.kernel.upgrade.UpgradeStep;
import com.liferay.portal.kernel.uuid.PortalUUIDUtil;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Matija Petanjek
 * @author Igor Beslic
 */
public class CPInstanceOptionValueRelUpgradeProcess extends UpgradeProcess {

	public CPInstanceOptionValueRelUpgradeProcess(JSONFactory jsonFactory) {
		_jsonFactory = jsonFactory;
	}

	@Override
	protected void doUpgrade() throws Exception {
		_importContentFromCPInstanceJsonField();
	}

	@Override
	protected UpgradeStep[] getPostUpgradeSteps() {
		return new UpgradeStep[] {
			UpgradeProcessFactory.dropColumns(
				CPInstanceModelImpl.TABLE_NAME, "json")
		};
	}

	@Override
	protected UpgradeStep[] getPreUpgradeSteps() {
		return new UpgradeStep[] {CPInstanceOptionValueRelTable.create()};
	}

	private long _getCPDefinitionOptionRelId(
			long cpDefinitionId, String cpDefinitionOptionRelKey,
			PreparedStatement preparedStatement)
		throws SQLException {

		preparedStatement.setLong(1, cpDefinitionId);
		preparedStatement.setString(2, cpDefinitionOptionRelKey);

		try (ResultSet resultSet = preparedStatement.executeQuery()) {
			if (resultSet.next()) {
				return resultSet.getLong("CPDefinitionOptionRelId");
			}
		}

		return 0;
	}

	private long _getCPDefinitionOptionValueRelId(
			long cpDefinitionOptionRelId, String cpDefinitionOptionValueKey,
			PreparedStatement preparedStatement)
		throws SQLException {

		preparedStatement.setLong(1, cpDefinitionOptionRelId);
		preparedStatement.setString(2, cpDefinitionOptionValueKey);

		try (ResultSet resultSet = preparedStatement.executeQuery()) {
			if (resultSet.next()) {
				return resultSet.getLong("CPDefinitionOptionValueRelId");
			}
		}

		return 0;
	}

	private void _importContentFromCPInstanceJsonField() throws Exception {
		String insertCPInstanceOptionValueRelSQL = StringBundler.concat(
			"insert into CPInstanceOptionValueRel(uuid_, ",
			"CPInstanceOptionValueRelId, groupId, companyId, userId, ",
			"userName, createDate, modifiedDate, CPDefinitionOptionRelId, ",
			"CPDefinitionOptionValueRelId, CPInstanceId) values (?, ?, ?, ?, ",
			"?, ?, ?, ?, ?, ?, ?)");

		try (PreparedStatement preparedStatement1 =
				AutoBatchPreparedStatementUtil.concurrentAutoBatch(
					connection, insertCPInstanceOptionValueRelSQL);
			PreparedStatement preparedStatement2 = connection.prepareStatement(
				"select CPDefinitionOptionRelId from CPDefinitionOptionRel " +
					"where CPDefinitionId = ? and key_ = ?");
			PreparedStatement preparedStatement3 = connection.prepareStatement(
				"select CPDefinitionOptionValueRelId from " +
					"CPDefinitionOptionValueRel where " +
						"CPDefinitionOptionRelId = ? and key_ = ?");

			Statement s = connection.createStatement(
				ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);

			ResultSet resultSet = s.executeQuery(
				"select CPInstanceId, groupId, companyId, userId, userName, " +
					"CPDefinitionId, json from CPInstance")) {

			while (resultSet.next()) {
				_queueInsertCPInstanceOptionValueRelCommands(
					preparedStatement1, preparedStatement2, preparedStatement3,
					resultSet);
			}

			preparedStatement1.executeBatch();
		}
	}

	private boolean _isDuplicatedCPInstanceOption(
		Map<String, String> processedCPInstanceOptions,
		String cpDefinitionOptionRelKey, String cpDefinitionOptionValueKey) {

		String processedCPDefinitionOptionValueKey =
			processedCPInstanceOptions.get(cpDefinitionOptionRelKey);

		if ((processedCPDefinitionOptionValueKey != null) &&
			processedCPDefinitionOptionValueKey.equals(
				cpDefinitionOptionValueKey)) {

			return true;
		}

		return false;
	}

	private void _queueInsertCPInstanceOptionValueRelCommands(
			PreparedStatement preparedStatement1,
			PreparedStatement preparedStatement2,
			PreparedStatement preparedStatement3, ResultSet resultSet)
		throws JSONException, SQLException {

		long groupId = resultSet.getLong("groupId");
		long companyId = resultSet.getLong("companyId");
		long userId = resultSet.getLong("userId");

		String userName = resultSet.getString("userName");

		long cpInstanceId = resultSet.getLong("CPInstanceId");
		long cpDefinitionId = resultSet.getLong("CPDefinitionId");

		String json = resultSet.getString("json");

		Map<String, String> processedCPInstanceOptions = new HashMap<>();

		JSONArray jsonArray = _jsonFactory.createJSONArray(json);

		for (int i = 0; i < jsonArray.length(); i++) {
			JSONObject jsonObject = jsonArray.getJSONObject(i);

			String cpDefinitionOptionRelKey = jsonObject.getString("key");

			long cpDefinitionOptionRelId = _getCPDefinitionOptionRelId(
				cpDefinitionId, cpDefinitionOptionRelKey, preparedStatement2);

			JSONArray cpDefinitionOptionValueRelJSONArray =
				jsonObject.getJSONArray("value");

			for (int j = 0; j < cpDefinitionOptionValueRelJSONArray.length();
				 j++) {

				String cpDefinitionOptionValueRelKey =
					cpDefinitionOptionValueRelJSONArray.getString(j);

				if (_isDuplicatedCPInstanceOption(
						processedCPInstanceOptions, cpDefinitionOptionRelKey,
						cpDefinitionOptionValueRelKey)) {

					continue;
				}

				processedCPInstanceOptions.put(
					cpDefinitionOptionRelKey, cpDefinitionOptionValueRelKey);

				long cpDefinitionOptionValueRelId =
					_getCPDefinitionOptionValueRelId(
						cpDefinitionOptionRelId, cpDefinitionOptionValueRelKey,
						preparedStatement3);

				String uuid = PortalUUIDUtil.generate();
				long cpInstanceOptionValueRelId = increment();

				preparedStatement1.setString(1, uuid);
				preparedStatement1.setLong(2, cpInstanceOptionValueRelId);
				preparedStatement1.setLong(3, groupId);
				preparedStatement1.setLong(4, companyId);
				preparedStatement1.setLong(5, userId);
				preparedStatement1.setString(6, userName);

				Date date = new Date(System.currentTimeMillis());

				preparedStatement1.setDate(7, date);
				preparedStatement1.setDate(8, date);

				preparedStatement1.setLong(9, cpDefinitionOptionRelId);
				preparedStatement1.setLong(10, cpDefinitionOptionValueRelId);
				preparedStatement1.setLong(11, cpInstanceId);

				preparedStatement1.addBatch();
			}
		}
	}

	private final JSONFactory _jsonFactory;

}