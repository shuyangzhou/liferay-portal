/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.model.listener;

import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.model.CPInstanceUnitOfMeasure;
import com.liferay.commerce.product.service.CPInstanceUnitOfMeasureLocalService;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;

import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CPInstanceModelListener extends BaseModelListener<CPInstance> {

	@Override
	public void onAfterUpdate(
		CPInstance originalCPInstance, CPInstance cpInstance) {

		if (Objects.equals(originalCPInstance.getSku(), cpInstance.getSku())) {
			return;
		}

		for (CPInstanceUnitOfMeasure cpInstanceUnitOfMeasure :
				_cpInstanceUnitOfMeasureLocalService.
					getCPInstanceUnitOfMeasures(
						cpInstance.getCPInstanceId(), QueryUtil.ALL_POS,
						QueryUtil.ALL_POS, null)) {

			cpInstanceUnitOfMeasure.setSku(cpInstance.getSku());

			_cpInstanceUnitOfMeasureLocalService.updateCPInstanceUnitOfMeasure(
				cpInstanceUnitOfMeasure);
		}
	}

	@Reference
	private CPInstanceUnitOfMeasureLocalService
		_cpInstanceUnitOfMeasureLocalService;

}