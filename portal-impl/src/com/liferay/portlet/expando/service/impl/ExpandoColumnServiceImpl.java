/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portlet.expando.service.impl;

import com.liferay.expando.kernel.model.ExpandoColumn;
import com.liferay.expando.kernel.model.ExpandoTable;
import com.liferay.expando.kernel.service.permission.ExpandoColumnPermissionUtil;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.permission.PortletPermissionUtil;
import com.liferay.portal.kernel.util.PortletKeys;
import com.liferay.portlet.expando.service.base.ExpandoColumnServiceBaseImpl;

/**
 * @author Brian Wing Shun Chan
 */
public class ExpandoColumnServiceImpl extends ExpandoColumnServiceBaseImpl {

	@Override
	public ExpandoColumn addColumn(
			@InCompany(model = ExpandoTable.class) long tableId, String name,
			int type)
		throws PortalException {

		PortletPermissionUtil.check(
			getPermissionChecker(), PortletKeys.EXPANDO,
			ActionKeys.ADD_EXPANDO);

		return expandoColumnLocalService.addColumn(tableId, name, type);
	}

	@Override
	public ExpandoColumn addColumn(
			@InCompany(model = ExpandoTable.class) long tableId, String name,
			int type, Object defaultData)
		throws PortalException {

		PortletPermissionUtil.check(
			getPermissionChecker(), PortletKeys.EXPANDO,
			ActionKeys.ADD_EXPANDO);

		return expandoColumnLocalService.addColumn(
			tableId, name, type, defaultData);
	}

	@Override
	public void deleteColumn(
			@InCompany(model = ExpandoColumn.class) long columnId)
		throws PortalException {

		ExpandoColumnPermissionUtil.check(
			getPermissionChecker(), columnId, ActionKeys.DELETE);

		expandoColumnLocalService.deleteColumn(columnId);
	}

	@Override
	public ExpandoColumn fetchExpandoColumn(
			@InCompany(model = ExpandoColumn.class) long columnId)
		throws PortalException {

		ExpandoColumnPermissionUtil.check(
			getPermissionChecker(), columnId, ActionKeys.VIEW);

		return expandoColumnPersistence.fetchByPrimaryKey(columnId);
	}

	@Override
	public ExpandoColumn updateColumn(
			@InCompany(model = ExpandoColumn.class) long columnId, String name,
			int type)
		throws PortalException {

		ExpandoColumnPermissionUtil.check(
			getPermissionChecker(), columnId, ActionKeys.UPDATE);

		return expandoColumnLocalService.updateColumn(columnId, name, type);
	}

	@Override
	public ExpandoColumn updateColumn(
			@InCompany(model = ExpandoColumn.class) long columnId, String name,
			int type, Object defaultData)
		throws PortalException {

		ExpandoColumnPermissionUtil.check(
			getPermissionChecker(), columnId, ActionKeys.UPDATE);

		return expandoColumnLocalService.updateColumn(
			columnId, name, type, defaultData);
	}

	@Override
	public ExpandoColumn updateTypeSettings(
			@InCompany(model = ExpandoColumn.class) long columnId,
			String typeSettings)
		throws PortalException {

		ExpandoColumnPermissionUtil.check(
			getPermissionChecker(), columnId, ActionKeys.UPDATE);

		return expandoColumnLocalService.updateTypeSettings(
			columnId, typeSettings);
	}

}