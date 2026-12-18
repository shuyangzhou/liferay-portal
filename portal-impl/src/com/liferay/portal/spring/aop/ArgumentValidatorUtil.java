/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.document.library.kernel.model.DLFileVersion;
import com.liferay.document.library.kernel.model.DLFolder;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.BaseModel;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupedModel;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.model.Repository;
import com.liferay.portal.kernel.model.RepositoryEntry;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.PersistedModelLocalService;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.service.PersistedModelLocalServiceRegistryUtil;

import java.util.Map;

/**
 * @author Shuyang Zhou
 */
public class ArgumentValidatorUtil {

	public static void checkCompanyId(
			Class<?> model, long primaryKey, long companyId)
		throws PortalException {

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

		throw new NoSuchModelException(
			StringBundler.concat(
				"No ", model.getName(), " exists with the primary key ",
				primaryKey, " in company ", currentCompanyId));
	}

	public static long getGroupId(PersistedModel persistedModel) {
		if (persistedModel instanceof GroupedModel groupedModel) {
			return groupedModel.getGroupId();
		}

		BaseModel<?> baseModel = (BaseModel<?>)persistedModel;

		Map<String, Object> modelAttributes = baseModel.getModelAttributes();

		return (Long)modelAttributes.get("groupId");
	}

	public static PersistedModel getPersistedModel(
			Class<?> model, long primaryKey, ModelLookup modelLookup)
		throws PortalException {

		PersistedModelLocalService persistedModelLocalService =
			_getPersistedModelLocalService(model);

		Class<?> fallbackModel = _fallbackModels.get(model);

		if (fallbackModel != null) {
			PersistedModel persistedModel =
				persistedModelLocalService.fetchPersistedModel(primaryKey);

			if (persistedModel == null) {
				PersistedModelLocalService fallbackPersistedModelLocalService =
					_getPersistedModelLocalService(fallbackModel);

				persistedModel =
					fallbackPersistedModelLocalService.fetchPersistedModel(
						primaryKey);
			}

			if ((persistedModel != null) ||
				(modelLookup == ModelLookup.FETCH)) {

				return persistedModel;
			}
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

	private static PersistedModelLocalService _getPersistedModelLocalService(
		Class<?> model) {

		PersistedModelLocalService persistedModelLocalService =
			PersistedModelLocalServiceRegistryUtil.
				getPersistedModelLocalService(model.getName());

		if (persistedModelLocalService == null) {
			throw new IllegalStateException(
				"No persisted model local service is registered for " +
					model.getName());
		}

		return persistedModelLocalService;
	}

	private static final Map<Class<?>, Class<?>> _fallbackModels =
		HashMapBuilder.<Class<?>, Class<?>>put(
			DLFileEntry.class, RepositoryEntry.class
		).put(
			DLFileVersion.class, RepositoryEntry.class
		).put(
			DLFolder.class, RepositoryEntry.class
		).put(
			Repository.class, Group.class
		).build();

}