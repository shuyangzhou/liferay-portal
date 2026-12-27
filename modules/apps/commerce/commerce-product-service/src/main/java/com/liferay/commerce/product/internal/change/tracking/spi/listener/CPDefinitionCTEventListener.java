/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.change.tracking.spi.listener;

import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.exception.CTEventException;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.change.tracking.util.CTPreviewURLUtil;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPDefinitionLocalization;
import com.liferay.commerce.product.service.CPDefinitionLocalService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.Portal;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = CTEventListener.class)
public class CPDefinitionCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) throws CTEventException {
		for (CTEntry ctEntry :
				_ctEntryLocalService.getCTEntries(
					ctCollectionId,
					_portal.getClassNameId(CPDefinition.class.getName()))) {

			CPDefinition cpDefinition =
				_cpDefinitionLocalService.fetchCPDefinition(
					ctEntry.getModelClassPK());

			if (cpDefinition == null) {
				continue;
			}

			try {
				_removePreviewCTCollectionId(cpDefinition, ctCollectionId);
			}
			catch (PortalException portalException) {
				throw new CTEventException(portalException);
			}
		}
	}

	private void _removePreviewCTCollectionId(
			CPDefinition cpDefinition, long ctCollectionId)
		throws PortalException {

		for (CPDefinitionLocalization cpDefinitionLocalization :
				_cpDefinitionLocalService.getCPDefinitionLocalizations(
					cpDefinition.getCPDefinitionId())) {

			String description = CTPreviewURLUtil.removePreviewCTCollectionId(
				ctCollectionId, cpDefinitionLocalization.getDescription());

			if (description.equals(cpDefinitionLocalization.getDescription())) {
				continue;
			}

			_cpDefinitionLocalService.updateCPDefinitionLocalization(
				cpDefinition, cpDefinitionLocalization.getLanguageId(),
				description, cpDefinitionLocalization.getMetaDescription(),
				cpDefinitionLocalization.getMetaKeywords(),
				cpDefinitionLocalization.getMetaTitle(),
				cpDefinitionLocalization.getName(),
				cpDefinitionLocalization.getShortDescription());
		}
	}

	@Reference
	private CPDefinitionLocalService _cpDefinitionLocalService;

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private Portal _portal;

}