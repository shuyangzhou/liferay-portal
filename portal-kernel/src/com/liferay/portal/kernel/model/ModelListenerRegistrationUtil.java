/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.model;

import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.bean.ClassLoaderBeanHandler;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.util.HashMapDictionaryBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import java.util.Dictionary;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Peter Fellwock
 */
public class ModelListenerRegistrationUtil {

	public static <T> ModelListener<T>[] getModelListeners(Class<T> clazz) {
		List<ModelListener<?>> modelListeners = _modelListeners.getService(
			clazz.getName());

		if (modelListeners == null) {
			return new ModelListener[0];
		}

		return modelListeners.toArray(new ModelListener[0]);
	}

	public static <T extends ModelListener<?>> ServiceRegistration<T> register(
		BundleContext bundleContext, T modelListener,
		Dictionary<String, ?> properties) {

		return bundleContext.registerService(
			(Class<T>)(Class<?>)ModelListener.class, modelListener,
			HashMapDictionaryBuilder.<String, Object>putAll(
				properties
			).put(
				"model.class.name",
				() -> {
					Class<?> modelClass = _getModelClass(modelListener);

					if (modelClass == null) {
						return null;
					}

					return modelClass.getName();
				}
			).build());
	}

	public static void register(ModelListener<?> modelListener) {
		Class<?> clazz = modelListener.getClass();

		_serviceRegistrations.put(
			clazz.getName(), register(_bundleContext, modelListener, null));
	}

	public static void unregister(ModelListener<?> modelListener) {
		Class<?> clazz = modelListener.getClass();

		ServiceRegistration<?> serviceRegistration =
			_serviceRegistrations.remove(clazz.getName());

		if (serviceRegistration != null) {
			serviceRegistration.unregister();
		}
	}

	private static int _compare(
		ServiceReference<ModelListener<?>> serviceReference1,
		ServiceReference<ModelListener<?>> serviceReference2) {

		String name1 = _getName(serviceReference1);
		String name2 = _getName(serviceReference2);

		if (name1 != null) {
			if (name2 == null) {
				return -1;
			}

			return name1.compareTo(name2);
		}

		if (name2 != null) {
			return 1;
		}

		return Long.compare(
			(Long)serviceReference1.getProperty(Constants.SERVICE_BUNDLEID),
			(Long)serviceReference2.getProperty(Constants.SERVICE_BUNDLEID));
	}

	private static Class<?> _getGenericSuperType(Class<?> clazz) {
		try {
			ParameterizedType parameterizedType =
				(ParameterizedType)clazz.getGenericSuperclass();

			Type[] types = parameterizedType.getActualTypeArguments();

			if (types.length > 0) {
				return (Class<?>)types[0];
			}
		}
		catch (Throwable throwable) {
		}

		return null;
	}

	private static Class<?> _getModelClass(ModelListener<?> modelListener) {
		Class<?> clazz = modelListener.getModelClass();

		if (clazz != null) {
			return clazz;
		}

		clazz = _getModelListenerClass(modelListener);

		return _getGenericSuperType(clazz);
	}

	private static Class<?> _getModelClass(
		ServiceReference<ModelListener<?>> serviceReference) {

		String componentName = (String)serviceReference.getProperty(
			"component.name");

		if (componentName != null) {
			try {
				Bundle bundle = serviceReference.getBundle();

				Class<?> clazz = bundle.loadClass(componentName);

				Method method = clazz.getMethod("getModelClass");

				if (method.getDeclaringClass() == BaseModelListener.class) {
					Class<?> modelClass = _getGenericSuperType(clazz);

					if (modelClass != null) {
						return modelClass;
					}
				}
			}
			catch (Exception exception) {
			}
		}

		ModelListener<?> modelListener = _bundleContext.getService(
			serviceReference);

		if (modelListener == null) {
			return null;
		}

		try {
			Class<?> modelClass = _getModelClass(modelListener);

			if (_log.isWarnEnabled()) {
				Class<?> clazz = _getModelListenerClass(modelListener);

				if (modelClass == null) {
					_log.warn(
						"Unable to determine the model class of model " +
							"listener " + clazz.getName());
				}
				else {
					_log.warn(
						StringBundler.concat(
							"Add the service property model.class.name=",
							modelClass.getName(), " to model listener ",
							clazz.getName()));
				}
			}

			return modelClass;
		}
		finally {
			_bundleContext.ungetService(serviceReference);
		}
	}

	private static Class<?> _getModelListenerClass(
		ModelListener<?> modelListener) {

		Class<?> clazz = modelListener.getClass();

		if (ProxyUtil.isProxyClass(clazz)) {
			InvocationHandler invocationHandler =
				ProxyUtil.getInvocationHandler(modelListener);

			if (invocationHandler instanceof ClassLoaderBeanHandler) {
				ClassLoaderBeanHandler classLoaderBeanHandler =
					(ClassLoaderBeanHandler)invocationHandler;

				Object bean = classLoaderBeanHandler.getBean();

				clazz = bean.getClass();
			}
		}

		return clazz;
	}

	private static String _getName(ServiceReference<?> serviceReference) {
		String name = (String)serviceReference.getProperty("component.name");

		if (name != null) {
			return name;
		}

		return (String)serviceReference.getProperty("bean.id");
	}

	private static final Log _log = LogFactoryUtil.getLog(
		ModelListenerRegistrationUtil.class);

	private static final BundleContext _bundleContext =
		SystemBundleUtil.getBundleContext();
	private static final ServiceTrackerMap<String, List<ModelListener<?>>>
		_modelListeners;
	private static final Map<String, ServiceRegistration<?>>
		_serviceRegistrations = new ConcurrentHashMap<>();

	static {
		_modelListeners = ServiceTrackerMapFactory.openMultiValueMap(
			_bundleContext, ModelListener.class, null,
			(serviceReference, emitter) -> {
				String modelClassName = (String)serviceReference.getProperty(
					"model.class.name");

				if (modelClassName != null) {
					emitter.emit(modelClassName);

					return;
				}

				Class<?> modelClass = _getModelClass(serviceReference);

				if (modelClass != null) {
					emitter.emit(modelClass.getName());
				}
			},
			ServiceTrackerCustomizerFactory.lazyService(_bundleContext),
			ModelListenerRegistrationUtil::_compare);
	}

}