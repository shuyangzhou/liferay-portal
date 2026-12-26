/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.internal.model.listener;

import com.liferay.document.library.kernel.model.DLFolder;
import com.liferay.document.library.kernel.service.DLFolderLocalService;
import com.liferay.dynamic.data.mapping.constants.DDMFormConstants;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.model.Repository;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.RepositoryLocalService;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Carolina Barbosa
 */
@Component(service = ModelListener.class)
public class UserModelListener extends BaseModelListener<User> {

	@Override
	public void onAfterRemove(User user) {
		_renameDLFolders(
			user.getCompanyId(), user.getScreenName(),
			user.getScreenName() + StringPool.SPACE + user.getUserId());
	}

	@Override
	public void onAfterUpdate(User originalUser, User user) {
		String originalScreenName = originalUser.getScreenName();

		if (!originalScreenName.equals(user.getScreenName())) {
			_renameDLFolders(
				user.getCompanyId(), originalScreenName, user.getScreenName());
		}
	}

	private void _renameDLFolders(
		long companyId, String originalName, String name) {

		for (Repository repository :
				_repositoryLocalService.getRepositories(
					DDMFormConstants.SERVICE_NAME)) {

			if (repository.getCompanyId() != companyId) {
				continue;
			}

			DLFolder parentDLFolder = _dlFolderLocalService.fetchFolder(
				repository.getGroupId(), repository.getDlFolderId(),
				DDMFormConstants.DDM_FORM_UPLOADED_FILES_FOLDER_NAME);

			if (parentDLFolder == null) {
				continue;
			}

			DLFolder dlFolder = _dlFolderLocalService.fetchFolder(
				repository.getGroupId(), parentDLFolder.getFolderId(),
				originalName);

			if (dlFolder == null) {
				continue;
			}

			DLFolder existingDLFolder = _dlFolderLocalService.fetchFolder(
				repository.getGroupId(), parentDLFolder.getFolderId(), name);

			if (existingDLFolder != null) {
				continue;
			}

			dlFolder.setName(name);

			_dlFolderLocalService.updateDLFolder(dlFolder);
		}
	}

	@Reference
	private DLFolderLocalService _dlFolderLocalService;

	@Reference
	private RepositoryLocalService _repositoryLocalService;

}