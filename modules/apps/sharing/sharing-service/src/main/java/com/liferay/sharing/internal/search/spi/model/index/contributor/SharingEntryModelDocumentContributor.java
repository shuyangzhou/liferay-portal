/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.sharing.internal.search.spi.model.index.contributor;

import com.liferay.depot.constants.DepotConstants;
import com.liferay.depot.model.DepotEntry;
import com.liferay.depot.service.DepotEntryLocalService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.search.Document;
import com.liferay.portal.kernel.search.Field;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.search.spi.model.index.contributor.ModelDocumentContributor;
import com.liferay.sharing.configuration.SharingConfiguration;
import com.liferay.sharing.configuration.SharingConfigurationFactory;
import com.liferay.sharing.interpreter.SharingEntryInterpreter;
import com.liferay.sharing.interpreter.SharingEntryInterpreterProvider;
import com.liferay.sharing.model.SharingEntry;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Mikel Lorza
 */
@Component(
	property = "indexer.class.name=com.liferay.sharing.model.SharingEntry",
	service = ModelDocumentContributor.class
)
public class SharingEntryModelDocumentContributor
	implements ModelDocumentContributor<SharingEntry> {

	@Override
	public void contribute(Document document, SharingEntry sharingEntry) {
		SharingEntryInterpreter sharingEntryInterpreter =
			_sharingEntryInterpreterProvider.getSharingEntryInterpreter(
				sharingEntry);

		Map<Locale, String> titleMap = null;

		if (sharingEntryInterpreter != null) {
			titleMap = sharingEntryInterpreter.getTitleMap(sharingEntry);
		}

		Group group = _groupLocalService.fetchGroup(sharingEntry.getGroupId());

		if ((group == null) && _log.isWarnEnabled()) {
			_log.warn(
				"Unable to get group " + sharingEntry.getGroupId() +
					" while indexing document");
		}

		document.addKeyword(Field.CLASS_NAME_ID, sharingEntry.getClassNameId());
		document.addKeyword(
			Field.CLASS_PK, String.valueOf(sharingEntry.getClassPK()));
		document.addDate(Field.CREATE_DATE, sharingEntry.getCreateDate());
		document.addDate(Field.MODIFIED_DATE, sharingEntry.getModifiedDate());
		document.addLocalizedText(Field.TITLE, titleMap);
		document.addKeyword(Field.USER_ID, sharingEntry.getUserId());
		document.addLocalizedText("localized_title", titleMap, true);
		document.addKeyword(
			"sharingEntryId", String.valueOf(sharingEntry.getSharingEntryId()));
		document.addKeyword("spaceDepotEntry", _isSpaceDepotEntry(group));
		document.addKeyword(
			"toUserGroupId", String.valueOf(sharingEntry.getToUserGroupId()));
		document.addKeyword(
			"toUserId", String.valueOf(sharingEntry.getToUserId()));
		document.addKeyword(
			"visible",
			_isVisible(group, sharingEntry, sharingEntryInterpreter));
	}

	private boolean _isSpaceDepotEntry(Group group) {
		if ((group == null) || !group.isDepot()) {
			return false;
		}

		DepotEntry depotEntry = _depotEntryLocalService.fetchGroupDepotEntry(
			group.getGroupId());

		if ((depotEntry != null) &&
			Objects.equals(depotEntry.getType(), DepotConstants.TYPE_SPACE)) {

			return true;
		}

		return false;
	}

	private boolean _isVisible(
		Group group, SharingEntry sharingEntry,
		SharingEntryInterpreter sharingEntryInterpreter) {

		try {
			if ((group == null) || (sharingEntryInterpreter == null) ||
				!sharingEntryInterpreter.isVisible(sharingEntry)) {

				return false;
			}

			SharingConfiguration groupSharingConfiguration =
				_sharingConfigurationFactory.getGroupSharingConfiguration(
					group);

			return groupSharingConfiguration.isEnabled();
		}
		catch (PortalException portalException) {
			if (_log.isWarnEnabled()) {
				_log.warn(portalException);
			}

			return false;
		}
	}

	private static final Log _log = LogFactoryUtil.getLog(
		SharingEntryModelDocumentContributor.class);

	@Reference
	private DepotEntryLocalService _depotEntryLocalService;

	@Reference
	private GroupLocalService _groupLocalService;

	@Reference
	private SharingConfigurationFactory _sharingConfigurationFactory;

	@Reference
	private SharingEntryInterpreterProvider _sharingEntryInterpreterProvider;

}