/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.PersistedModelLocalService;
import com.liferay.portal.service.PersistedModelLocalServiceRegistryUtil;

/**
 * @author Shuyang Zhou
 */
public class ArgumentValidatorUtil {

	public static void checkCompanyId(
			Class<?> model, long primaryKey, long companyId)
		throws PrincipalException {

		long currentCompanyId = _getCurrentCompanyId();

		if (companyId == currentCompanyId) {
			return;
		}

		if (model == Company.class) {
			throw new PrincipalException(
				StringBundler.concat(
					"Company ", primaryKey, " is not the current company ",
					currentCompanyId));
		}

		throw new PrincipalException(
			StringBundler.concat(
				"No ", model.getName(), " exists with the primary key ",
				primaryKey, " in company ", currentCompanyId));
	}

	public static PersistedModel getPersistedModel(
			Class<?> model, long primaryKey, ModelLookup modelLookup)
		throws PortalException {

		PersistedModelLocalService persistedModelLocalService =
			PersistedModelLocalServiceRegistryUtil.
				getPersistedModelLocalService(model.getName());

		if (persistedModelLocalService == null) {
			throw new IllegalStateException(
				"No persisted model local service is registered for " +
					model.getName());
		}

		if (modelLookup == ModelLookup.FETCH) {
			return persistedModelLocalService.fetchPersistedModel(primaryKey);
		}

		return persistedModelLocalService.getPersistedModel(primaryKey);
	}

	private static long _getCurrentCompanyId() {
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		if (permissionChecker == null) {
			return CompanyThreadLocal.getCompanyId();
		}

		return permissionChecker.getCompanyId();
	}

}