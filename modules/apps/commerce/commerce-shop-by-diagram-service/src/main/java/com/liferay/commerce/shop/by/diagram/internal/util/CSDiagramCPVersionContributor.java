/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.shop.by.diagram.internal.util;

import com.liferay.commerce.product.model.CPAttachmentFileEntry;
import com.liferay.commerce.product.service.CPAttachmentFileEntryLocalService;
import com.liferay.commerce.product.util.CPVersionContributor;
import com.liferay.commerce.shop.by.diagram.model.CSDiagramEntry;
import com.liferay.commerce.shop.by.diagram.model.CSDiagramEntryTable;
import com.liferay.commerce.shop.by.diagram.model.CSDiagramPin;
import com.liferay.commerce.shop.by.diagram.model.CSDiagramSetting;
import com.liferay.commerce.shop.by.diagram.service.CSDiagramEntryLocalService;
import com.liferay.commerce.shop.by.diagram.service.CSDiagramPinLocalService;
import com.liferay.commerce.shop.by.diagram.service.CSDiagramSettingLocalService;
import com.liferay.counter.kernel.service.CounterLocalService;
import com.liferay.expando.kernel.util.ExpandoBridgeUtil;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.uuid.PortalUUIDUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

import java.util.List;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(
	property = "commerce.product.content.contributor.name=CSDiagramCPVersionContributor",
	service = CPVersionContributor.class
)
public class CSDiagramCPVersionContributor implements CPVersionContributor {

	@Override
	public void onDelete(long cpDefinitionId) {
	}

	@Override
	public void onUpdate(long oldCPDefinitionId, long newCPDefinitionId) {
		_copyCSDiagramEntries(oldCPDefinitionId, newCPDefinitionId);
		_copyCSDiagramPins(oldCPDefinitionId, newCPDefinitionId);
		_copyCSDiagramSetting(oldCPDefinitionId, newCPDefinitionId);
	}

	private void _copyCSDiagramEntries(
		long oldCPDefinitionId, long newCPDefinitionId) {

		for (CSDiagramEntry csDiagramEntry :
				_csDiagramEntryLocalService.<List<CSDiagramEntry>>dslQuery(
					DSLQueryFactoryUtil.select(
						CSDiagramEntryTable.INSTANCE
					).from(
						CSDiagramEntryTable.INSTANCE
					).where(
						CSDiagramEntryTable.INSTANCE.CPDefinitionId.eq(
							oldCPDefinitionId)
					))) {

			CSDiagramEntry newCSDiagramEntry =
				(CSDiagramEntry)csDiagramEntry.clone();

			long csDiagramEntryId = _counterLocalService.increment();

			newCSDiagramEntry.setExternalReferenceCode(
				String.valueOf(csDiagramEntryId));
			newCSDiagramEntry.setCSDiagramEntryId(csDiagramEntryId);

			newCSDiagramEntry.setCPDefinitionId(newCPDefinitionId);

			ExpandoBridgeUtil.copyExpandoBridgeAttributes(
				csDiagramEntry.getExpandoBridge(),
				newCSDiagramEntry.getExpandoBridge());

			_csDiagramEntryLocalService.addCSDiagramEntry(newCSDiagramEntry);
		}
	}

	private void _copyCSDiagramPins(
		long oldCPDefinitionId, long newCPDefinitionId) {

		for (CSDiagramPin csDiagramPin :
				_csDiagramPinLocalService.getCSDiagramPins(
					oldCPDefinitionId, QueryUtil.ALL_POS, QueryUtil.ALL_POS)) {

			CSDiagramPin newCSDiagramPin = (CSDiagramPin)csDiagramPin.clone();

			newCSDiagramPin.setCSDiagramPinId(_counterLocalService.increment());
			newCSDiagramPin.setCPDefinitionId(newCPDefinitionId);

			_csDiagramPinLocalService.addCSDiagramPin(newCSDiagramPin);
		}
	}

	private void _copyCSDiagramSetting(
		long oldCPDefinitionId, long newCPDefinitionId) {

		CSDiagramSetting csDiagramSetting =
			_csDiagramSettingLocalService.fetchCSDiagramSettingByCPDefinitionId(
				oldCPDefinitionId);

		if (csDiagramSetting == null) {
			return;
		}

		CSDiagramSetting newCSDiagramSetting =
			(CSDiagramSetting)csDiagramSetting.clone();

		newCSDiagramSetting.setUuid(PortalUUIDUtil.generate());
		newCSDiagramSetting.setCSDiagramSettingId(
			_counterLocalService.increment());
		newCSDiagramSetting.setCPAttachmentFileEntryId(
			_getCPAttachmentFileEntryId(
				csDiagramSetting.getCPAttachmentFileEntryId(),
				newCPDefinitionId));
		newCSDiagramSetting.setCPDefinitionId(newCPDefinitionId);

		_csDiagramSettingLocalService.addCSDiagramSetting(newCSDiagramSetting);
	}

	private long _getCPAttachmentFileEntryId(
		long cpAttachmentFileEntryId, long newCPDefinitionId) {

		CPAttachmentFileEntry cpAttachmentFileEntry =
			_cpAttachmentFileEntryLocalService.fetchCPAttachmentFileEntry(
				cpAttachmentFileEntryId);

		if (cpAttachmentFileEntry == null) {
			return cpAttachmentFileEntryId;
		}

		try {
			for (CPAttachmentFileEntry newCPAttachmentFileEntry :
					_cpAttachmentFileEntryLocalService.
						getCPAttachmentFileEntries(
							cpAttachmentFileEntry.getClassNameId(),
							newCPDefinitionId, cpAttachmentFileEntry.getType(),
							WorkflowConstants.STATUS_ANY, QueryUtil.ALL_POS,
							QueryUtil.ALL_POS)) {

				if ((cpAttachmentFileEntry.getFileEntryId() ==
						newCPAttachmentFileEntry.getFileEntryId()) &&
					Objects.equals(
						cpAttachmentFileEntry.getCDNURL(),
						newCPAttachmentFileEntry.getCDNURL())) {

					return newCPAttachmentFileEntry.
						getCPAttachmentFileEntryId();
				}
			}
		}
		catch (PortalException portalException) {
			throw new SystemException(portalException);
		}

		return cpAttachmentFileEntryId;
	}

	@Reference
	private CounterLocalService _counterLocalService;

	@Reference
	private CPAttachmentFileEntryLocalService
		_cpAttachmentFileEntryLocalService;

	@Reference
	private CSDiagramEntryLocalService _csDiagramEntryLocalService;

	@Reference
	private CSDiagramPinLocalService _csDiagramPinLocalService;

	@Reference
	private CSDiagramSettingLocalService _csDiagramSettingLocalService;

}