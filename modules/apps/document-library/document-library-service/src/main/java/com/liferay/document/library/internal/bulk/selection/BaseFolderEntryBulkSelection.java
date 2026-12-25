/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.internal.bulk.selection;

import com.liferay.bulk.selection.BaseContainerEntryBulkSelection;
import com.liferay.petra.function.UnsafeConsumer;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.repository.DocumentRepository;
import com.liferay.portal.kernel.repository.RepositoryProvider;
import com.liferay.portal.kernel.repository.capabilities.BulkOperationCapability;
import com.liferay.portal.kernel.repository.model.RepositoryModel;
import com.liferay.portal.kernel.repository.model.RepositoryModelOperation;

import java.util.List;
import java.util.Map;

/**
 * @author Adolfo Pérez
 */
public abstract class BaseFolderEntryBulkSelection<T extends RepositoryModel<T>>
	extends BaseContainerEntryBulkSelection<T> {

	public BaseFolderEntryBulkSelection(
		long repositoryId, long folderId, Map<String, String[]> parameterMap,
		RepositoryProvider repositoryProvider) {

		super(folderId, parameterMap);

		this.repositoryId = repositoryId;
		this.folderId = folderId;

		_repositoryProvider = repositoryProvider;
	}

	@Override
	public <E extends PortalException> void forEach(
			UnsafeConsumer<T, E> unsafeConsumer)
		throws PortalException {

		DocumentRepository documentRepository =
			_repositoryProvider.getLocalRepository(repositoryId);

		if (!documentRepository.isCapabilityProvided(
				BulkOperationCapability.class)) {

			for (T entry : getEntries()) {
				unsafeConsumer.accept(entry);
			}

			return;
		}

		BulkOperationCapability bulkOperationCapability =
			documentRepository.getCapability(BulkOperationCapability.class);

		BulkOperationCapability.Filter<Long> bulkFilter =
			new BulkOperationCapability.Filter<>(
				BulkOperationCapability.Field.FolderId.class,
				BulkOperationCapability.Operator.EQ, folderId);

		bulkOperationCapability.execute(
			bulkFilter, getRepositoryModelOperation(unsafeConsumer));
	}

	protected abstract List<T> getEntries() throws PortalException;

	protected abstract <E extends PortalException> RepositoryModelOperation
		getRepositoryModelOperation(UnsafeConsumer<? super T, E> action);

	protected final long folderId;
	protected final long repositoryId;

	private final RepositoryProvider _repositoryProvider;

}