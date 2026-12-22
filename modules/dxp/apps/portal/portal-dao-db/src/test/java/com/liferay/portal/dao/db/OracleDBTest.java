/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.dao.db;

import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.dao.db.DB;
import com.liferay.portal.kernel.dao.db.IndexMetadata;
import com.liferay.portal.kernel.dao.db.test.BaseDBTestCase;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.PropsUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.lang.reflect.Method;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shinn Lok
 * @author Alberto Chaparro
 */
public class OracleDBTest extends BaseDBTestCase {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testAlterColumnTypePrimaryKey() throws Exception {
		List<String> calls = new ArrayList<>();

		DB db = new OracleDB(0, 0) {

			@Override
			public void alterColumnName(
				Connection connection, String tableName, String oldColumnName,
				String newColumnName) {

				calls.add(
					StringBundler.concat(
						"alterColumnName ", oldColumnName, " ", newColumnName));
			}

			@Override
			public void alterTableAddColumn(
				Connection connection, String tableName, String columnName,
				String columnType) {
			}

			@Override
			public void alterTableDropColumn(
				Connection connection, String tableName, String columnName) {
			}

			@Override
			public List<IndexMetadata> dropIndexes(
				Connection connection, String tableName, String columnName) {

				return Collections.emptyList();
			}

			@Override
			public String[] getPrimaryKeyColumnNames(
				Connection connection, String tableName) {

				return new String[] {"USERID"};
			}

			@Override
			public void removePrimaryKey(
				Connection connection, String tableName) {

				calls.add("removePrimaryKey");
			}

			@Override
			public void runSQL(Connection connection, String sql)
				throws SQLException {

				if (sql.startsWith("alter_column_type ")) {
					throw new SQLException();
				}
			}

			@Override
			protected void addPrimaryKey(
				Connection connection, String tableName, String[] columnNames) {

				calls.add("addPrimaryKey " + StringUtil.merge(columnNames));
			}

		};

		db.alterColumnType(
			_getConnection(), RandomTestUtil.randomString(), "userId", "LONG");

		Assert.assertEquals(
			Arrays.asList(
				"removePrimaryKey", "alterColumnName userId tempuserId2",
				"alterColumnName tempuserId userId", "addPrimaryKey USERID"),
			calls);
	}

	@Test
	public void testApplyMaxStringIndexLengthLimitation() throws Exception {
		DB db = getDB();

		Method method = ReflectionTestUtil.getMethod(
			db.getClass(), "replaceTemplate", String.class);

		PropsUtil.set(
			PropsKeys.DATABASE_STRING_INDEX_MAX_LENGTH + "[oracle]", "-1");

		Assert.assertEquals(
			"create index IX on Test (cola);",
			method.invoke(db, "create index IX on Test (cola);"));

		Assert.assertEquals(
			"create index IX on Test (cola);",
			method.invoke(
				db, "create index IX on Test (cola[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(db, "create index IX on Test (cola, colb);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(db, "create index IX on Test (cola, colb, colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb, " +
					"colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$], " +
					"colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb, " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$], colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb, " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$], " +
						"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$], " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		PropsUtil.set(
			PropsKeys.DATABASE_STRING_INDEX_MAX_LENGTH + "[oracle]", "256");

		Assert.assertEquals(
			"create index IX on Test (cola);",
			method.invoke(db, "create index IX on Test (cola);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256));",
			method.invoke(
				db, "create index IX on Test (cola[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(db, "create index IX on Test (cola, colb);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256), colb);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb);"));

		Assert.assertEquals(
			"create index IX on Test (cola, substr(colb, 1, 256));",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola,substr(colb, 1, 256));",
			method.invoke(
				db,
				"create index IX on Test (cola,colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256), substr(colb, 1, " +
				"256));",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256),substr(colb, 1, " +
				"256));",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$]," +
					"colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(db, "create index IX on Test (cola, colb, colc);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256), colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb, " +
					"colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, substr(colb, 1, 256), colc);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$], " +
					"colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, substr(colc, 1, 256));",
			method.invoke(
				db,
				"create index IX on Test (cola, colb, " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256), substr(colb, 1, " +
				"256), colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$], colc);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256), colb, " +
				"substr(colc, 1, 256));",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb, " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (substr(cola, 1, 256), substr(colb, 1, " +
				"256), substr(colc, 1, 256));",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$], " +
						"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, substr(colb, 1, 256), " +
				"substr(colc, 1, 256));",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$], " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		PropsUtil.set(
			PropsKeys.DATABASE_STRING_INDEX_MAX_LENGTH + "[oracle]", "4000");

		Assert.assertEquals(
			"create index IX on Test (cola);",
			method.invoke(db, "create index IX on Test (cola);"));

		Assert.assertEquals(
			"create index IX on Test (cola);",
			method.invoke(
				db, "create index IX on Test (cola[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(db, "create index IX on Test (cola, colb);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola,colb);",
			method.invoke(
				db,
				"create index IX on Test (cola,colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola,colb);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$]," +
					"colb[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(db, "create index IX on Test (cola, colb, colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb, " +
					"colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$], " +
					"colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb, " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$], colc);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], colb, " +
					"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola[$COLUMN_LENGTH:4000$], " +
					"colb[$COLUMN_LENGTH:4000$], " +
						"colc[$COLUMN_LENGTH:4000$]);"));

		Assert.assertEquals(
			"create index IX on Test (cola, colb, colc);",
			method.invoke(
				db,
				"create index IX on Test (cola, colb[$COLUMN_LENGTH:4000$], " +
					"colc[$COLUMN_LENGTH:4000$]);"));
	}

	@Test
	public void testGetLongDefaultValue() {
		Assert.assertEquals("10", db.getDefaultValue("10 "));
	}

	@Test
	public void testGetQueryInfosSQLExceptionHandling() throws Exception {
		OracleDB oracleDB = new OracleDB(0, 0);

		Connection connection = Mockito.mock(Connection.class);

		PreparedStatement preparedStatement = Mockito.mock(
			PreparedStatement.class);

		Mockito.when(
			connection.prepareStatement(Mockito.anyString())
		).thenReturn(
			preparedStatement
		);

		SQLException sqlException1 = new SQLException(
			StringPool.BLANK, _SQL_STATE_SYNTAX_ERROR, _ORA_100_NO_DATA_FOUND);

		Mockito.when(
			preparedStatement.executeQuery()
		).thenThrow(
			sqlException1
		);

		try {
			oracleDB.getQueryInfos(connection, "select 1 from dual", 0);

			Assert.fail();
		}
		catch (SQLException sqlException2) {
			Assert.assertSame(sqlException1, sqlException2);
		}

		SQLException sqlException2 = new SQLException(
			_ORA_942_MESSAGE, _SQL_STATE_OBJECT_NOT_FOUND,
			_ORA_942_TABLE_NOT_FOUND);

		Mockito.doThrow(
			sqlException2
		).when(
			preparedStatement
		).executeQuery();

		try {
			oracleDB.getQueryInfos(connection, "select 1 from dual", 0);

			Assert.fail();
		}
		catch (SQLException sqlException3) {
			Assert.assertEquals(
				sqlException2.getErrorCode(), sqlException3.getErrorCode());
			Assert.assertEquals(
				StringBundler.concat(
					"Grant select privileges on \"sys.v_$session\" and ",
					"\"sys.v_$sql\", or assign \"SELECT_CATALOG_ROLE\" or ",
					"\"DBA\", because the database user lacks the required ",
					"select privileges"),
				sqlException3.getMessage());
			Assert.assertEquals(
				sqlException2.getSQLState(), sqlException3.getSQLState());
		}
	}

	@Test
	public void testGetVarcharDefaultValue() {
		Assert.assertEquals("test", db.getDefaultValue("'test'"));
	}

	@Test
	public void testRewordAlterColumnType() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null null;\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75);"));
	}

	@Test
	public void testRewordAlterColumnTypeBigDecimal() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder modify userId decimal(30, 16) default null " +
				"null;\n",
			buildSQL("alter_column_type DLFolder userId BIGDECIMAL;"));
	}

	@Test
	public void testRewordAlterColumnTypeLowerCase() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null null;\n",
			buildSQL("alter_column_type DLFolder userName varchar(75);"));
	}

	@Test
	public void testRewordAlterColumnTypeNoSemicolon() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null null;\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75)"));
	}

	@Test
	public void testRewordAlterColumnTypeNotNullWhenNotNull() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null;\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) not null;"));
	}

	@Test
	public void testRewordAlterColumnTypeNotNullWhenNotNullUpperCase()
		throws Exception {

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null;\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) NOT NULL;"));
	}

	@Test
	public void testRewordAlterColumnTypeNotNullWhenNull() throws Exception {
		_nullable = true;

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null not null;\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) not null;"));
	}

	@Test
	public void testRewordAlterColumnTypeNotNullWhenNullUpperCase()
		throws Exception {

		_nullable = true;

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null not null;\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) NOT NULL;"));
	}

	@Test
	public void testRewordAlterColumnTypeNullWhenNotNull() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null null;\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75) null;"));
	}

	@Test
	public void testRewordAlterColumnTypeNullWhenNotNullUpperCase()
		throws Exception {

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null null;\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75) NULL;"));
	}

	@Test
	public void testRewordAlterColumnTypeNullWhenNull() throws Exception {
		_nullable = true;

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null;\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75) null;"));
	}

	@Test
	public void testRewordAlterColumnTypeNullWhenNullUpperCase()
		throws Exception {

		_nullable = true;

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"null;\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75) NULL;"));
	}

	@Test
	public void testRewordAlterColumnTypeString() throws Exception {
		Assert.assertEquals(
			"alter table BlogsEntry modify description VARCHAR2(4000 CHAR) " +
				"default null null;\n",
			buildSQL("alter_column_type BlogsEntry description STRING;"));
	}

	@Test
	public void testRewordAlterColumnTypeWithDefaultWhenNotNull()
		throws Exception {

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"'test test';\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) default " +
					"'test test' not null;"));
	}

	@Test
	public void testRewordAlterColumnTypeWithDefaultWhenNull()
		throws Exception {

		_nullable = true;

		Assert.assertEquals(
			"alter table DLFolder modify userName VARCHAR2(75 CHAR) default " +
				"'test test' not null;\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) default " +
					"'test test' not null;"));
	}

	@Override
	protected DB getDB() {
		return new OracleDB(0, 0) {

			@Override
			protected boolean isNullable(String tableName, String columnName) {
				return _nullable;
			}

		};
	}

	private Connection _getConnection() {
		return (Connection)ProxyUtil.newProxyInstance(
			Connection.class.getClassLoader(),
			new Class<?>[] {Connection.class},
			(proxy, method, args) -> {
				if (Objects.equals(method.getName(), "getMetaData")) {
					return _getDatabaseMetaData();
				}

				return null;
			});
	}

	private DatabaseMetaData _getDatabaseMetaData() {
		return (DatabaseMetaData)ProxyUtil.newProxyInstance(
			DatabaseMetaData.class.getClassLoader(),
			new Class<?>[] {DatabaseMetaData.class},
			(proxy, method, args) -> {
				String methodName = method.getName();

				if (methodName.equals("getColumns")) {
					return _getResultSet();
				}

				if (methodName.equals("storesLowerCaseIdentifiers")) {
					return false;
				}

				if (methodName.equals("storesUpperCaseIdentifiers")) {
					return true;
				}

				return null;
			});
	}

	private ResultSet _getResultSet() {
		return (ResultSet)ProxyUtil.newProxyInstance(
			ResultSet.class.getClassLoader(), new Class<?>[] {ResultSet.class},
			(proxy, method, args) -> {
				if (Objects.equals(method.getName(), "next")) {
					return true;
				}

				return null;
			});
	}

	private static final int _ORA_100_NO_DATA_FOUND = 100;

	private static final String _ORA_942_MESSAGE =
		"ORA-00942: table or view does not exist";

	private static final int _ORA_942_TABLE_NOT_FOUND = 942;

	private static final String _SQL_STATE_OBJECT_NOT_FOUND = "42000";

	private static final String _SQL_STATE_SYNTAX_ERROR = "42001";

	private boolean _nullable;

}