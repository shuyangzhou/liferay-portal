/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.internal.util;

import com.liferay.batch.engine.BatchEngineTaskItemDelegate;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.vulcan.batch.engine.VulcanBatchEngineTaskItemDelegate;
import com.liferay.portal.vulcan.batch.engine.VulcanBatchEngineTaskItemDelegateAdaptorFactory;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;

/**
 * @author Matija Petanjek
 */
public class BatchEngineTaskItemDelegateUtil {

	public static Class<?> getItemClass(
		BatchEngineTaskItemDelegate<?> batchEngineTaskItemDelegate) {

		Class<?> itemClass = batchEngineTaskItemDelegate.getItemClass();

		if (itemClass != null) {
			return itemClass;
		}

		Class<?> batchEngineTaskItemDelegateClass =
			batchEngineTaskItemDelegate.getClass();

		itemClass = _getItemClassFromGenericInterfaces(
			batchEngineTaskItemDelegateClass.getGenericInterfaces());

		if (itemClass == null) {
			itemClass = _getItemClassFromGenericSuperclass(
				batchEngineTaskItemDelegateClass.getGenericSuperclass());
		}

		if (itemClass == null) {
			throw new IllegalStateException(
				BatchEngineTaskItemDelegate.class.getName() +
					" is not implemented");
		}

		return itemClass;
	}

	public static String getItemClassName(
		BundleContext bundleContext, ServiceReference<?> serviceReference,
		VulcanBatchEngineTaskItemDelegateAdaptorFactory
			vulcanBatchEngineTaskItemDelegateAdaptorFactory) {

		String itemClassName = (String)serviceReference.getProperty(
			"batch.engine.task.item.delegate.class.name");

		if (itemClassName != null) {
			return itemClassName;
		}

		itemClassName = (String)serviceReference.getProperty(
			"batch.engine.entity.class.name");

		if (itemClassName != null) {
			return itemClassName;
		}

		try {
			Object service = bundleContext.getService(serviceReference);

			Class<?> itemClass = getItemClass(
				toBatchEngineTaskItemDelegate(
					service, vulcanBatchEngineTaskItemDelegateAdaptorFactory));

			if (_log.isWarnEnabled()) {
				Class<?> clazz = service.getClass();

				_log.warn(
					StringBundler.concat(
						"Add the service property ",
						"batch.engine.entity.class.name=", itemClass.getName(),
						" to batch engine task item delegate ",
						clazz.getName()));
			}

			return itemClass.getName();
		}
		finally {
			bundleContext.ungetService(serviceReference);
		}
	}

	public static BatchEngineTaskItemDelegate<?> toBatchEngineTaskItemDelegate(
		Object service,
		VulcanBatchEngineTaskItemDelegateAdaptorFactory
			vulcanBatchEngineTaskItemDelegateAdaptorFactory) {

		if (service instanceof BatchEngineTaskItemDelegate) {
			return (BatchEngineTaskItemDelegate<?>)service;
		}

		if (service instanceof VulcanBatchEngineTaskItemDelegate) {
			return vulcanBatchEngineTaskItemDelegateAdaptorFactory.create(
				(VulcanBatchEngineTaskItemDelegate<?>)service);
		}

		throw new IllegalArgumentException("Unknown service :" + service);
	}

	@SuppressWarnings("unchecked")
	private static Class<?> _getItemClass(ParameterizedType parameterizedType) {
		Type[] genericTypes = parameterizedType.getActualTypeArguments();

		return (Class<BatchEngineTaskItemDelegate<Object>>)genericTypes[0];
	}

	private static Class<?> _getItemClassFromGenericInterfaces(
		Type[] genericInterfaceTypes) {

		for (Type genericInterfaceType : genericInterfaceTypes) {
			if (genericInterfaceType instanceof ParameterizedType) {
				ParameterizedType parameterizedType =
					(ParameterizedType)genericInterfaceType;

				if (parameterizedType.getRawType() !=
						BatchEngineTaskItemDelegate.class) {

					continue;
				}

				return _getItemClass(parameterizedType);
			}
		}

		return null;
	}

	private static Class<?> _getItemClassFromGenericSuperclass(
		Type genericSuperclassType) {

		if (genericSuperclassType == null) {
			return null;
		}

		return _getItemClass((ParameterizedType)genericSuperclassType);
	}

	private static final Log _log = LogFactoryUtil.getLog(
		BatchEngineTaskItemDelegateUtil.class);

}