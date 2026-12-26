/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.type.grouped.internal.util;

import com.liferay.commerce.product.type.grouped.model.CPDefinitionGroupedEntryTable;
import com.liferay.commerce.product.type.grouped.service.CPDefinitionGroupedEntryLocalService;
import com.liferay.commerce.product.util.CPVersionContributor;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Ethan Bustad
 */
@Component(
	property = "commerce.product.content.contributor.name=CPDefinitionGroupedEntryCPVersionContributor",
	service = CPVersionContributor.class
)
public class CPDefinitionGroupedEntryCPVersionContributor
	implements CPVersionContributor {

	@Override
	public void onDelete(long cpDefinitionId) {
		if (_hasCPDefinitionGroupedEntries(cpDefinitionId)) {
			_cpDefinitionGroupedEntryLocalService.
				deleteCPDefinitionGroupedEntries(cpDefinitionId);
		}
	}

	@Override
	public void onUpdate(long oldCPDefinitionId, long newCPDefinitionId) {
		if (_hasCPDefinitionGroupedEntries(oldCPDefinitionId)) {
			_cpDefinitionGroupedEntryLocalService.
				cloneCPDefinitionGroupedEntries(
					oldCPDefinitionId, newCPDefinitionId);
		}
	}

	private boolean _hasCPDefinitionGroupedEntries(long cpDefinitionId) {
		int count = _cpDefinitionGroupedEntryLocalService.dslQueryCount(
			DSLQueryFactoryUtil.count(
			).from(
				CPDefinitionGroupedEntryTable.INSTANCE
			).where(
				CPDefinitionGroupedEntryTable.INSTANCE.CPDefinitionId.eq(
					cpDefinitionId)
			));

		if (count > 0) {
			return true;
		}

		return false;
	}

	@Reference
	private CPDefinitionGroupedEntryLocalService
		_cpDefinitionGroupedEntryLocalService;

}