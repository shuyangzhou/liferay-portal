/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.bulk.selection;

import com.liferay.object.exception.ObjectDefinitionScopeException;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.model.ObjectEntryFolder;
import com.liferay.object.rest.manager.v1_0.DefaultObjectEntryManager;
import com.liferay.object.rest.manager.v1_0.DefaultObjectEntryManagerProvider;
import com.liferay.object.rest.manager.v1_0.ObjectEntryManagerRegistry;
import com.liferay.object.service.ObjectEntryFolderService;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.vulcan.dto.converter.DTOConverterContext;
import com.liferay.portal.vulcan.dto.converter.DTOConverterRegistry;
import com.liferay.portal.vulcan.dto.converter.DefaultDTOConverterContext;
import com.liferay.site.cms.site.initializer.bulk.selection.BaseObjectBulkSelectionAction;

import java.io.Serializable;

import java.util.Map;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseTargetFolderBulkSelectionAction
	extends BaseObjectBulkSelectionAction {

	protected void doExecute(
			long groupId, Object object, long targetObjectEntryFolderId,
			User user)
		throws Exception {

		if (object instanceof ObjectEntry objectEntry) {
			ObjectDefinition objectDefinition =
				objectDefinitionLocalService.getObjectDefinition(
					objectEntry.getObjectDefinitionId());

			executeObjectEntry(
				DefaultObjectEntryManagerProvider.provide(
					objectEntryManagerRegistry.getObjectEntryManager(
						objectDefinition.getCompanyId(),
						objectDefinition.getStorageType())),
				new DefaultDTOConverterContext(
					dtoConverterRegistry, objectEntry.getObjectEntryId(),
					PortalUtil.getSiteDefaultLocale(groupId), null, user),
				objectEntry.getObjectEntryId(), targetObjectEntryFolderId);
		}
		else if (object instanceof ObjectEntryFolder objectEntryFolder) {
			ServiceContext serviceContext = new ServiceContext();

			serviceContext.setUserId(user.getUserId());

			executeObjectEntryFolder(
				objectEntryFolder.getObjectEntryFolderId(), serviceContext,
				targetObjectEntryFolderId);
		}
		else {
			throw new IllegalArgumentException("Unsupported object " + object);
		}
	}

	@Override
	protected void doExecute(
			User user, Map<String, Serializable> inputMap, Object object)
		throws Exception {

		Long objectEntryFolderId = (Long)inputMap.get("objectEntryFolderId");

		if (Validator.isNull(objectEntryFolderId)) {
			throw new IllegalArgumentException(
				"Object entry folder ID is null");
		}

		ObjectEntryFolder targetObjectEntryFolder =
			objectEntryFolderService.getObjectEntryFolder(objectEntryFolderId);

		doExecute(
			targetObjectEntryFolder.getGroupId(), object,
			targetObjectEntryFolder.getObjectEntryFolderId(), user);
	}

	protected abstract void executeObjectEntry(
			DefaultObjectEntryManager defaultObjectEntryManager,
			DTOConverterContext dtoConverterContext, long objectEntryId,
			long targetObjectEntryFolderId)
		throws Exception;

	protected abstract void executeObjectEntryFolder(
			long objectEntryFolderId, ServiceContext serviceContext,
			long targetObjectEntryFolderId)
		throws Exception;

	@Override
	protected String getTaskResult(Exception exception) {
		if (exception instanceof ObjectDefinitionScopeException) {
			return "structureNotInDestinationSpace";
		}

		return super.getTaskResult(exception);
	}

	@Reference
	protected DTOConverterRegistry dtoConverterRegistry;

	@Reference
	protected ObjectEntryFolderService objectEntryFolderService;

	@Reference
	protected ObjectEntryManagerRegistry objectEntryManagerRegistry;

}