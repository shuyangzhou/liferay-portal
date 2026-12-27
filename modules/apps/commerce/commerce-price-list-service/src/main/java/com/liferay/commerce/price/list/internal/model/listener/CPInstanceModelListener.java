/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.price.list.internal.model.listener;

import com.liferay.commerce.price.list.model.CommercePriceEntryTable;
import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.service.CPInstanceLocalService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.ModelListener;

import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Alessio Antonio Rendina
 */
@Component(service = ModelListener.class)
public class CPInstanceModelListener
	extends BaseReindexCommercePriceEntriesModelListener<CPInstance> {

	@Override
	public void onAfterUpdate(
		CPInstance originalCPInstance, CPInstance cpInstance) {

		if (!Objects.equals(
				originalCPInstance.getExternalReferenceCode(),
				cpInstance.getExternalReferenceCode()) ||
			!Objects.equals(originalCPInstance.getSku(), cpInstance.getSku())) {

			reindexCommercePriceEntries(
				CommercePriceEntryTable.INSTANCE.CPInstanceUuid.eq(
					cpInstance.getCPInstanceUuid()));
		}
	}

	@Override
	public void onBeforeRemove(CPInstance cpInstance) {
		try {
			int cpInstancesCount = _cpInstanceLocalService.getCPInstancesCount(
				cpInstance.getCPInstanceUuid());

			if (cpInstancesCount == 1) {
				commercePriceEntryLocalService.deleteCommercePriceEntries(
					cpInstance.getCPInstanceUuid());
			}
		}
		catch (PortalException portalException) {
			if (_log.isWarnEnabled()) {
				_log.warn(portalException);
			}
		}
	}

	private static final Log _log = LogFactoryUtil.getLog(
		CPInstanceModelListener.class);

	@Reference
	private CPInstanceLocalService _cpInstanceLocalService;

}