/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osgi.service.tracker.collections.internal;

import com.liferay.osgi.service.tracker.collections.ServiceReferenceServiceTuple;

import java.util.Comparator;

import org.osgi.framework.Constants;
import org.osgi.framework.ServiceReference;

/**
 * @author Carlos Sierra Andrés
 */
public class ServiceReferenceServiceTupleComparator<S>
	implements Comparator<ServiceReferenceServiceTuple<S, ?>> {

	public ServiceReferenceServiceTupleComparator(
		Comparator<ServiceReference<S>> comparator) {

		_comparator = comparator;
	}

	@Override
	public int compare(
		ServiceReferenceServiceTuple<S, ?> serviceReferenceServiceTuple1,
		ServiceReferenceServiceTuple<S, ?> serviceReferenceServiceTuple2) {

		ServiceReference<S> serviceReference1 =
			serviceReferenceServiceTuple1.getServiceReference();
		ServiceReference<S> serviceReference2 =
			serviceReferenceServiceTuple2.getServiceReference();

		int value = _comparator.compare(serviceReference1, serviceReference2);

		if (value == 0) {
			value = Integer.compare(
				_getServiceRanking(serviceReference2),
				_getServiceRanking(serviceReference1));
		}

		if (value == 0) {
			return serviceReference1.compareTo(serviceReference2);
		}

		return value;
	}

	private int _getServiceRanking(ServiceReference<S> serviceReference) {
		if (serviceReference.getProperty(Constants.SERVICE_RANKING) instanceof
				Integer serviceRanking) {

			return serviceRanking;
		}

		return 0;
	}

	private final Comparator<ServiceReference<S>> _comparator;

}