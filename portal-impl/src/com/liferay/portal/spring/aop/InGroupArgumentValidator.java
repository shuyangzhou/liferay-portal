/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.model.ShardedModel;

/**
 * @author Shuyang Zhou
 */
public class InGroupArgumentValidator implements ArgumentValidator<InGroup> {

	@Override
	public void validate(
			InGroup inGroup, Object argument,
			ArgumentValidationContext argumentValidationContext)
		throws PortalException {

		long primaryKey = (Long)argument;

		if (primaryKey <= 0) {
			return;
		}

		Class<?> model = inGroup.model();
		ModelLookup modelLookup = argumentValidationContext.getModelLookup(
			inGroup.lookup());

		PersistedModel persistedModel = ArgumentValidatorUtil.getPersistedModel(
			model, primaryKey, modelLookup);

		if (persistedModel == null) {
			return;
		}

		long groupId = _getGroupId(argumentValidationContext, modelLookup);

		if (((groupId > 0) || (modelLookup == ModelLookup.GET)) &&
			(ArgumentValidatorUtil.getGroupId(persistedModel) != groupId)) {

			throw new NoSuchModelException(
				StringBundler.concat(
					"No ", model.getName(), " exists with the primary key ",
					primaryKey, " in group ", groupId));
		}

		if (groupId <= 0) {
			ShardedModel shardedModel = (ShardedModel)persistedModel;

			ArgumentValidatorUtil.checkCompanyId(
				model, primaryKey, shardedModel.getCompanyId());
		}
	}

	private long _getGroupId(
			ArgumentValidationContext argumentValidationContext,
			ModelLookup modelLookup)
		throws PortalException {

		long groupId = argumentValidationContext.getGroupScopeArgument();

		GroupScope groupScope = argumentValidationContext.getGroupScope();

		Class<?> groupScopeModel = groupScope.model();

		if ((groupId <= 0) || (groupScopeModel == Group.class)) {
			return groupId;
		}

		PersistedModel groupScopePersistedModel =
			ArgumentValidatorUtil.getPersistedModel(
				groupScopeModel, groupId, modelLookup);

		if (groupScopePersistedModel == null) {
			return 0;
		}

		return ArgumentValidatorUtil.getGroupId(groupScopePersistedModel);
	}

}