/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.dao.db;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.dao.db.DB;
import com.liferay.portal.kernel.dao.db.IndexMetadata;
import com.liferay.portal.kernel.dao.db.test.BaseDBTestCase;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.junit.After;
import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Miguel Pastor
 * @author Alberto Chaparro
 */
public class DB2DBTest extends BaseDBTestCase {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@After
	public void tearDown() {
		_defaultAlter = null;
		_nullableAlter = null;
	}

	@Test
	public void testAlterColumnTypePrimaryKey() throws Exception {
		List<String> calls = new ArrayList<>();

		DB db = new DB2DB(0, 0) {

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
			public void runSQL(String template) {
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
	public void testBlobColumnType() throws Exception {
		Assert.assertEquals(
			"create table TestTable (largeColumnValue blob(2G))\n",
			buildSQL("create table TestTable (largeColumnValue BLOB)"));
	}

	@Test
	public void testBlobColumnTypeSize() {
		Assert.assertEquals(
			Integer.valueOf(DB.SQL_SIZE_NONE), db.getSQLTypeSize("BLOB"));
	}

	@Test
	public void testGetLongDefaultValue() {
		Assert.assertEquals("10", db.getDefaultValue("10"));
	}

	@Test
	public void testGetVarcharDefaultValue() {
		Assert.assertEquals("test", db.getDefaultValue("'test'"));
	}

	@Test
	public void testRewordAlterColumnType() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userName set data type " +
				"varchar(75);\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75);"));
		Assert.assertEquals(
			"alter table DLFolder alter column userName drop default;",
			_defaultAlter);
		Assert.assertNull(_nullableAlter);
	}

	@Test
	public void testRewordAlterColumnTypeBigDecimal() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userId set data type " +
				"decimal(30, 16);\n",
			buildSQL("alter_column_type DLFolder userId BIGDECIMAL;"));
		Assert.assertEquals(
			"alter table DLFolder alter column userId drop default;",
			_defaultAlter);
		Assert.assertNull(_nullableAlter);
	}

	@Test
	public void testRewordAlterColumnTypeNoSemicolon() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userName set data type " +
				"varchar(75);\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75)"));
		Assert.assertEquals(
			"alter table DLFolder alter column userName drop default;",
			_defaultAlter);
		Assert.assertNull(_nullableAlter);
	}

	@Test
	public void testRewordAlterColumnTypeNotNull() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userName set data type " +
				"varchar(75);\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) not null;"));
		Assert.assertEquals(
			"alter table DLFolder alter column userName drop default;",
			_defaultAlter);
		Assert.assertEquals(
			"alter table DLFolder alter column userName set not null;",
			_nullableAlter);
	}

	@Test
	public void testRewordAlterColumnTypeNotNullUpperCase() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userName set data type " +
				"varchar(75);\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) NOT NULL;"));
		Assert.assertEquals(
			"alter table DLFolder alter column userName drop default;",
			_defaultAlter);
		Assert.assertEquals(
			"alter table DLFolder alter column userName set not null;",
			_nullableAlter);
	}

	@Test
	public void testRewordAlterColumnTypeNull() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userName set data type " +
				"varchar(75);\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75) null;"));
		Assert.assertEquals(
			"alter table DLFolder alter column userName drop default;",
			_defaultAlter);
		Assert.assertNull(_nullableAlter);
	}

	@Test
	public void testRewordAlterColumnTypeNullUpperCase() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userName set data type " +
				"varchar(75);\n",
			buildSQL("alter_column_type DLFolder userName VARCHAR(75) NULL;"));
		Assert.assertEquals(
			"alter table DLFolder alter column userName drop default;",
			_defaultAlter);
		Assert.assertNull(_nullableAlter);
	}

	@Test
	public void testRewordAlterColumnTypeWithDefault() throws Exception {
		Assert.assertEquals(
			"alter table DLFolder alter column userName set data type " +
				"varchar(75);\n",
			buildSQL(
				"alter_column_type DLFolder userName VARCHAR(75) default " +
					"'test test' not null;"));
		Assert.assertEquals(
			"alter table DLFolder alter column userName set default 'test " +
				"test';",
			_defaultAlter);
		Assert.assertEquals(
			"alter table DLFolder alter column userName set not null;",
			_nullableAlter);
	}

	@Test
	public void testRewordRenameTable() throws Exception {
		Assert.assertEquals(
			"rename table a to b;\n", buildSQL(RENAME_TABLE_QUERY));
	}

	@Test
	public void testSBlobColumnType() throws Exception {
		Assert.assertEquals(
			"create table TestTable (largeColumnValue blob(2G))\n",
			buildSQL("create table TestTable (largeColumnValue SBLOB)"));
	}

	@Test
	public void testSBlobColumnTypeSize() {
		Assert.assertEquals(
			Integer.valueOf(DB.SQL_SIZE_NONE), db.getSQLTypeSize("SBLOB"));
	}

	@Test
	public void testTextColumnType() throws Exception {
		Assert.assertEquals(
			"create table TestTable (largeColumnValue clob(2G))\n",
			buildSQL("create table TestTable (largeColumnValue TEXT)"));
	}

	@Override
	protected DB getDB() {
		return new DB2DB(0, 0) {

			@Override
			public void runSQL(String template) {
				if (StringUtil.count(template, "default") > 0) {
					_defaultAlter = template;
				}

				if (StringUtil.count(template, "null") > 0) {
					_nullableAlter = template;
				}
			}

			@Override
			protected boolean isNullable(String tableName, String columnName) {
				return true;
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

	private String _defaultAlter;
	private String _nullableAlter;

}