/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.lang.HashUtil;
import com.liferay.petra.reflect.ReflectionUtil;
import com.liferay.portal.kernel.aop.SkipAop;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.spring.transaction.TransactionExecutor;

import java.lang.reflect.Constructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.PropertyValues;
import org.springframework.beans.factory.config.SmartInstantiationAwareBeanPostProcessor;

/**
 * @author Shuyang Zhou
 */
public class ServiceBeanAutoProxyCreator
	implements SmartInstantiationAwareBeanPostProcessor {

	public ServiceBeanAutoProxyCreator(
		ClassLoader classLoader, TransactionExecutor transactionExecutor) {

		_classLoader = classLoader;
		_transactionExecutor = transactionExecutor;
	}

	public void destroy() {
		for (AopInvocationHandler aopInvocationHandler :
				_aopInvocationHandlers) {

			AopCacheManager.destroy(aopInvocationHandler);
		}
	}

	@Override
	public Constructor<?>[] determineCandidateConstructors(
		Class<?> beanClass, String beanName) {

		return null;
	}

	@Override
	public Object getEarlyBeanReference(Object bean, String beanName) {
		Class<?> beanClass = bean.getClass();

		if (!_isServiceBean(beanClass, beanName)) {
			return bean;
		}

		_earlyProxyReferences.add(new CacheKey(beanClass, beanName));

		return _createProxy(bean);
	}

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) {
		Class<?> beanClass = bean.getClass();

		if (!_isServiceBean(beanClass, beanName) ||
			_earlyProxyReferences.contains(new CacheKey(beanClass, beanName))) {

			return bean;
		}

		return _createProxy(bean);
	}

	@Override
	public boolean postProcessAfterInstantiation(Object bean, String beanName) {
		return true;
	}

	@Override
	public Object postProcessBeforeInitialization(
		Object bean, String beanName) {

		return bean;
	}

	@Override
	public Object postProcessBeforeInstantiation(
		Class<?> beanClass, String beanName) {

		return null;
	}

	@Override
	public PropertyValues postProcessProperties(
		PropertyValues propertyValues, Object bean, String beanName) {

		return propertyValues;
	}

	@Override
	public Class<?> predictBeanType(Class<?> beanClass, String beanName) {
		return null;
	}

	private Object _createProxy(Object bean) {
		AopInvocationHandler aopInvocationHandler = AopCacheManager.create(
			bean, _transactionExecutor);

		_aopInvocationHandlers.add(aopInvocationHandler);

		return ProxyUtil.newProxyInstance(
			_classLoader, ReflectionUtil.getInterfaces(bean),
			aopInvocationHandler);
	}

	private boolean _isServiceBean(Class<?> beanClass, String beanName) {
		if (beanName.endsWith("Service") &&
			(beanClass.getAnnotation(SkipAop.class) == null)) {

			return true;
		}

		return false;
	}

	private final List<AopInvocationHandler> _aopInvocationHandlers =
		new ArrayList<>();
	private final ClassLoader _classLoader;
	private final Set<CacheKey> _earlyProxyReferences =
		Collections.newSetFromMap(new ConcurrentHashMap<>());
	private final TransactionExecutor _transactionExecutor;

	private static class CacheKey {

		@Override
		public boolean equals(Object object) {
			CacheKey cacheKey = (CacheKey)object;

			if (_clazz.equals(cacheKey._clazz) &&
				Objects.equals(_beanName, cacheKey._beanName)) {

				return true;
			}

			return false;
		}

		@Override
		public int hashCode() {
			int hash = HashUtil.hash(0, _clazz);

			return HashUtil.hash(hash, _beanName);
		}

		private CacheKey(Class<?> clazz, String beanName) {
			_clazz = clazz;
			_beanName = beanName;
		}

		private final String _beanName;
		private final Class<?> _clazz;

	}

}