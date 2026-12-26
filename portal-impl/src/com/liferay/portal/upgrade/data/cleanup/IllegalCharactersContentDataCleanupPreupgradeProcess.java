/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.upgrade.data.cleanup;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.dao.orm.common.SQLTransformer;
import com.liferay.portal.kernel.dao.db.DB;
import com.liferay.portal.kernel.dao.db.DBInspector;
import com.liferay.portal.kernel.dao.db.DBManagerUtil;
import com.liferay.portal.kernel.dao.db.DBType;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.upgrade.data.cleanup.DataCleanupPreupgradeProcess;
import com.liferay.portal.kernel.upgrade.data.cleanup.util.DataCleanupLoggingUtil;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Luis Ortiz
 */
public class IllegalCharactersContentDataCleanupPreupgradeProcess
	extends DataCleanupPreupgradeProcess {

	@Override
	protected void doUpgrade() throws Exception {
		DBInspector dbInspector = new DBInspector(connection);

		_cleanUp("content", dbInspector, "JournalArticle");
		_cleanUp("data_", dbInspector, "DDMContent");
		_cleanUp("xml", dbInspector, "DDMContent");
	}

	private void _cleanUp(
			String columnName, DBInspector dbInspector, String tableName)
		throws Exception {

		if (dbInspector.hasColumn(tableName, columnName)) {
			_cleanUpIllegalCharacters(columnName, dbInspector, tableName);
			_cleanUpIllegalUnicodeStringNullCharacterSequence(
				columnName, dbInspector, tableName);
		}
	}

	private void _cleanUpIllegalCharacters(
			String columnName, DBInspector dbInspector, String tableName)
		throws Exception {

		String columnSentence = _getColumnSentence(columnName);

		for (int charCode : _getCharCodes(columnSentence, tableName)) {
			String charSentence = _getCharSentence(charCode);

			try (PreparedStatement preparedStatement =
					connection.prepareStatement(
						SQLTransformer.transform(
							StringBundler.concat(
								"update ", tableName, " set ", columnName,
								" = replace(", columnSentence, ", ",
								charSentence, ", '') where INSTR(",
								columnSentence, ", ", charSentence,
								") > 0")))) {

				int count = preparedStatement.executeUpdate();

				DataCleanupLoggingUtil.logUpdate(
					_log, count, dbInspector.normalizeName(tableName),
					dbInspector.normalizeName(columnName), null,
					"it had invalid character " +
						String.format("0x%02X", charCode));
			}
		}
	}

	private void _cleanUpIllegalUnicodeStringNullCharacterSequence(
			String columnName, DBInspector dbInspector, String tableName)
		throws Exception {

		DB db = DBManagerUtil.getDB();

		String likeClause = "%\\\\u0000%";

		if ((db.getDBType() == DBType.DB2) ||
			(db.getDBType() == DBType.HYPERSONIC) ||
			(db.getDBType() == DBType.ORACLE) ||
			(db.getDBType() == DBType.SQLSERVER)) {

			likeClause = "%\\u0000%";
		}

		try (PreparedStatement preparedStatement = connection.prepareStatement(
				StringBundler.concat(
					"update ", tableName, " set ", columnName, " = replace(",
					columnName, ", ?, ?) where ", columnName, " like ?"))) {

			preparedStatement.setString(1, "\\u0000");
			preparedStatement.setString(2, "");
			preparedStatement.setString(3, likeClause);

			int count = preparedStatement.executeUpdate();

			DataCleanupLoggingUtil.logUpdate(
				_log, count, dbInspector.normalizeName(tableName),
				dbInspector.normalizeName(columnName), null,
				"it had invalid character sequence \"\\u0000\"");
		}
	}

	private List<Integer> _getCharCodes(String columnSentence, String tableName)
		throws Exception {

		List<Integer> charCodes = new ArrayList<>();

		DBType dbType = DBManagerUtil.getDBType();

		StringBundler sb = new StringBundler(
			(_ILLEGAL_CHARACTER_CODES.length * 6) + 2);

		for (int charCode : _ILLEGAL_CHARACTER_CODES) {
			if ((charCode == 0) &&
				((dbType == DBType.DB2) || (dbType == DBType.POSTGRESQL))) {

				continue;
			}

			charCodes.add(charCode);

			if (sb.index() == 0) {
				sb.append("select ");
			}
			else {
				sb.append(", ");
			}

			sb.append("max(case when INSTR(");
			sb.append(columnSentence);
			sb.append(", ");
			sb.append(_getCharSentence(charCode));
			sb.append(") > 0 then 1 else 0 end)");
		}

		sb.append(" from ");
		sb.append(tableName);

		try (PreparedStatement preparedStatement = connection.prepareStatement(
				SQLTransformer.transform(sb.toString()));

			ResultSet resultSet = preparedStatement.executeQuery()) {

			resultSet.next();

			for (int i = charCodes.size(); i > 0; i--) {
				if (resultSet.getInt(i) > 0) {
					continue;
				}

				charCodes.remove(i - 1);
			}
		}

		return charCodes;
	}

	private String _getCharSentence(int charCode) {
		DBType dbType = DBManagerUtil.getDBType();

		if ((dbType == DBType.DB2) || (dbType == DBType.ORACLE) ||
			(dbType == DBType.POSTGRESQL)) {

			return "CHR(" + charCode + ")";
		}

		return "CHAR(" + charCode + ")";
	}

	private String _getColumnSentence(String columnName) {
		DBType dbType = DBManagerUtil.getDBType();

		if ((dbType == DBType.MARIADB) || (dbType == DBType.MYSQL)) {
			return "BINARY " + columnName;
		}

		if (dbType == DBType.SQLSERVER) {
			return columnName + " COLLATE Latin1_General_100_BIN2";
		}

		return columnName;
	}

	private static final int[] _ILLEGAL_CHARACTER_CODES = {
		0, 1, 2, 3, 4, 5, 6, 7, 8, 11, 12, 14, 15, 16, 17, 18, 19, 20, 21, 22,
		23, 24, 25, 26, 27, 28, 29, 30, 31
	};

	private static final Log _log = LogFactoryUtil.getLog(
		IllegalCharactersContentDataCleanupPreupgradeProcess.class);

}