/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.kernel.service;

import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.document.library.kernel.model.DLFileEntryType;
import com.liferay.document.library.kernel.model.DLFileVersion;
import com.liferay.document.library.kernel.model.DLFolder;
import com.liferay.document.library.kernel.model.DLVersionNumberIncrease;
import com.liferay.dynamic.data.mapping.kernel.DDMFormValues;
import com.liferay.portal.kernel.aop.AnyGroup;
import com.liferay.portal.kernel.aop.CheckedByMethod;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.lock.Lock;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.search.Hits;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.io.File;
import java.io.InputStream;
import java.io.Serializable;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for DLFileEntry. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Brian Wing Shun Chan
 * @see DLFileEntryServiceUtil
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
public interface DLFileEntryService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.portlet.documentlibrary.service.impl.DLFileEntryServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the document library file entry remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link DLFileEntryServiceUtil} if injection and service tracking are not available.
	 */
	public DLFileEntry addFileEntry(
			String externalReferenceCode,
			@GroupScope @InCompany(model = Group.class) long groupId,
			long repositoryId, @InGroup(model = DLFolder.class) long folderId,
			String sourceFileName, String mimeType, String title,
			String urlTitle, String description, String changeLog,
			@AnyGroup @InCompany(model = DLFileEntryType.class) long
				fileEntryTypeId,
			Map<String, DDMFormValues> ddmFormValuesMap, File file,
			InputStream inputStream, long size, Date displayDate,
			Date expirationDate, Date reviewDate, ServiceContext serviceContext)
		throws PortalException;

	public DLFileVersion cancelCheckOut(
			@InCompany(model = DLFileEntry.class) long fileEntryId)
		throws PortalException;

	public void checkInFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			DLVersionNumberIncrease dlVersionNumberIncrease, String changeLog,
			ServiceContext serviceContext)
		throws PortalException;

	public void checkInFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String lockUuid, ServiceContext serviceContext)
		throws PortalException;

	public DLFileEntry checkOutFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			ServiceContext serviceContext)
		throws PortalException;

	public DLFileEntry checkOutFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String owner, long expirationTime, ServiceContext serviceContext)
		throws PortalException;

	public DLFileEntry copyFileEntry(
			@InCompany(model = Group.class) long groupId, long repositoryId,
			long sourceFileEntryId, long targetFolderId,
			ServiceContext serviceContext)
		throws PortalException;

	public void deleteFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId)
		throws PortalException;

	public void deleteFileEntry(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long folderId, String title)
		throws PortalException;

	public void deleteFileEntryByExternalReferenceCode(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	public void deleteFileVersion(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String version)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry fetchFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry fetchFileEntry(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long folderId, String title)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry fetchFileEntryByExternalReferenceCode(
			@InCompany(model = Group.class) long groupId,
			String externalReferenceCode)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry fetchFileEntryByImageId(long imageId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public InputStream getFileAsStream(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String version)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public InputStream getFileAsStream(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String version, boolean incrementCounter)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getFileEntries(
			@InCompany(model = Group.class) long groupId, double score,
			int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getFileEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = DLFolder.class) long folderId, int status,
			int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getFileEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = DLFolder.class) long folderId, int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getFileEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = DLFolder.class) long folderId,
			@CheckedByMethod long fileEntryTypeId, int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getFileEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = DLFolder.class) long folderId, String[] mimeTypes,
			int status, int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getFileEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = DLFolder.class) long folderId, String[] mimeTypes,
			int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFileEntriesCount(
			@InCompany(model = Group.class) long groupId, double score)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFileEntriesCount(
		@GroupScope @InCompany(model = Group.class) long groupId,
		@InGroup(model = DLFolder.class) long folderId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFileEntriesCount(
		@GroupScope @InCompany(model = Group.class) long groupId,
		@InGroup(model = DLFolder.class) long folderId, int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFileEntriesCount(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, @CheckedByMethod long fileEntryTypeId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFileEntriesCount(
		@GroupScope @InCompany(model = Group.class) long groupId,
		@InGroup(model = DLFolder.class) long folderId, String[] mimeTypes);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFileEntriesCount(
		@GroupScope @InCompany(model = Group.class) long groupId,
		@InGroup(model = DLFolder.class) long folderId, String[] mimeTypes,
		int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry getFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry getFileEntry(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long folderId, String title)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry getFileEntryByExternalReferenceCode(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry getFileEntryByFileName(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long folderId, String fileName)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public DLFileEntry getFileEntryByUuidAndGroupId(
			String uuid, @InCompany(model = Group.class) long groupId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public Lock getFileEntryLock(
		@InCompany(model = DLFileEntry.class) long fileEntryId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersFileEntriesCount(
		@InCompany(model = Group.class) long groupId, List<Long> folderIds,
		int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getGroupFileEntries(
			@InCompany(model = Group.class) long groupId,
			@InCompany(model = User.class) long userId, long rootFolderId,
			int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getGroupFileEntries(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long userId, long repositoryId, long rootFolderId,
			String[] mimeTypes, int status, int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<DLFileEntry> getGroupFileEntries(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long userId, long rootFolderId, String[] mimeTypes,
			int status, int start, int end,
			OrderByComparator<DLFileEntry> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getGroupFileEntriesCount(
			@InCompany(model = Group.class) long groupId,
			@InCompany(model = User.class) long userId, long rootFolderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getGroupFileEntriesCount(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long userId, long repositoryId, long rootFolderId,
			String[] mimeTypes, int status)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getGroupFileEntriesCount(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long userId, long rootFolderId, String[] mimeTypes,
			int status)
		throws PortalException;

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public boolean hasFileEntryLock(
			@InCompany(model = DLFileEntry.class) long fileEntryId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public boolean isFileEntryCheckedOut(
			@InCompany(model = DLFileEntry.class) long fileEntryId)
		throws PortalException;

	public DLFileEntry moveFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			long newFolderId, ServiceContext serviceContext)
		throws PortalException;

	public Lock refreshFileEntryLock(
			String lockUuid, @InCompany long companyId, long expirationTime)
		throws PortalException;

	public void revertFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String version, ServiceContext serviceContext)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public Hits search(
			@InCompany(model = Group.class) long groupId, long creatorUserId,
			int status, int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public Hits search(
			@GroupScope @InCompany(model = Group.class) long groupId,
			long creatorUserId, @InGroup(model = DLFolder.class) long folderId,
			String[] mimeTypes, int status, int start, int end)
		throws PortalException;

	public DLFileEntry updateFileEntry(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String sourceFileName, String mimeType, String title,
			String urlTitle, String description, String changeLog,
			DLVersionNumberIncrease dlVersionNumberIncrease,
			@InCompany(model = DLFileEntryType.class) long fileEntryTypeId,
			Map<String, DDMFormValues> ddmFormValuesMap, File file,
			InputStream inputStream, long size, Date displayDate,
			Date expirationDate, Date reviewDate, ServiceContext serviceContext)
		throws PortalException;

	public DLFileEntry updateStatus(
			@InCompany(model = User.class) long userId,
			@InCompany(model = DLFileVersion.class) long fileVersionId,
			int status, ServiceContext serviceContext,
			Map<String, Serializable> workflowContext)
		throws PortalException;

	public boolean verifyFileEntryCheckOut(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String lockUuid)
		throws PortalException;

	public boolean verifyFileEntryLock(
			@InCompany(model = DLFileEntry.class) long fileEntryId,
			String lockUuid)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:1777067960