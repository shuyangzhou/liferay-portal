/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.users.admin.web.internal.portlet.action;

import com.liferay.osgi.service.tracker.collections.ActivationScope;
import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerList;
import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerListFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.users.admin.constants.UsersAdminManagementToolbarKeys;
import com.liferay.users.admin.constants.UsersAdminPortletKeys;
import com.liferay.users.admin.management.toolbar.FilterContributor;
import com.liferay.users.admin.management.toolbar.ServiceAccountCreationMenuContributor;
import com.liferay.users.admin.user.action.contributor.UserActionContributor;
import com.liferay.users.admin.web.internal.constants.UsersAdminWebKeys;

import jakarta.portlet.RenderRequest;
import jakarta.portlet.RenderResponse;

import java.util.List;
import java.util.Objects;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Pei-Jung Lan
 */
@Component(
	property = {
		"jakarta.portlet.name=" + UsersAdminPortletKeys.MY_ORGANIZATIONS,
		"jakarta.portlet.name=" + UsersAdminPortletKeys.SERVICE_ACCOUNTS,
		"jakarta.portlet.name=" + UsersAdminPortletKeys.USERS_ADMIN,
		"mvc.command.name=/", "mvc.command.name=/users_admin/view"
	},
	service = MVCRenderCommand.class
)
public class ViewMVCRenderCommand implements MVCRenderCommand {

	@Override
	public String render(
		RenderRequest renderRequest, RenderResponse renderResponse) {

		renderRequest.setAttribute(
			UsersAdminWebKeys.MANAGEMENT_TOOLBAR_FILTER_CONTRIBUTORS,
			_getFilterContributors(_getManagementToolbarKey(renderRequest)));
		renderRequest.setAttribute(
			UsersAdminWebKeys.SERVICE_ACCOUNT_CREATION_MENU_CONTRIBUTORS,
			_serviceAccountCreationMenuContributorServiceTrackerList.toArray(
				new ServiceAccountCreationMenuContributor[0]));
		renderRequest.setAttribute(
			UsersAdminWebKeys.USER_ACTION_CONTRIBUTORS,
			_userActionContributorServiceTrackerList.toArray(
				new UserActionContributor[0]));

		return "/view.jsp";
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_serviceAccountCreationMenuContributorServiceTrackerList =
			_activationScope.add(
				ServiceTrackerListFactory.open(
					bundleContext,
					ServiceAccountCreationMenuContributor.class));
		_serviceTrackerMap = _activationScope.add(
			ServiceTrackerMapFactory.openMultiValueMap(
				bundleContext, FilterContributor.class,
				"filter.contributor.key"));
		_userActionContributorServiceTrackerList = _activationScope.add(
			ServiceTrackerListFactory.open(
				bundleContext, UserActionContributor.class));
	}

	@Deactivate
	protected void deactivate() {
		_activationScope.close();
	}

	private FilterContributor[] _getFilterContributors(String id) {
		List<FilterContributor> filterContributors =
			_serviceTrackerMap.getService(id);

		if (filterContributors == null) {
			if (_log.isDebugEnabled()) {
				_log.debug("No filter contributors were found for ID " + id);
			}

			return new FilterContributor[0];
		}

		return filterContributors.toArray(new FilterContributor[0]);
	}

	private String _getManagementToolbarKey(RenderRequest renderRequest) {
		if (Objects.equals(
				_portal.getPortletId(renderRequest),
				UsersAdminPortletKeys.SERVICE_ACCOUNTS)) {

			return UsersAdminManagementToolbarKeys.VIEW_SERVICE_ACCOUNTS;
		}

		return UsersAdminManagementToolbarKeys.VIEW_FLAT_USERS;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		ViewMVCRenderCommand.class);

	private final ActivationScope _activationScope = new ActivationScope();

	@Reference
	private Portal _portal;

	private ServiceTrackerList<ServiceAccountCreationMenuContributor>
		_serviceAccountCreationMenuContributorServiceTrackerList;
	private ServiceTrackerMap<String, List<FilterContributor>>
		_serviceTrackerMap;
	private ServiceTrackerList<UserActionContributor>
		_userActionContributorServiceTrackerList;

}