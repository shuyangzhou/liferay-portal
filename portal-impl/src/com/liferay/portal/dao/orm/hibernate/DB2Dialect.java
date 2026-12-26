/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.dao.orm.hibernate;

import com.liferay.petra.string.StringBundler;

import org.hibernate.dialect.pagination.AbstractLimitHandler;
import org.hibernate.dialect.pagination.LimitHandler;
import org.hibernate.engine.spi.RowSelection;

/**
 * @author Shepherd Ching
 * @author Jian Cao
 * @author László Csontos
 */
public class DB2Dialect extends org.hibernate.dialect.DB2Dialect {

	public DB2Dialect() {
		registerKeyword("for");
		registerKeyword("optimize");
	}

	@Override
	public String getForUpdateString() {
		return " for read only with rs use and keep exclusive locks";
	}

	@Override
	public LimitHandler getLimitHandler() {
		return _db2LimitHandler;
	}

	@Override
	public String getLimitString(String sql, int offset, int limit) {
		if (offset <= 0) {
			StringBundler sb = new StringBundler(4);

			addQueryForLimitedRows(sb, sql, limit);

			return sb.toString();
		}

		StringBundler sb = new StringBundler(10);

		// Outer query

		sb.append("SELECT outerQuery.* FROM (");

		// Inner query

		sb.append("SELECT innerQuery.*, ROW_NUMBER() OVER() AS rowNumber_ ");
		sb.append("FROM (");

		addQueryForLimitedRows(sb, sql, limit);

		sb.append(") AS innerQuery");

		// Offset

		sb.append(") AS outerQuery WHERE rowNumber_ > ");
		sb.append(offset);

		return sb.toString();
	}

	@Override
	public boolean supportsVariableLimit() {
		return false;
	}

	protected void addQueryForLimitedRows(
		StringBundler sb, String sql, int limit) {

		sb.append(sql);
		sb.append(" FETCH FIRST ");
		sb.append(limit);
		sb.append(" ROWS ONLY");
	}

	private final DB2LimitHandler _db2LimitHandler = new DB2LimitHandler();

	private final class DB2LimitHandler extends AbstractLimitHandler {

		@Override
		public String processSql(String sql, RowSelection selection) {
			return getLimitString(
				sql, selection.getFirstRow(), getMaxOrLimit(selection));
		}

		@Override
		public boolean supportsLimit() {
			return true;
		}

		@Override
		public boolean supportsVariableLimit() {
			return false;
		}

		@Override
		public boolean useMaxForLimit() {
			return true;
		}

	}

}