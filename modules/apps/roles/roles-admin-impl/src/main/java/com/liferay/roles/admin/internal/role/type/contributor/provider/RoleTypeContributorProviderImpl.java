/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.roles.admin.internal.role.type.contributor.provider;

import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.roles.admin.role.type.contributor.RoleTypeContributor;
import com.liferay.roles.admin.role.type.contributor.provider.RoleTypeContributorProvider;

import java.util.List;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

/**
 * @author Drew Brokke
 */
@Component(service = RoleTypeContributorProvider.class)
public class RoleTypeContributorProviderImpl
	implements RoleTypeContributorProvider {

	@Override
	public RoleTypeContributor getRoleTypeContributor(int type) {
		return _serviceTrackerMap.getService(type);
	}

	@Override
	public List<RoleTypeContributor> getRoleTypeContributors() {
		return ListUtil.fromCollection(_serviceTrackerMap.values());
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
			bundleContext, RoleTypeContributor.class, null,
			(serviceReference, emitter) -> {
				Object roleType = serviceReference.getProperty("role.type");

				if (roleType instanceof Integer) {
					emitter.emit((Integer)roleType);

					return;
				}

				try {
					RoleTypeContributor roleTypeContributor =
						bundleContext.getService(serviceReference);

					emitter.emit(roleTypeContributor.getType());

					if (_log.isWarnEnabled()) {
						Class<?> clazz = roleTypeContributor.getClass();

						_log.warn(
							StringBundler.concat(
								"Add the service property ",
								"\"role.type:Integer=",
								roleTypeContributor.getType(),
								"\" to role type contributor ",
								clazz.getName()));
					}
				}
				finally {
					bundleContext.ungetService(serviceReference);
				}
			});
	}

	@Deactivate
	protected void deactivate() {
		_serviceTrackerMap.close();
	}

	private static final Log _log = LogFactoryUtil.getLog(
		RoleTypeContributorProviderImpl.class);

	private ServiceTrackerMap<Integer, RoleTypeContributor> _serviceTrackerMap;

}