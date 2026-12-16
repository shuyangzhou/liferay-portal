/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.ShardedModel;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.PersistedModelLocalService;
import com.liferay.portal.service.PersistedModelLocalServiceRegistryUtil;

/**
 * @author Shuyang Zhou
 */
public class InCompanyArgumentValidator
	implements ArgumentValidator<InCompany> {

	@Override
	public void validate(
			InCompany inCompany, Object argument,
			ArgumentValidationContext argumentValidationContext)
		throws PortalException {

		if (inCompany.omniadmin() && _isOmniadmin()) {
			return;
		}

		Class<?> model = inCompany.model();
		long primaryKey = (Long)argument;

		if ((model != Company.class) && (primaryKey <= 0)) {
			return;
		}

		if (_getCompanyId(model, primaryKey) != _getCurrentCompanyId()) {
			throw new PrincipalException();
		}
	}

	private long _getCompanyId(Class<?> model, long primaryKey)
		throws PortalException {

		if (model == Company.class) {
			return primaryKey;
		}

		PersistedModelLocalService persistedModelLocalService =
			PersistedModelLocalServiceRegistryUtil.
				getPersistedModelLocalService(model.getName());

		ShardedModel shardedModel =
			(ShardedModel)persistedModelLocalService.getPersistedModel(
				primaryKey);

		return shardedModel.getCompanyId();
	}

	private long _getCurrentCompanyId() {
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		if (permissionChecker == null) {
			return CompanyThreadLocal.getCompanyId();
		}

		return permissionChecker.getCompanyId();
	}

	private boolean _isOmniadmin() {
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		if ((permissionChecker != null) && permissionChecker.isOmniadmin()) {
			return true;
		}

		return false;
	}

}