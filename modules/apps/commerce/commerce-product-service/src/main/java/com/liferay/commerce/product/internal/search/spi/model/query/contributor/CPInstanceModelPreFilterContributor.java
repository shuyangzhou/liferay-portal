/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.search.spi.model.query.contributor;

import com.liferay.commerce.product.constants.CPField;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.search.SearchContext;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.search.spi.model.query.contributor.ModelPreFilterContributor;
import com.liferay.portal.search.spi.model.registrar.ModelSearchSettings;

import org.osgi.service.component.annotations.Component;

/**
 * @author Brian I. Kim
 */
@Component(
	property = "indexer.class.name=com.liferay.commerce.product.model.CPInstance",
	service = ModelPreFilterContributor.class
)
public class CPInstanceModelPreFilterContributor
	implements ModelPreFilterContributor {

	@Override
	public void contribute(
		BooleanFilter booleanFilter, ModelSearchSettings modelSearchSettings,
		SearchContext searchContext) {

		_filterByCPDefinitionId(booleanFilter, searchContext);
		_filterByCPDefinitionStatus(booleanFilter, searchContext);
		_filterByReplacedCPInstances(booleanFilter, searchContext);
		_filterByStatus(booleanFilter, searchContext);
	}

	private void _filterByCPDefinitionId(
		BooleanFilter booleanFilter, SearchContext searchContext) {

		long cpDefinitionId = GetterUtil.getLong(
			searchContext.getAttribute(CPField.CP_DEFINITION_ID));

		if (cpDefinitionId > 0) {
			booleanFilter.addRequiredTerm(
				CPField.CP_DEFINITION_ID, cpDefinitionId);
		}
	}

	private void _filterByCPDefinitionStatus(
		BooleanFilter booleanFilter, SearchContext searchContext) {

		int cpDefinitionStatus = GetterUtil.getInteger(
			searchContext.getAttribute(CPField.CP_DEFINITION_STATUS));

		if (cpDefinitionStatus == WorkflowConstants.STATUS_ANY) {
			booleanFilter.addRangeTerm(
				CPField.CP_DEFINITION_STATUS, WorkflowConstants.STATUS_APPROVED,
				WorkflowConstants.STATUS_SCHEDULED);
		}
		else {
			booleanFilter.addRequiredTerm(
				CPField.CP_DEFINITION_STATUS, cpDefinitionStatus);
		}
	}

	private void _filterByReplacedCPInstances(
		BooleanFilter booleanFilter, SearchContext searchContext) {

		String replacementCPInstanceUuid = GetterUtil.getString(
			searchContext.getAttribute(CPField.REPLACEMENT_CP_INSTANCE_UUID));

		long replacementCProductId = GetterUtil.getLong(
			searchContext.getAttribute(CPField.REPLACEMENT_CPRODUCT_ID));

		if (Validator.isNotNull(replacementCPInstanceUuid) &&
			(replacementCProductId > 0)) {

			booleanFilter.addRequiredTerm(
				CPField.REPLACEMENT_CP_INSTANCE_UUID,
				replacementCPInstanceUuid);
			booleanFilter.addRequiredTerm(
				CPField.REPLACEMENT_CPRODUCT_ID, replacementCProductId);
		}
	}

	private void _filterByStatus(
		BooleanFilter booleanFilter, SearchContext searchContext) {

		int status = GetterUtil.getInteger(
			searchContext.getAttribute(Field.STATUS),
			WorkflowConstants.STATUS_APPROVED);

		if (status != WorkflowConstants.STATUS_ANY) {
			booleanFilter.addRequiredTerm(Field.STATUS, status);
		}
	}

}