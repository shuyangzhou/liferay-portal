/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.ShardedModel;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;

/**
 * @author Shuyang Zhou
 */
public class InCompanyArgumentValidator implements ArgumentValidator {

	public InCompanyArgumentValidator(
		int index, Class<?> model, boolean omniadmin, ModelLookup modelLookup) {

		_index = index;
		_model = model;
		_omniadmin = omniadmin;
		_modelLookup = modelLookup;
	}

	@Override
	public void validate(Object[] arguments) throws PortalException {
		if (_omniadmin && _isOmniadmin()) {
			return;
		}

		long primaryKey = (Long)arguments[_index];

		if (_model == Company.class) {
			ArgumentValidatorUtil.checkCompanyId(
				_model, primaryKey, primaryKey);

			return;
		}

		if (primaryKey <= 0) {
			return;
		}

		ShardedModel shardedModel =
			(ShardedModel)ArgumentValidatorUtil.getPersistedModel(
				_model, primaryKey, _modelLookup);

		if (shardedModel != null) {
			ArgumentValidatorUtil.checkCompanyId(
				_model, primaryKey, shardedModel.getCompanyId());
		}
	}

	private boolean _isOmniadmin() {
		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		if ((permissionChecker != null) && permissionChecker.isOmniadmin()) {
			return true;
		}

		return false;
	}

	private final int _index;
	private final Class<?> _model;
	private final ModelLookup _modelLookup;
	private final boolean _omniadmin;

}