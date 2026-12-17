/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.model.ShardedModel;

/**
 * @author Shuyang Zhou
 */
public class InGroupArgumentValidator implements ArgumentValidator {

	public InGroupArgumentValidator(
		int index, Class<?> model, ModelLookup modelLookup, int groupScopeIndex,
		Class<?> groupScopeModel) {

		_index = index;
		_model = model;
		_modelLookup = modelLookup;
		_groupScopeIndex = groupScopeIndex;
		_groupScopeModel = groupScopeModel;
	}

	@Override
	public void validate(Object[] arguments) throws PortalException {
		long primaryKey = (Long)arguments[_index];

		if (primaryKey <= 0) {
			return;
		}

		PersistedModel persistedModel = ArgumentValidatorUtil.getPersistedModel(
			_model, primaryKey, _modelLookup);

		if (persistedModel == null) {
			return;
		}

		long groupId = _getGroupId((Long)arguments[_groupScopeIndex]);

		if (((groupId > 0) || (_modelLookup == ModelLookup.GET)) &&
			(ArgumentValidatorUtil.getGroupId(persistedModel) != groupId)) {

			throw new NoSuchModelException(
				StringBundler.concat(
					"No ", _model.getName(), " exists with the primary key ",
					primaryKey, " in group ", groupId));
		}

		if (groupId <= 0) {
			ShardedModel shardedModel = (ShardedModel)persistedModel;

			ArgumentValidatorUtil.checkCompanyId(
				_model, primaryKey, shardedModel.getCompanyId());
		}
	}

	private long _getGroupId(long groupId) throws PortalException {
		if ((groupId <= 0) || (_groupScopeModel == Group.class)) {
			return groupId;
		}

		PersistedModel groupScopePersistedModel =
			ArgumentValidatorUtil.getPersistedModel(
				_groupScopeModel, groupId, _modelLookup);

		if (groupScopePersistedModel == null) {
			return 0;
		}

		return ArgumentValidatorUtil.getGroupId(groupScopePersistedModel);
	}

	private final int _groupScopeIndex;
	private final Class<?> _groupScopeModel;
	private final int _index;
	private final Class<?> _model;
	private final ModelLookup _modelLookup;

}