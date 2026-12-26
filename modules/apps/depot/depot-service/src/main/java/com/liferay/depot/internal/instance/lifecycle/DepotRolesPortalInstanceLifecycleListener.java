/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.depot.internal.instance.lifecycle;

import com.liferay.depot.constants.DepotRolesConstants;
import com.liferay.depot.internal.roles.DepotDesignLibraryRolesUtil;
import com.liferay.depot.security.permission.contributor.DepotRolePermissionsContributor;
import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerList;
import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerListFactory;
import com.liferay.portal.instance.lifecycle.BasePortalInstanceLifecycleListener;
import com.liferay.portal.instance.lifecycle.PortalInstanceLifecycleListener;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.service.ResourceLocalService;
import com.liferay.portal.kernel.service.ResourcePermissionLocalService;
import com.liferay.portal.kernel.service.RoleLocalService;
import com.liferay.portal.kernel.service.UserLocalService;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Cristina González
 */
@Component(service = PortalInstanceLifecycleListener.class)
public class DepotRolesPortalInstanceLifecycleListener
	extends BasePortalInstanceLifecycleListener {

	@Override
	public void portalInstanceRegistered(Company company)
		throws PortalException {

		DepotDesignLibraryRolesUtil.setUpRoles(
			DepotRolesConstants.ASSET_LIBRARY_ADMINISTRATOR,
			company.getCompanyId(),
			DepotRolesConstants.ASSET_LIBRARY_CONTENT_REVIEWER, _language,
			DepotRolesConstants.ASSET_LIBRARY_MEMBER, _resourceLocalService,
			_resourcePermissionLocalService, _roleLocalService,
			DepotRolesConstants.DEPOT_ROLE_NAMES, null, _userLocalService);

		if (FeatureFlagManagerUtil.isEnabled(
				company.getCompanyId(), "LPD-57283")) {

			DepotDesignLibraryRolesUtil.setUpDesignLibraryRoles(
				company.getCompanyId(), _language, _resourceLocalService,
				_resourcePermissionLocalService, _roleLocalService,
				_userLocalService);

			DepotDesignLibraryRolesUtil.setUpResourcePermissions(
				company.getCompanyId(), _depotRolePermissionsContributors,
				_resourcePermissionLocalService, _roleLocalService);
		}
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_depotRolePermissionsContributors = ServiceTrackerListFactory.open(
			bundleContext, DepotRolePermissionsContributor.class);
	}

	@Deactivate
	protected void deactivate() {
		_depotRolePermissionsContributors.close();
	}

	private ServiceTrackerList<DepotRolePermissionsContributor>
		_depotRolePermissionsContributors;

	@Reference
	private Language _language;

	@Reference
	private ResourceLocalService _resourceLocalService;

	@Reference
	private ResourcePermissionLocalService _resourcePermissionLocalService;

	@Reference
	private RoleLocalService _roleLocalService;

	@Reference
	private UserLocalService _userLocalService;

}