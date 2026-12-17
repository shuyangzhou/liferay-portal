/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.service;

import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.journal.model.JournalFolder;
import com.liferay.portal.kernel.aop.CheckedByMethod;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.util.List;
import java.util.Locale;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for JournalFolder. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Brian Wing Shun Chan
 * @see JournalFolderServiceUtil
 * @generated
 */
@AccessControlled
@CTAware
@JSONWebService
@ProviderType
@Transactional(
	isolation = Isolation.PORTAL,
	rollbackFor = {PortalException.class, SystemException.class}
)
public interface JournalFolderService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.journal.service.impl.JournalFolderServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the journal folder remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link JournalFolderServiceUtil} if injection and service tracking are not available.
	 */
	public JournalFolder addFolder(
			String externalReferenceCode,
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = JournalFolder.class) long parentFolderId,
			String name, String description, ServiceContext serviceContext)
		throws PortalException;

	public void deleteFolder(
			@InCompany(model = JournalFolder.class) long folderId)
		throws PortalException;

	public void deleteFolder(
			@InCompany(model = JournalFolder.class) long folderId,
			boolean includeTrashedEntries)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public JournalFolder fetchFolder(
			@InCompany(model = JournalFolder.class) long folderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DDMStructure> getDDMStructures(
			long[] groupIds,
			@InCompany(model = JournalFolder.class) long folderId,
			int restrictionType)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DDMStructure> getDDMStructures(
			long[] groupIds,
			@InCompany(model = JournalFolder.class) long folderId,
			int restrictionType,
			OrderByComparator<DDMStructure> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public JournalFolder getFolder(
			@InCompany(model = JournalFolder.class) long folderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public JournalFolder getFolderByExternalReferenceCode(
			@InCompany(model = Group.class) long groupId,
			String externalReferenceCode)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Long> getFolderIds(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = JournalFolder.class) long folderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<JournalFolder> getFolders(
		@InCompany(model = Group.class) long groupId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<JournalFolder> getFolders(
		@InCompany(model = Group.class) long groupId, long parentFolderId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<JournalFolder> getFolders(
		@InCompany(model = Group.class) long groupId, long parentFolderId,
		int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<JournalFolder> getFolders(
		@InCompany(model = Group.class) long groupId, long parentFolderId,
		int start, int end);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<JournalFolder> getFolders(
		@InCompany(model = Group.class) long groupId, long parentFolderId,
		int status, int start, int end);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndArticles(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, int status, int start, int end,
		OrderByComparator<?> orderByComparator);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndArticles(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, int start, int end,
		OrderByComparator<?> orderByComparator);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndArticles(
		@InCompany(model = Group.class) long groupId,
		@InCompany(model = User.class) long userId,
		@CheckedByMethod long folderId, int status, int start, int end,
		OrderByComparator<?> orderByComparator);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndArticles(
		@InCompany(model = Group.class) long groupId,
		@InCompany(model = User.class) long userId,
		@CheckedByMethod long folderId, int status, Locale locale, int start,
		int end, OrderByComparator<?> orderByComparator);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndArticles(
		@InCompany(model = Group.class) long groupId,
		@InCompany(model = User.class) long userId,
		@CheckedByMethod long folderId, long ddmStructureId, int status,
		Locale locale, int start, int end,
		OrderByComparator<?> orderByComparator);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndArticles(
		@InCompany(model = Group.class) long groupId,
		@InCompany(model = User.class) long userId,
		@CheckedByMethod long folderId, long ddmStructureId, int status,
		Locale locale, int[] excludedStatuses, int start, int end,
		OrderByComparator<?> orderByComparator);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndArticlesCount(
		@InCompany(model = Group.class) long groupId, List<Long> folderIds,
		int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndArticlesCount(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndArticlesCount(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndArticlesCount(
		@InCompany(model = Group.class) long groupId,
		@InCompany(model = User.class) long userId,
		@CheckedByMethod long folderId, int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndArticlesCount(
		@InCompany(model = Group.class) long groupId,
		@InCompany(model = User.class) long userId,
		@CheckedByMethod long folderId, long ddmStructureId, int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndArticlesCount(
		@InCompany(model = Group.class) long groupId,
		@InCompany(model = User.class) long userId,
		@CheckedByMethod long folderId, long ddmStructureId,
		int[] excludedStatuses, int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersCount(
		@InCompany(model = Group.class) long groupId, long parentFolderId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersCount(
		@InCompany(model = Group.class) long groupId, long parentFolderId,
		int status);

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public void getSubfolderIds(
		List<Long> folderIds, @InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, boolean recurse);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Long> getSubfolderIds(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, boolean recurse);

	public JournalFolder moveFolder(
			@InCompany(model = JournalFolder.class) long folderId,
			long parentFolderId, ServiceContext serviceContext)
		throws PortalException;

	public JournalFolder moveFolderFromTrash(
			@InCompany(model = JournalFolder.class) long folderId,
			long parentFolderId, ServiceContext serviceContext)
		throws PortalException;

	public JournalFolder moveFolderToTrash(
			@InCompany(model = JournalFolder.class) long folderId)
		throws PortalException;

	public void restoreFolderFromTrash(
			@InCompany(model = JournalFolder.class) long folderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DDMStructure> searchDDMStructures(
			@InCompany long companyId, long[] groupIds,
			@InCompany(model = JournalFolder.class) long folderId,
			int restrictionType, String keywords, int start, int end,
			OrderByComparator<DDMStructure> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int searchDDMStructuresCount(
			@InCompany long companyId, long[] groupIds,
			@InCompany(model = JournalFolder.class) long folderId,
			int restrictionType, String keywords)
		throws PortalException;

	public void subscribe(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = JournalFolder.class) long folderId)
		throws PortalException;

	public void unsubscribe(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = JournalFolder.class) long folderId)
		throws PortalException;

	public JournalFolder updateFolder(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = JournalFolder.class) long folderId,
			long parentFolderId, String name, String description,
			boolean mergeWithParentFolder, ServiceContext serviceContext)
		throws PortalException;

	public JournalFolder updateFolder(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = JournalFolder.class) long folderId,
			long parentFolderId, String name, String description,
			long[] ddmStructureIds, int restrictionType,
			boolean mergeWithParentFolder, ServiceContext serviceContext)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:-801339637