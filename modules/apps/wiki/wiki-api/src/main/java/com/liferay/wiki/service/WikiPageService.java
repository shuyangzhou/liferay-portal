/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.service;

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
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;
import com.liferay.portal.kernel.util.ObjectValuePair;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.wiki.model.WikiNode;
import com.liferay.wiki.model.WikiPage;
import com.liferay.wiki.model.WikiPageResource;

import java.io.File;
import java.io.InputStream;

import java.util.List;
import java.util.Locale;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for WikiPage. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Brian Wing Shun Chan
 * @see WikiPageServiceUtil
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
public interface WikiPageService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.wiki.service.impl.WikiPageServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the wiki page remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link WikiPageServiceUtil} if injection and service tracking are not available.
	 */
	public WikiPage addPage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String content, String summary, boolean minorEdit,
			ServiceContext serviceContext)
		throws PortalException;

	/**
	 * @deprecated As of Cavanaugh (7.4.x), replaced by {@link #addPage(String,
	 long, String, String, String, boolean, String, String,
	 String, ServiceContext)}
	 */
	@Deprecated
	public WikiPage addPage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String content, String summary, boolean minorEdit, String format,
			String parentTitle, String redirectTitle,
			ServiceContext serviceContext)
		throws PortalException;

	public WikiPage addPage(
			String externalReferenceCode,
			@InCompany(model = WikiNode.class) long nodeId, String title,
			double version, String content, String summary, boolean minorEdit,
			String format, boolean head, String parentTitle,
			String redirectTitle, ServiceContext serviceContext)
		throws PortalException;

	public WikiPage addPage(
			String externalReferenceCode,
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String content, String summary, boolean minorEdit, String format,
			String parentTitle, String redirectTitle,
			ServiceContext serviceContext)
		throws PortalException;

	public FileEntry addPageAttachment(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String fileName, File file, String mimeType)
		throws PortalException;

	public FileEntry addPageAttachment(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String fileName, InputStream inputStream, String mimeType)
		throws PortalException;

	public List<FileEntry> addPageAttachments(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			List<ObjectValuePair<String, InputStream>> inputStreamOVPs)
		throws PortalException;

	public FileEntry addTempFileEntry(
			@InCompany(model = WikiNode.class) long nodeId, String folderName,
			String fileName, InputStream inputStream, String mimeType)
		throws PortalException;

	public void changeParent(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String newParentTitle, ServiceContext serviceContext)
		throws PortalException;

	public void copyPageAttachments(
			long templateNodeId, String templateTitle,
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	public void deletePage(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	public void deletePageAttachment(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String fileName)
		throws PortalException;

	public void deletePageAttachments(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	public void deleteTempFileEntry(
			@InCompany(model = WikiNode.class) long nodeId, String folderName,
			String fileName)
		throws PortalException;

	public void deleteTrashPageAttachments(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	public void discardDraft(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			double version)
		throws PortalException;

	/**
	 * Returns the latest wiki page matching the group and the external
	 * reference code
	 *
	 * @param groupId the primary key of the group
	 * @param externalReferenceCode the wiki page's external reference code
	 * @return the latest matching wiki page, or <code>null</code> if no
	 matching wiki page could be found
	 */
	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage fetchLatestPageByExternalReferenceCode(
			@InCompany(model = Group.class) long groupId,
			String externalReferenceCode)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage fetchPage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			double version)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<WikiPage> getChildren(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = WikiNode.class) long nodeId, boolean head,
			String parentTitle)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getDraftPage(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	/**
	 * Returns the latest wiki page matching the group and the external
	 * reference code
	 *
	 * @param groupId the primary key of the group
	 * @param externalReferenceCode the wiki page's external reference code
	 * @return the latest matching wiki page
	 * @throws PortalException if a portal exception occurred
	 */
	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getLatestPageByExternalReferenceCode(
			@InCompany(model = Group.class) long groupId,
			String externalReferenceCode)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<WikiPage> getNodePages(
			@InCompany(model = WikiNode.class) long nodeId, int max)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public String getNodePagesRSS(
			@InCompany(model = WikiNode.class) long nodeId, int max,
			String type, double version, String displayStyle, String feedURL,
			String entryURL, String attachmentURLPrefix)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<WikiPage> getOrphans(WikiNode node) throws PortalException;

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getPage(
			@InCompany(model = WikiPageResource.class) long pageId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getPage(
			@InCompany(model = Group.class) long groupId,
			@CheckedByMethod long nodeId, String title)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getPage(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getPage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			Boolean head)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getPage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			double version)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public WikiPage getPageByPageId(
			@InCompany(model = WikiPage.class) long pageId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<WikiPage> getPages(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = WikiNode.class) long nodeId, boolean head,
			int status, int start, int end,
			OrderByComparator<WikiPage> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<WikiPage> getPages(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = WikiNode.class) long nodeId, boolean head,
			@InCompany(model = User.class) long userId, boolean includeOwner,
			int status, int start, int end,
			OrderByComparator<WikiPage> orderByComparator)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<WikiPage> getPages(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@CheckedByMethod long userId,
			@InGroup(model = WikiNode.class) long nodeId, int status, int start,
			int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getPagesCount(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = WikiNode.class) long nodeId, boolean head)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getPagesCount(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = WikiNode.class) long nodeId, boolean head,
			@InCompany(model = User.class) long userId, boolean includeOwner,
			int status)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getPagesCount(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@CheckedByMethod long userId,
			@InGroup(model = WikiNode.class) long nodeId, int status)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public String getPagesRSS(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			int max, String type, double version, String displayStyle,
			String feedURL, String entryURL, String attachmentURLPrefix,
			Locale locale)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<WikiPage> getRecentChanges(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = WikiNode.class) long nodeId, int start, int end)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getRecentChangesCount(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = WikiNode.class) long nodeId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public String[] getTempFileNames(
			@InCompany(model = WikiNode.class) long nodeId, String folderName)
		throws PortalException;

	public FileEntry movePageAttachmentToTrash(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String fileName)
		throws PortalException;

	public WikiPage movePageToTrash(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	public WikiPage movePageToTrash(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			double version)
		throws PortalException;

	public void renamePage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String newTitle, ServiceContext serviceContext)
		throws PortalException;

	public void restorePageAttachmentFromTrash(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			String fileName)
		throws PortalException;

	public void restorePageFromTrash(
			@InCompany(model = WikiPageResource.class) long resourcePrimKey)
		throws PortalException;

	public WikiPage revertPage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			double version, ServiceContext serviceContext)
		throws PortalException;

	public void subscribePage(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	public void unsubscribePage(
			@InCompany(model = WikiNode.class) long nodeId, String title)
		throws PortalException;

	public WikiPage updatePage(
			@InCompany(model = WikiNode.class) long nodeId, String title,
			double version, String content, String summary, boolean minorEdit,
			String format, String parentTitle, String redirectTitle,
			ServiceContext serviceContext)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:35249426