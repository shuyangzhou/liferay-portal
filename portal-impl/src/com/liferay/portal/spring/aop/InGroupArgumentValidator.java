/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupedModel;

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

		GroupedModel groupedModel = _getGroupedModel(model, primaryKey);

		long groupId = argumentValidationContext.getGroupScopeArgument();

		if (groupId <= 0) {
			ArgumentValidatorUtil.checkCompanyId(
				model, primaryKey, groupedModel.getCompanyId());

			return;
		}

		GroupScope groupScope = argumentValidationContext.getGroupScope();

		Class<?> groupScopeModel = groupScope.model();

		if (groupScopeModel != Group.class) {
			GroupedModel groupScopeGroupedModel = _getGroupedModel(
				groupScopeModel, groupId);

			groupId = groupScopeGroupedModel.getGroupId();
		}

		if (groupedModel.getGroupId() != groupId) {
			throw new NoSuchModelException(
				StringBundler.concat(
					"No ", model.getName(), " exists with the primary key ",
					primaryKey, " in group ", groupId));
		}
	}

	private GroupedModel _getGroupedModel(Class<?> model, long primaryKey)
		throws PortalException {

		return (GroupedModel)ArgumentValidatorUtil.getPersistedModel(
			model, primaryKey);
	}

}