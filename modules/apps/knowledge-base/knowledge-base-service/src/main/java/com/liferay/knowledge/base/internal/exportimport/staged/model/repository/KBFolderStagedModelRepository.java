/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.exportimport.staged.model.repository;

import com.liferay.exportimport.staged.model.repository.StagedModelRepository;
import com.liferay.knowledge.base.model.KBFolder;
import com.liferay.knowledge.base.service.KBFolderLocalService;
import com.liferay.portal.kernel.exception.PortalException;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Akos Thurzo
 */
@Component(
	property = "model.class.name=com.liferay.knowledge.base.model.KBFolder",
	service = StagedModelRepository.class
)
public class KBFolderStagedModelRepository
	extends BaseKBStagedModelRepository<KBFolder> {

	@Override
	public KBFolder getStagedModel(long kbFolderId) throws PortalException {
		return _kbFolderLocalService.getKBFolder(kbFolderId);
	}

	@Reference
	private KBFolderLocalService _kbFolderLocalService;

}