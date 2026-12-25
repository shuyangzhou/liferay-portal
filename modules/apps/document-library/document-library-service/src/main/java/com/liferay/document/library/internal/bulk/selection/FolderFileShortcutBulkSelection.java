/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.internal.bulk.selection;

import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.bulk.selection.BaseContainerEntryBulkSelection;
import com.liferay.bulk.selection.BulkSelection;
import com.liferay.bulk.selection.BulkSelectionFactory;
import com.liferay.document.library.kernel.model.DLFileShortcut;
import com.liferay.document.library.kernel.service.DLAppService;
import com.liferay.document.library.kernel.service.DLFileShortcutLocalService;
import com.liferay.petra.function.UnsafeConsumer;
import com.liferay.portal.kernel.dao.orm.ActionableDynamicQuery;
import com.liferay.portal.kernel.dao.orm.RestrictionsFactoryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.repository.model.FileShortcut;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.repository.liferayrepository.model.LiferayFileShortcut;

import java.util.Map;

/**
 * @author Adolfo Pérez
 */
public class FolderFileShortcutBulkSelection
	extends BaseContainerEntryBulkSelection<FileShortcut> {

	public FolderFileShortcutBulkSelection(
		long repositoryId, long folderId, Map<String, String[]> parameterMap,
		DLAppService dlAppService,
		DLFileShortcutLocalService dlFileShortcutLocalService) {

		super(folderId, parameterMap);

		_repositoryId = repositoryId;
		_folderId = folderId;
		_dlAppService = dlAppService;
		_dlFileShortcutLocalService = dlFileShortcutLocalService;
	}

	@Override
	public <E extends PortalException> void forEach(
			UnsafeConsumer<FileShortcut, E> unsafeConsumer)
		throws PortalException {

		ActionableDynamicQuery actionableDynamicQuery =
			_dlFileShortcutLocalService.getActionableDynamicQuery();

		actionableDynamicQuery.setAddCriteriaMethod(
			dynamicQuery -> {
				dynamicQuery.add(RestrictionsFactoryUtil.eq("active", true));
				dynamicQuery.add(
					RestrictionsFactoryUtil.eq("folderId", _folderId));
				dynamicQuery.add(
					RestrictionsFactoryUtil.eq("repositoryId", _repositoryId));
				dynamicQuery.add(
					RestrictionsFactoryUtil.eq(
						"status", WorkflowConstants.STATUS_APPROVED));
			});
		actionableDynamicQuery.setPerformActionMethod(
			(DLFileShortcut dlFileShortcut) -> unsafeConsumer.accept(
				new LiferayFileShortcut(dlFileShortcut)));

		actionableDynamicQuery.performActions();
	}

	@Override
	public Class<? extends BulkSelectionFactory>
		getBulkSelectionFactoryClass() {

		return FileShortcutBulkSelectionFactory.class;
	}

	@Override
	public long getSize() throws PortalException {
		int fileEntriesAndFileShortcutsCount =
			_dlAppService.getFileEntriesAndFileShortcutsCount(
				_repositoryId, _folderId, WorkflowConstants.STATUS_APPROVED);
		int fileEntriesCount = _dlAppService.getFileEntriesCount(
			_repositoryId, _folderId);

		return fileEntriesAndFileShortcutsCount - fileEntriesCount;
	}

	@Override
	public BulkSelection<AssetEntry> toAssetEntryBulkSelection() {
		throw new UnsupportedOperationException(
			"File shortcut is not an asset");
	}

	private final DLAppService _dlAppService;
	private final DLFileShortcutLocalService _dlFileShortcutLocalService;
	private final long _folderId;
	private final long _repositoryId;

}