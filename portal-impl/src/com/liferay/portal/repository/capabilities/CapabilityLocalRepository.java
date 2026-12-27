/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.repository.capabilities;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.repository.LocalRepository;
import com.liferay.portal.kernel.repository.capabilities.CapabilityProvider;
import com.liferay.portal.kernel.repository.event.RepositoryEventTrigger;
import com.liferay.portal.kernel.repository.event.RepositoryEventType;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.repository.model.FileShortcut;
import com.liferay.portal.kernel.repository.model.Folder;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.util.List;

/**
 * @author Adolfo Pérez
 */
public class CapabilityLocalRepository
	extends BaseCapabilityRepository<LocalRepository>
	implements LocalRepository {

	public CapabilityLocalRepository(
		LocalRepository localRepository, CapabilityProvider capabilityProvider,
		RepositoryEventTrigger repositoryEventTrigger) {

		super(localRepository, capabilityProvider, repositoryEventTrigger);
	}

	@Override
	public void deleteAll() throws PortalException {
		LocalRepository localRepository = getRepository();

		repositoryEventTrigger.trigger(
			RepositoryEventType.Delete.class, LocalRepository.class,
			localRepository);

		localRepository.deleteAll();
	}

	@Override
	public FileEntry fetchFileEntry(long fileEntryId) throws PortalException {
		return getRepository().fetchFileEntry(fileEntryId);
	}

	@Override
	public FileEntry fetchFileEntry(long folderId, String title)
		throws PortalException {

		return getRepository().fetchFileEntry(folderId, title);
	}

	@Override
	public FileEntry fetchFileEntryByExternalReferenceCode(
		String externalReferenceCode) {

		return getRepository().fetchFileEntryByExternalReferenceCode(
			externalReferenceCode);
	}

	@Override
	public FileShortcut fetchFileShortcut(long fileShortcutId) {
		return getRepository().fetchFileShortcut(fileShortcutId);
	}

	@Override
	public FileShortcut fetchFileShortcutByExternalReferenceCode(
		String externalReferenceCode) {

		return getRepository().fetchFileShortcutByExternalReferenceCode(
			externalReferenceCode);
	}

	@Override
	public Folder fetchFolderByExternalReferenceCode(
		String externalReferenceCode) {

		return getRepository().fetchFolderByExternalReferenceCode(
			externalReferenceCode);
	}

	@Override
	public List<FileEntry> getFileEntries(
			long folderId, String[] mimeTypes, int status, int start, int end,
			OrderByComparator<FileEntry> orderByComparator)
		throws PortalException {

		return getRepository().getFileEntries(
			folderId, mimeTypes, status, start, end, orderByComparator);
	}

	@Override
	public int getFileEntriesCount(
			long folderId, String[] mimeTypes, int status)
		throws PortalException {

		return getRepository().getFileEntriesCount(folderId, mimeTypes, status);
	}

	@Override
	public FileEntry getFileEntryByExternalReferenceCode(
			String externalReferenceCode)
		throws PortalException {

		return getRepository().getFileEntryByExternalReferenceCode(
			externalReferenceCode);
	}

	@Override
	public FileEntry getFileEntryByFileName(long folderId, String fileName)
		throws PortalException {

		return getRepository().getFileEntryByFileName(folderId, fileName);
	}

	@Override
	public FileShortcut getFileShortcutByExternalReferenceCode(
			String externalReferenceCode)
		throws PortalException {

		return getRepository().getFileShortcutByExternalReferenceCode(
			externalReferenceCode);
	}

	@Override
	public Folder getFolderByExternalReferenceCode(String externalReferenceCode)
		throws PortalException {

		return getRepository().getFolderByExternalReferenceCode(
			externalReferenceCode);
	}

	@Override
	public void updateFileShortcuts(
			long oldToFileEntryId, long newToFileEntryId)
		throws PortalException {

		LocalRepository localRepository = getRepository();

		FileEntry fileEntry = localRepository.getFileEntry(oldToFileEntryId);

		fileEntry.getFileShortcuts();

		localRepository.updateFileShortcuts(oldToFileEntryId, newToFileEntryId);
	}

}