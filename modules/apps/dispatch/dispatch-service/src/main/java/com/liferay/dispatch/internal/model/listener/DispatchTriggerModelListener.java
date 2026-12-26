/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dispatch.internal.model.listener;

import com.liferay.dispatch.model.DispatchTrigger;
import com.liferay.dispatch.repository.DispatchFileRepository;
import com.liferay.document.library.kernel.util.DLAppHelperThreadLocal;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.repository.LocalRepository;
import com.liferay.portal.kernel.repository.RepositoryProvider;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.systemevent.SystemEventHierarchyEntryThreadLocal;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class DispatchTriggerModelListener
	extends BaseModelListener<DispatchTrigger> {

	@Override
	public void onBeforeRemove(DispatchTrigger dispatchTrigger)
		throws ModelListenerException {

		Company company = _companyLocalService.fetchCompany(
			dispatchTrigger.getCompanyId());

		if (company == null) {
			return;
		}

		FileEntry fileEntry = _dispatchFileRepository.fetchFileEntry(
			dispatchTrigger.getDispatchTriggerId());

		if (fileEntry == null) {
			return;
		}

		try (SafeCloseable safeCloseable =
				DLAppHelperThreadLocal.setEnabledWithSafeCloseable(false)) {

			SystemEventHierarchyEntryThreadLocal.push(FileEntry.class);

			LocalRepository localRepository =
				_repositoryProvider.getFileEntryLocalRepository(
					fileEntry.getFileEntryId());

			localRepository.deleteFileEntry(fileEntry.getFileEntryId());
		}
		catch (PortalException portalException) {
			throw new ModelListenerException(portalException);
		}
		finally {
			SystemEventHierarchyEntryThreadLocal.pop(FileEntry.class);
		}
	}

	@Reference
	private CompanyLocalService _companyLocalService;

	@Reference
	private DispatchFileRepository _dispatchFileRepository;

	@Reference
	private RepositoryProvider _repositoryProvider;

}