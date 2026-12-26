/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.bulk.selection;

import com.liferay.bulk.selection.BulkSelectionAction;
import com.liferay.object.rest.manager.v1_0.DefaultObjectEntryManager;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;

import org.osgi.service.component.annotations.Component;

/**
 * @author Alicia García
 */
@Component(
	property = "bulk.selection.action.key=copy.object",
	service = BulkSelectionAction.class
)
public class CopyBulkSelectionAction
	extends BaseTargetFolderBulkSelectionAction {

	@Override
	protected void executeObjectEntry(
			DefaultObjectEntryManager defaultObjectEntryManager,
			DTOConverterContext dtoConverterContext, long objectEntryId,
			long targetObjectEntryFolderId)
		throws Exception {

		defaultObjectEntryManager.copyObjectEntry(
			dtoConverterContext, objectEntryId, targetObjectEntryFolderId,
			false);
	}

	@Override
	protected void executeObjectEntryFolder(
			long objectEntryFolderId, ServiceContext serviceContext,
			long targetObjectEntryFolderId)
		throws Exception {

		objectEntryFolderService.copyObjectEntryFolder(
			objectEntryFolderId, targetObjectEntryFolderId, false,
			serviceContext);
	}

}