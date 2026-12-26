/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.exportimport.staged.model.repository;

import com.liferay.exportimport.staged.model.repository.StagedModelRepository;
import com.liferay.knowledge.base.model.KBComment;
import com.liferay.knowledge.base.service.KBCommentLocalService;
import com.liferay.portal.kernel.exception.PortalException;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Akos Thurzo
 */
@Component(
	property = "model.class.name=com.liferay.knowledge.base.model.KBComment",
	service = StagedModelRepository.class
)
public class KBCommentStagedModelRepository
	extends BaseKBStagedModelRepository<KBComment> {

	@Override
	public KBComment getStagedModel(long kbCommentId) throws PortalException {
		return _kbCommentLocalService.getKBComment(kbCommentId);
	}

	@Reference
	private KBCommentLocalService _kbCommentLocalService;

}