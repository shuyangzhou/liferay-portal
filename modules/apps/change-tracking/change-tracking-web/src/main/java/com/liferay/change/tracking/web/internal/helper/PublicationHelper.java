/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.web.internal.helper;

import com.liferay.change.tracking.configuration.CTCollectionEmailConfiguration;
import com.liferay.change.tracking.constants.CTPortletKeys;
import com.liferay.change.tracking.constants.PublicationRoleConstants;
import com.liferay.change.tracking.model.CTCollection;
import com.liferay.change.tracking.on.demand.user.ticket.generator.CTOnDemandUserTicketGenerator;
import com.liferay.change.tracking.service.CTCollectionLocalService;
import com.liferay.change.tracking.web.internal.util.PublicationsRegularRolesUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.model.ResourceConstants;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.Ticket;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.UserGroupRole;
import com.liferay.portal.kernel.model.UserNotificationDeliveryConstants;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.notifications.NotificationEvent;
import com.liferay.portal.kernel.notifications.UserNotificationDefinition;
import com.liferay.portal.kernel.notifications.UserNotificationManagerUtil;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.service.UserGroupRoleLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.service.UserNotificationEventLocalService;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.Localization;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.SubscriptionSender;
import com.liferay.portal.kernel.util.Validator;

import jakarta.portlet.PortletRequest;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Pei-Jung Lan
 */
@Component(service = PublicationHelper.class)
public class PublicationHelper {

	public void addCollaborators(
			CTCollection ctCollection, long[] publicationsUserRoleUserIds,
			int[] roleValues, long[] userIds)
		throws PortalException {

		Group group = getOrAddGroup(ctCollection);

		Company company = _companyLocalService.getCompany(
			ctCollection.getCompanyId());

		Group controlPanelGroup = _groupLocalService.getGroup(
			company.getCompanyId(), GroupConstants.CONTROL_PANEL);

		String portalURL = company.getPortalURL(controlPanelGroup.getGroupId());

		String portletNamespace = _portal.getPortletNamespace(
			CTPortletKeys.PUBLICATIONS);

		String reviewChangesURL = _portal.getControlPanelFullURL(
			controlPanelGroup.getGroupId(), CTPortletKeys.PUBLICATIONS,
			HashMapBuilder.put(
				portletNamespace.concat("ctCollectionId"),
				new String[] {String.valueOf(ctCollection.getCtCollectionId())}
			).put(
				portletNamespace.concat("mvcRenderCommandName"),
				new String[] {"/change_tracking/view_changes"}
			).build());

		User senderUser = _userLocalService.getUser(ctCollection.getUserId());

		updateCollaborators(
			ctCollection.getCompanyId(), ctCollection.getCtCollectionId(),
			group, portalURL, publicationsUserRoleUserIds, reviewChangesURL,
			roleValues, senderUser, userIds);
	}

	public Group getOrAddGroup(CTCollection ctCollection)
		throws PortalException {

		Group group = _groupLocalService.fetchGroup(
			ctCollection.getCompanyId(),
			_portal.getClassNameId(CTCollection.class),
			ctCollection.getCtCollectionId());

		if (group != null) {
			return group;
		}

		return _groupLocalService.addGroup(
			StringPool.BLANK, ctCollection.getUserId(),
			GroupConstants.DEFAULT_PARENT_GROUP_ID,
			CTCollection.class.getName(), ctCollection.getCtCollectionId(),
			GroupConstants.DEFAULT_LIVE_GROUP_ID,
			HashMapBuilder.put(
				LocaleUtil.getDefault(), ctCollection.getName()
			).build(),
			null, GroupConstants.TYPE_SITE_PRIVATE, null, false,
			GroupConstants.DEFAULT_MEMBERSHIP_RESTRICTION, null, false, false,
			true, null);
	}

	public String getShareURL(
			long ctCollectionId, PortletRequest portletRequest)
		throws PortalException {

		Ticket ticket = _ctOnDemandUserTicketGenerator.generate(ctCollectionId);

		if (ticket == null) {
			return StringPool.BLANK;
		}

		StringBundler sb = new StringBundler(4);

		sb.append(_portal.getPortalURL(portletRequest));
		sb.append(Portal.PATH_MODULE);
		sb.append("/change_tracking/review_changes?ticketKey=");
		sb.append(ticket.getKey());

		return sb.toString();
	}

	public void updateCollaborators(
			long companyId, long ctCollectionId, Group group, String portalURL,
			long[] publicationsUserRoleUserIds, String reviewChangesURL,
			int[] roleValues, User senderUser, long[] userIds)
		throws PortalException {

		if (publicationsUserRoleUserIds.length > 0) {
			Role publicationsUserRole = _roleLocalService.getRole(
				companyId, RoleConstants.PUBLICATIONS_USER);

			_userLocalService.addRoleUsers(
				publicationsUserRole.getRoleId(), publicationsUserRoleUserIds);
		}

		for (int i = 0; i < userIds.length; i++) {
			User user = _userLocalService.fetchUser(userIds[i]);

			if (user == null) {
				continue;
			}

			List<UserGroupRole> userGroupRoles =
				_userGroupRoleLocalService.getUserGroupRoles(
					user.getUserId(), group.getGroupId());

			if (roleValues[i] < 0) {
				for (UserGroupRole userGroupRole : userGroupRoles) {
					_userGroupRoleLocalService.deleteUserGroupRole(
						userGroupRole);
				}

				continue;
			}

			boolean addUserGroupRole = true;
			Role role = _getOrAddPublicationRole(companyId, roleValues[i]);

			for (UserGroupRole userGroupRole : userGroupRoles) {
				if (userGroupRole.getRoleId() == role.getRoleId()) {
					addUserGroupRole = false;
				}
				else {
					_userGroupRoleLocalService.deleteUserGroupRole(
						userGroupRole);
				}
			}

			if (addUserGroupRole) {
				_userGroupRoleLocalService.addUserGroupRole(
					user.getUserId(), group.getGroupId(), role.getRoleId());
			}

			if (!userGroupRoles.isEmpty()) {
				continue;
			}

			_sendNotificationEvent(
				ctCollectionId, user.getUserId(), roleValues[i], senderUser);

			_sendEmail(
				companyId, ctCollectionId, portalURL, user.getUserId(),
				reviewChangesURL, senderUser,
				ServiceContextThreadLocal.getServiceContext());
		}
	}

	private Role _getOrAddPublicationRole(long companyId, int roleValue)
		throws PortalException {

		String name = PublicationRoleConstants.getRoleName(roleValue);

		Role role = _roleLocalService.fetchRole(companyId, name);

		if (role != null) {
			return role;
		}

		role = _roleLocalService.addRole(
			null, _userLocalService.getGuestUserId(companyId), null, 0, name,
			null, null, RoleConstants.TYPE_PUBLICATIONS, null, null);

		for (String actionId :
				PublicationsRegularRolesUtil.getModelResourceActions(
					roleValue)) {

			_resourcePermissionLocalService.addResourcePermission(
				companyId, CTCollection.class.getName(),
				ResourceConstants.SCOPE_GROUP_TEMPLATE,
				String.valueOf(GroupConstants.DEFAULT_PARENT_GROUP_ID),
				role.getRoleId(), actionId);
		}

		return role;
	}

	private void _sendEmail(
			long companyId, long ctCollectionId, String portalURL,
			long receiverUserId, String reviewChangesURL, User senderUser,
			ServiceContext serviceContext)
		throws PortalException {

		if (!UserNotificationManagerUtil.isDeliver(
				receiverUserId, CTPortletKeys.PUBLICATIONS, 0,
				UserNotificationDefinition.NOTIFICATION_TYPE_ADD_ENTRY,
				UserNotificationDeliveryConstants.TYPE_EMAIL)) {

			return;
		}

		CTCollectionEmailConfiguration ctCollectionEmailConfiguration =
			_configurationProvider.getCompanyConfiguration(
				CTCollectionEmailConfiguration.class, companyId);

		String fromName = ctCollectionEmailConfiguration.emailFromName();

		if (Validator.isNull(fromName)) {
			fromName = senderUser.getFullName();
		}

		String fromAddress = ctCollectionEmailConfiguration.emailFromAddress();

		if (Validator.isNull(fromAddress)) {
			fromAddress = senderUser.getEmailAddress();
		}

		User receiverUser = _userLocalService.getUser(receiverUserId);

		String toAddress = receiverUser.getEmailAddress();
		String toName = receiverUser.getFullName();

		CTCollection ctCollection = _ctCollectionLocalService.getCTCollection(
			ctCollectionId);

		SubscriptionSender subscriptionSender = new SubscriptionSender();

		subscriptionSender.setContextAttribute(
			"[$PORTAL_PUBLICATION_REVIEW_CHANGES_URL$]", reviewChangesURL,
			false);
		subscriptionSender.setContextAttributes(
			"[$FROM_ADDRESS$]", fromAddress, "[$FROM_NAME$]", fromName,
			"[$PORTAL_URL$]", portalURL, "[$PUBLICATION_NAME$]",
			ctCollection.getName(), "[$TO_NAME$]", toName);
		subscriptionSender.setFrom(fromAddress, fromName);
		subscriptionSender.setHtmlFormat(true);
		subscriptionSender.setLocalizedBodyMap(
			_localization.getMap(
				ctCollectionEmailConfiguration.invitationEmailBody()));
		subscriptionSender.setLocalizedSubjectMap(
			_localization.getMap(
				ctCollectionEmailConfiguration.invitationEmailSubject()));
		subscriptionSender.setMailId("ctCollectionId", ctCollectionId);
		subscriptionSender.setNotificationType(
			UserNotificationDefinition.NOTIFICATION_TYPE_ADD_ENTRY);
		subscriptionSender.setServiceContext(serviceContext);

		subscriptionSender.addRuntimeSubscribers(toAddress, toName);

		subscriptionSender.flushNotificationsAsync();
	}

	private void _sendNotificationEvent(
			long ctCollectionId, long receiverUserId, int roleValue,
			User senderUser)
		throws PortalException {

		if (!UserNotificationManagerUtil.isDeliver(
				receiverUserId, CTPortletKeys.PUBLICATIONS, 0,
				UserNotificationDefinition.NOTIFICATION_TYPE_ADD_ENTRY,
				UserNotificationDeliveryConstants.TYPE_WEBSITE)) {

			return;
		}

		NotificationEvent notificationEvent = new NotificationEvent(
			System.currentTimeMillis(), CTPortletKeys.PUBLICATIONS,
			JSONUtil.put(
				"classPK", ctCollectionId
			).put(
				"notificationType",
				UserNotificationDefinition.NOTIFICATION_TYPE_ADD_ENTRY
			).put(
				"roleValue", roleValue
			).put(
				"userId", senderUser.getUserId()
			).put(
				"userName", senderUser.getFullName()
			));

		notificationEvent.setDeliveryType(
			UserNotificationDeliveryConstants.TYPE_WEBSITE);

		_userNotificationEventLocalService.addUserNotificationEvent(
			receiverUserId, notificationEvent);
	}

	@Reference
	private CompanyLocalService _companyLocalService;

	@Reference
	private ConfigurationProvider _configurationProvider;

	@Reference
	private CTCollectionLocalService _ctCollectionLocalService;

	@Reference
	private CTOnDemandUserTicketGenerator _ctOnDemandUserTicketGenerator;

	@Reference
	private GroupLocalService _groupLocalService;

	@Reference
	private Localization _localization;

	@Reference
	private Portal _portal;

	@Reference
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Reference
	private RoleLocalService _roleLocalService;

	@Reference
	private UserGroupRoleLocalService _userGroupRoleLocalService;

	@Reference
	private UserLocalService _userLocalService;

	@Reference
	private UserNotificationEventLocalService
		_userNotificationEventLocalService;

}