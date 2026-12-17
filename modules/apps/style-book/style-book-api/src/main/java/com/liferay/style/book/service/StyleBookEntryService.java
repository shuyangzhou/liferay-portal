/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.style.book.service;

import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.style.book.model.StyleBookEntry;

import java.util.List;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for StyleBookEntry. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Brian Wing Shun Chan
 * @see StyleBookEntryServiceUtil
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
public interface StyleBookEntryService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.style.book.service.impl.StyleBookEntryServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the style book entry remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link StyleBookEntryServiceUtil} if injection and service tracking are not available.
	 */
	public StyleBookEntry addStyleBookEntry(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId,
			boolean defaultStyleBookEntry, String frontendTokenDefinition,
			String frontendTokensValues, String name, String styleBookEntryKey,
			String themeId, ServiceContext serviceContext)
		throws PortalException;

	public StyleBookEntry addStyleBookEntry(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId, String name,
			String styleBookEntryKey, String themeId,
			ServiceContext serviceContext)
		throws PortalException;

	public StyleBookEntry addStyleBookEntry(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId,
			String frontendTokenDefinition, String frontendTokensValues,
			String name, String styleBookEntryKey, String themeId,
			ServiceContext serviceContext)
		throws PortalException;

	public StyleBookEntry copyStyleBookEntry(
			@InCompany(model = Group.class) long groupId,
			long sourceStyleBookEntryId, ServiceContext serviceContext)
		throws PortalException;

	public StyleBookEntry deleteStyleBookEntry(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId)
		throws PortalException;

	public StyleBookEntry deleteStyleBookEntry(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	public StyleBookEntry deleteStyleBookEntry(StyleBookEntry styleBookEntry)
		throws PortalException;

	public StyleBookEntry discardDraftStyleBookEntry(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public StyleBookEntry fetchStyleBookEntryByExternalReferenceCode(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<StyleBookEntry> getStyleBookEntries(
			@InCompany(model = Group.class) long groupId, int start, int end,
			OrderByComparator<StyleBookEntry> orderByComparator)
		throws PrincipalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<StyleBookEntry> getStyleBookEntries(
			@InCompany(model = Group.class) long groupId, String name,
			int start, int end,
			OrderByComparator<StyleBookEntry> orderByComparator)
		throws PrincipalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getStyleBookEntriesCount(
			@InCompany(model = Group.class) long groupId)
		throws PrincipalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public int getStyleBookEntriesCount(
			@InCompany(model = Group.class) long groupId, String name)
		throws PrincipalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public StyleBookEntry getStyleBookEntry(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public StyleBookEntry getStyleBookEntryByExternalReferenceCode(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId)
		throws PortalException;

	public StyleBookEntry publishDraft(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId)
		throws PortalException;

	public StyleBookEntry updateDefaultStyleBookEntry(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId,
			boolean defaultStyleBookEntry)
		throws PortalException;

	public StyleBookEntry updateFrontendTokenDefinition(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId,
			String frontendTokenDefinition, ServiceContext serviceContext)
		throws PortalException;

	public StyleBookEntry updateFrontendTokenDefinition(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId,
			String cssVariableMappingValue, String defaultValue,
			String editorType, String frontendTokenCategoryLabel,
			String frontendTokenCategoryName, String frontendTokenDescription,
			String frontendTokenLabel, String frontendTokenName,
			String frontendTokenSetDescription, String frontendTokenSetLabel,
			String frontendTokenSetName, String frontendTokenType,
			ServiceContext serviceContext)
		throws PortalException;

	public StyleBookEntry updateFrontendTokensValues(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId,
			String frontendTokensValues)
		throws PortalException;

	public StyleBookEntry updateName(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId,
			String name)
		throws PortalException;

	public StyleBookEntry updatePreviewFileEntryId(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId,
			long previewFileEntryId, ServiceContext serviceContext)
		throws PortalException;

	public StyleBookEntry updateStyleBookEntry(
			@InCompany(model = StyleBookEntry.class) long styleBookEntryId,
			boolean defaultStyleBookEntry, String frontendTokenDefinition,
			String frontendTokensValues, String name, String styleBookEntryKey,
			long previewFileEntryId, String themeId,
			ServiceContext serviceContext)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:-1784153892