/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.wab.extender.internal.registration;

import com.liferay.portal.kernel.util.ArrayUtil;

import jakarta.servlet.ServletContextListener;

import java.util.Comparator;

import org.osgi.framework.Constants;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Juan González
 */
public class ListenerServiceRegistrationComparator
	implements Comparator<ServiceRegistration<?>> {

	@Override
	public int compare(
		ServiceRegistration<?> serviceRegistration1,
		ServiceRegistration<?> serviceRegistration2) {

		if (_isServletContextListener(serviceRegistration1) &&
			!_isServletContextListener(serviceRegistration2)) {

			return 1;
		}

		return -1;
	}

	private boolean _isServletContextListener(
		ServiceRegistration<?> serviceRegistration) {

		ServiceReference<?> serviceReference =
			serviceRegistration.getReference();

		return ArrayUtil.contains(
			(String[])serviceReference.getProperty(Constants.OBJECTCLASS),
			ServletContextListener.class.getName());
	}

}