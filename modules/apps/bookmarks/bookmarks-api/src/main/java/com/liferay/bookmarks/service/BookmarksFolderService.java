/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bookmarks.service;

import com.liferay.bookmarks.model.BookmarksFolder;
import com.liferay.portal.kernel.aop.CheckedByMethod;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;

import java.util.List;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for BookmarksFolder. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Brian Wing Shun Chan
 * @see BookmarksFolderServiceUtil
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
public interface BookmarksFolderService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.bookmarks.service.impl.BookmarksFolderServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the bookmarks folder remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link BookmarksFolderServiceUtil} if injection and service tracking are not available.
	 */
	public BookmarksFolder addFolder(
			long parentFolderId, String name, String description,
			ServiceContext serviceContext)
		throws PortalException;

	public void deleteFolder(
			@InCompany(model = BookmarksFolder.class) long folderId)
		throws PortalException;

	public void deleteFolder(
			@InCompany(model = BookmarksFolder.class) long folderId,
			boolean includeTrashedEntries)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public BookmarksFolder getFolder(
			@InCompany(model = BookmarksFolder.class) long folderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Long> getFolderIds(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = BookmarksFolder.class) long folderId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<BookmarksFolder> getFolders(
		@InCompany(model = Group.class) long groupId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<BookmarksFolder> getFolders(
		@InCompany(model = Group.class) long groupId, long parentFolderId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<BookmarksFolder> getFolders(
		@InCompany(model = Group.class) long groupId, long parentFolderId,
		int start, int end);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<BookmarksFolder> getFolders(
		@InCompany(model = Group.class) long groupId, long parentFolderId,
		int status, int start, int end);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndEntries(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndEntries(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, int status);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<Object> getFoldersAndEntries(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, int status, int start, int end);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndEntriesCount(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId);

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getFoldersAndEntriesCount(
		@InCompany(model = Group.class) long groupId,
		@CheckedByMethod long folderId, int status);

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

	public void mergeFolders(
			@InCompany(model = BookmarksFolder.class) long folderId,
			long parentFolderId)
		throws PortalException;

	public BookmarksFolder moveFolder(
			@InCompany(model = BookmarksFolder.class) long folderId,
			long parentFolderId)
		throws PortalException;

	public BookmarksFolder moveFolderFromTrash(
			@InCompany(model = BookmarksFolder.class) long folderId,
			long parentFolderId)
		throws PortalException;

	public BookmarksFolder moveFolderToTrash(
			@InCompany(model = BookmarksFolder.class) long folderId)
		throws PortalException;

	public void restoreFolderFromTrash(
			@InCompany(model = BookmarksFolder.class) long folderId)
		throws PortalException;

	public void subscribeFolder(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = BookmarksFolder.class) long folderId)
		throws PortalException;

	public void unsubscribeFolder(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = BookmarksFolder.class) long folderId)
		throws PortalException;

	public BookmarksFolder updateFolder(
			@InCompany(model = BookmarksFolder.class) long folderId,
			long parentFolderId, String name, String description,
			ServiceContext serviceContext)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:-1524191562