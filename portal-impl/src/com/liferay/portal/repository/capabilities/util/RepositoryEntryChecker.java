/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.repository.capabilities.util;

import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.repository.DocumentRepository;
import com.liferay.portal.kernel.repository.model.FileEntry;

/**
 * @author Iván Zaera
 */
public class RepositoryEntryChecker {

	public RepositoryEntryChecker(DocumentRepository documentRepository) {
		_documentRepository = documentRepository;
	}

	public void checkDLFileEntry(DLFileEntry dlFileEntry) {
		_check(dlFileEntry.getFileEntryId(), dlFileEntry.getRepositoryId());
	}

	public void checkFileEntry(FileEntry fileEntry) {
		_check(fileEntry.getFileEntryId(), fileEntry.getRepositoryId());
	}

	private void _check(long fileEntryId, long fileEntryRepositoryId) {
		long repositoryId = _documentRepository.getRepositoryId();

		if (fileEntryRepositoryId != repositoryId) {
			throw new SystemException(
				StringBundler.concat(
					"File entry ", fileEntryId,
					" does not belong to repository ", repositoryId));
		}
	}

	private final DocumentRepository _documentRepository;

}