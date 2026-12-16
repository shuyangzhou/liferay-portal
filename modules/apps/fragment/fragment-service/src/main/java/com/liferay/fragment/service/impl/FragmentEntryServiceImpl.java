/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.service.impl;

import com.liferay.fragment.constants.FragmentActionKeys;
import com.liferay.fragment.constants.FragmentConstants;
import com.liferay.fragment.model.FragmentCollection;
import com.liferay.fragment.model.FragmentEntry;
import com.liferay.fragment.service.base.FragmentEntryServiceBaseImpl;
import com.liferay.fragment.service.persistence.FragmentCollectionPersistence;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.aop.AopService;
import com.liferay.portal.dao.orm.custom.sql.CustomSQL;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.dao.orm.WildcardMode;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.security.permission.resource.PortletResourcePermission;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Jürgen Kappler
 */
@Component(
	property = {
		"json.web.service.context.name=fragment",
		"json.web.service.context.path=FragmentEntry"
	},
	service = AopService.class
)
public class FragmentEntryServiceImpl extends FragmentEntryServiceBaseImpl {

	@Override
	public FragmentEntry addFragmentEntry(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String fragmentEntryKey, String name, String css, String html,
			String js, String configuration, long previewFileEntryId, int type,
			int status, ServiceContext serviceContext)
		throws PortalException {

		// LPS-190674 Maintain method for backwards compatibility with the
		// Fragments Toolkit

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.addFragmentEntry(
			null, getUserId(), groupId, fragmentCollectionId, fragmentEntryKey,
			name, css, html, js, false, configuration, null, previewFileEntryId,
			false, false, type, null, status, serviceContext);
	}

	@Override
	public FragmentEntry addFragmentEntry(
			String externalReferenceCode,
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String fragmentEntryKey, String name, String css, String html,
			String js, boolean cacheable, String configuration, String icon,
			long previewFileEntryId, boolean marketplace, boolean readOnly,
			int type, String typeOptions, int status,
			ServiceContext serviceContext)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.addFragmentEntry(
			externalReferenceCode, getUserId(), groupId, fragmentCollectionId,
			fragmentEntryKey, name, css, html, js, cacheable, configuration,
			icon, previewFileEntryId, marketplace, readOnly, type, typeOptions,
			status, serviceContext);
	}

	@Override
	public FragmentEntry copyFragmentEntry(
			@GroupScope @InCompany(model = Group.class) long groupId,
			long sourceFragmentEntryId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			ServiceContext serviceContext)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.copyFragmentEntry(
			getUserId(), groupId, sourceFragmentEntryId, fragmentCollectionId,
			serviceContext);
	}

	@Override
	public void deleteFragmentEntries(long[] fragmentEntriesIds)
		throws PortalException {

		for (long fragmentEntryId : fragmentEntriesIds) {
			FragmentEntry fragmentEntry =
				fragmentEntryPersistence.findByPrimaryKey(fragmentEntryId);

			_portletResourcePermission.check(
				getPermissionChecker(), fragmentEntry.getGroupId(),
				FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

			fragmentEntryLocalService.deleteFragmentEntry(fragmentEntry);
		}
	}

	@Override
	public FragmentEntry deleteFragmentEntry(
			@InCompany(model = FragmentEntry.class) long fragmentEntryId)
		throws PortalException {

		FragmentEntry fragmentEntry = fragmentEntryPersistence.findByPrimaryKey(
			fragmentEntryId);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.deleteFragmentEntry(fragmentEntryId);
	}

	@Override
	public FragmentEntry deleteFragmentEntry(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.deleteFragmentEntry(
			externalReferenceCode, groupId);
	}

	@Override
	public FragmentEntry fetchDraft(long primaryKey) throws PortalException {
		FragmentEntry draftFragmentEntry = fragmentEntryLocalService.fetchDraft(
			primaryKey);

		if (draftFragmentEntry != null) {
			_portletResourcePermission.check(
				getPermissionChecker(), draftFragmentEntry.getGroupId(),
				FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);
		}

		return draftFragmentEntry;
	}

	@Override
	public FragmentEntry fetchFragmentEntry(
			@InCompany(model = FragmentEntry.class) long fragmentEntryId)
		throws PortalException {

		FragmentEntry fragmentEntry =
			fragmentEntryPersistence.fetchByPrimaryKey(fragmentEntryId);

		if (fragmentEntry != null) {
			_portletResourcePermission.check(
				getPermissionChecker(), fragmentEntry.getGroupId(),
				FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);
		}

		return fragmentEntry;
	}

	@Override
	public FragmentEntry getDraft(long primaryKey) throws PortalException {
		FragmentEntry fragmentEntry = fragmentEntryPersistence.findByPrimaryKey(
			primaryKey);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.getDraft(primaryKey);
	}

	@Override
	public List<Object> getFragmentCompositionsAndFragmentEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int status, int start, int end,
			OrderByComparator<?> orderByComparator)
		throws PortalException {

		return getFragmentCompositionsAndFragmentEntries(
			groupId, fragmentCollectionId, StringPool.BLANK, status, start, end,
			orderByComparator);
	}

	@Override
	public List<Object> getFragmentCompositionsAndFragmentEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String name, int status, int start, int end,
			OrderByComparator<?> orderByComparator)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.
			getFragmentCompositionsAndFragmentEntries(
				groupId, fragmentCollectionId, name, status, start, end,
				orderByComparator);
	}

	@Override
	public int getFragmentCompositionsAndFragmentEntriesCount(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int status)
		throws PortalException {

		return getFragmentCompositionsAndFragmentEntriesCount(
			groupId, fragmentCollectionId, null, status);
	}

	@Override
	public int getFragmentCompositionsAndFragmentEntriesCount(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String name, int status)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.
			getFragmentCompositionsAndFragmentEntriesCount(
				groupId, fragmentCollectionId, name, status);
	}

	@Override
	public List<FragmentEntry> getFragmentEntries(
			@InCompany(model = FragmentCollection.class) long
				fragmentCollectionId)
		throws PortalException {

		FragmentCollection fragmentCollection =
			_fragmentCollectionPersistence.findByPrimaryKey(
				fragmentCollectionId);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentCollection.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.findByFragmentCollectionId(
			fragmentCollectionId);
	}

	@Override
	public List<FragmentEntry> getFragmentEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int start, int end)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.findByG_FCI(
			groupId, fragmentCollectionId, start, end);
	}

	@Override
	public List<FragmentEntry> getFragmentEntries(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int start, int end,
			OrderByComparator<FragmentEntry> orderByComparator)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.findByG_FCI(
			groupId, fragmentCollectionId, start, end, orderByComparator);
	}

	@Override
	public List<FragmentEntry> getFragmentEntriesByName(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String name, int start, int end,
			OrderByComparator<FragmentEntry> orderByComparator)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.findByG_FCI_LikeN(
			groupId, fragmentCollectionId,
			_customSQL.keywords(name, false, WildcardMode.SURROUND)[0], start,
			end, orderByComparator);
	}

	@Override
	public List<FragmentEntry> getFragmentEntriesByNameAndStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String name, int status, int start, int end,
			OrderByComparator<FragmentEntry> orderByComparator)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if (status == WorkflowConstants.STATUS_ANY) {
			return fragmentEntryPersistence.findByG_FCI_LikeN(
				groupId, fragmentCollectionId,
				_customSQL.keywords(name, false, WildcardMode.SURROUND)[0],
				start, end, orderByComparator);
		}

		return fragmentEntryPersistence.findByG_FCI_LikeN_S(
			groupId, fragmentCollectionId,
			_customSQL.keywords(name, false, WildcardMode.SURROUND)[0], status,
			start, end, orderByComparator);
	}

	@Override
	public List<FragmentEntry> getFragmentEntriesByStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int status)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if (status == WorkflowConstants.STATUS_ANY) {
			return fragmentEntryPersistence.findByG_FCI(
				groupId, fragmentCollectionId);
		}

		return fragmentEntryLocalService.getFragmentEntries(
			groupId, fragmentCollectionId, status);
	}

	@Override
	public List<FragmentEntry> getFragmentEntriesByStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int status, int start, int end,
			OrderByComparator<FragmentEntry> orderByComparator)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if (status == WorkflowConstants.STATUS_ANY) {
			return fragmentEntryPersistence.findByG_FCI(
				groupId, fragmentCollectionId, start, end, orderByComparator);
		}

		return fragmentEntryPersistence.findByG_FCI_S(
			groupId, fragmentCollectionId, status, start, end,
			orderByComparator);
	}

	@Override
	public List<FragmentEntry> getFragmentEntriesByType(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int type, int start, int end,
			OrderByComparator<FragmentEntry> orderByComparator)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.findByG_FCI_T(
			groupId, fragmentCollectionId, type, start, end, orderByComparator);
	}

	@Override
	public List<FragmentEntry> getFragmentEntriesByTypeAndStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int type, int status)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.findByG_FCI_T_S(
			groupId, fragmentCollectionId, type, status);
	}

	@Override
	public List<FragmentEntry> getFragmentEntriesByTypeAndStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int type, int status, int start, int end,
			OrderByComparator<FragmentEntry> orderByComparator)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if (status == WorkflowConstants.STATUS_ANY) {
			return fragmentEntryPersistence.findByG_FCI_T(
				groupId, fragmentCollectionId, type, start, end,
				orderByComparator);
		}

		return fragmentEntryPersistence.findByG_FCI_T_S(
			groupId, fragmentCollectionId, type, status, start, end,
			orderByComparator);
	}

	@Override
	public int getFragmentEntriesCount(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.countByG_FCI(
			groupId, fragmentCollectionId);
	}

	@Override
	public int getFragmentEntriesCountByName(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String name)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.countByG_FCI_LikeN(
			groupId, fragmentCollectionId,
			_customSQL.keywords(name, false, WildcardMode.SURROUND)[0]);
	}

	@Override
	public int getFragmentEntriesCountByNameAndStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			String name, int status)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if (status == WorkflowConstants.STATUS_ANY) {
			return fragmentEntryPersistence.countByG_FCI_LikeN(
				groupId, fragmentCollectionId,
				_customSQL.keywords(name, false, WildcardMode.SURROUND)[0]);
		}

		return fragmentEntryPersistence.countByG_FCI_LikeN_S(
			groupId, fragmentCollectionId,
			_customSQL.keywords(name, false, WildcardMode.SURROUND)[0], status);
	}

	@Override
	public int getFragmentEntriesCountByStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int status)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if (status == WorkflowConstants.STATUS_ANY) {
			return fragmentEntryPersistence.countByG_FCI(
				groupId, fragmentCollectionId);
		}

		return fragmentEntryPersistence.countByG_FCI_S(
			groupId, fragmentCollectionId, status);
	}

	@Override
	public int getFragmentEntriesCountByType(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int type)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.countByG_FCI_T(
			groupId, fragmentCollectionId, type);
	}

	@Override
	public int getFragmentEntriesCountByTypeAndStatus(
			@GroupScope @InCompany(model = Group.class) long groupId,
			@InGroup(model = FragmentCollection.class) long
				fragmentCollectionId,
			int type, int status)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if (status == WorkflowConstants.STATUS_ANY) {
			return fragmentEntryPersistence.countByG_FCI_T(
				groupId, fragmentCollectionId, type);
		}

		return fragmentEntryPersistence.countByG_FCI_T_S(
			groupId, fragmentCollectionId, type, status);
	}

	@Override
	public FragmentEntry getFragmentEntryByExternalReferenceCode(
			String externalReferenceCode,
			@InCompany(model = Group.class) long groupId)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryPersistence.findByERC_G_Head(
			externalReferenceCode, groupId, true);
	}

	@Override
	public String[] getTempFileNames(
			@InCompany(model = Group.class) long groupId, String folderName)
		throws PortalException {

		_portletResourcePermission.check(
			getPermissionChecker(), groupId,
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.getTempFileNames(
			getUserId(), groupId, folderName);
	}

	@Override
	public FragmentEntry moveFragmentEntry(
			@InCompany(model = FragmentEntry.class) long fragmentEntryId,
			@InCompany(model = FragmentCollection.class) long
				fragmentCollectionId)
		throws PortalException {

		FragmentEntry fragmentEntry = fragmentEntryPersistence.findByPrimaryKey(
			fragmentEntryId);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		_validateFragmentCollectionId(
			fragmentCollectionId, fragmentEntry.getGroupId());

		return fragmentEntryLocalService.moveFragmentEntry(
			fragmentEntryId, fragmentCollectionId);
	}

	@Override
	public FragmentEntry publishDraft(FragmentEntry draftFragmentEntry)
		throws PortalException {

		_verifyFragmentEntry(draftFragmentEntry);

		return fragmentEntryLocalService.publishDraft(draftFragmentEntry);
	}

	@Override
	public FragmentEntry updateDraft(FragmentEntry draftFragmentEntry)
		throws PortalException {

		_verifyFragmentEntry(draftFragmentEntry);

		return fragmentEntryLocalService.updateDraft(draftFragmentEntry);
	}

	@Override
	public FragmentEntry updateFragmentEntry(FragmentEntry fragmentEntry)
		throws PortalException {

		_verifyFragmentEntry(fragmentEntry);

		return fragmentEntryLocalService.updateFragmentEntry(fragmentEntry);
	}

	@Override
	public FragmentEntry updateFragmentEntry(
			@InCompany(model = FragmentEntry.class) long fragmentEntryId,
			boolean cacheable)
		throws PortalException {

		FragmentEntry fragmentEntry = fragmentEntryPersistence.findByPrimaryKey(
			fragmentEntryId);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.updateFragmentEntry(
			fragmentEntryId, cacheable);
	}

	@Override
	public FragmentEntry updateFragmentEntry(
			@InCompany(model = FragmentEntry.class) long fragmentEntryId,
			long previewFileEntryId)
		throws PortalException {

		FragmentEntry fragmentEntry = fragmentEntryPersistence.findByPrimaryKey(
			fragmentEntryId);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.updateFragmentEntry(
			fragmentEntryId, previewFileEntryId);
	}

	@Override
	public FragmentEntry updateFragmentEntry(
			@InCompany(model = FragmentEntry.class) long fragmentEntryId,
			@InCompany(model = FragmentCollection.class) long
				fragmentCollectionId,
			String name, String css, String html, String js, boolean cacheable,
			String configuration, String icon, long previewFileEntryId,
			boolean readOnly, String typeOptions, int status)
		throws PortalException {

		FragmentEntry fragmentEntry = fragmentEntryPersistence.findByPrimaryKey(
			fragmentEntryId);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		_validateFragmentCollectionId(
			fragmentCollectionId, fragmentEntry.getGroupId());

		return fragmentEntryLocalService.updateFragmentEntry(
			getUserId(), fragmentEntryId, fragmentCollectionId, name, css, html,
			js, cacheable, configuration, icon, previewFileEntryId, readOnly,
			typeOptions, status);
	}

	@Override
	public FragmentEntry updateFragmentEntry(
			@InCompany(model = FragmentEntry.class) long fragmentEntryId,
			String name)
		throws PortalException {

		FragmentEntry fragmentEntry = fragmentEntryPersistence.findByPrimaryKey(
			fragmentEntryId);

		_portletResourcePermission.check(
			getPermissionChecker(), fragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		return fragmentEntryLocalService.updateFragmentEntry(
			fragmentEntryId, name);
	}

	private void _validateFragmentCollectionId(
			long fragmentCollectionId, long groupId)
		throws PortalException {

		FragmentCollection fragmentCollection =
			_fragmentCollectionPersistence.findByPrimaryKey(
				fragmentCollectionId);

		if (fragmentCollection.getGroupId() != groupId) {
			throw new IllegalArgumentException(
				StringBundler.concat(
					"Fragment collection ", fragmentCollectionId,
					" does not belong to group ", groupId));
		}
	}

	private void _verifyFragmentEntry(FragmentEntry fragmentEntry)
		throws PortalException {

		FragmentEntry persistedFragmentEntry =
			fragmentEntryPersistence.findByPrimaryKey(
				fragmentEntry.getFragmentEntryId());

		_portletResourcePermission.check(
			getPermissionChecker(), persistedFragmentEntry.getGroupId(),
			FragmentActionKeys.MANAGE_FRAGMENT_ENTRIES);

		if ((fragmentEntry.getCompanyId() !=
				persistedFragmentEntry.getCompanyId()) ||
			(fragmentEntry.getGroupId() !=
				persistedFragmentEntry.getGroupId()) ||
			(fragmentEntry.getHeadId() != persistedFragmentEntry.getHeadId()) ||
			(fragmentEntry.getUserId() != persistedFragmentEntry.getUserId())) {

			throw new IllegalArgumentException(
				StringBundler.concat(
					"Fragment entry ", fragmentEntry.getFragmentEntryId(),
					" does not match the persisted fragment entry"));
		}

		_validateFragmentCollectionId(
			fragmentEntry.getFragmentCollectionId(),
			persistedFragmentEntry.getGroupId());
	}

	@Reference
	private CustomSQL _customSQL;

	@Reference
	private FragmentCollectionPersistence _fragmentCollectionPersistence;

	@Reference(
		target = "(resource.name=" + FragmentConstants.RESOURCE_NAME + ")"
	)
	private PortletResourcePermission _portletResourcePermission;

}