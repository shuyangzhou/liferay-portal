/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.web.internal.render.list.entry;

import com.liferay.commerce.product.content.render.list.entry.CPContentListEntryRenderer;
import com.liferay.commerce.product.content.render.list.entry.CPContentListEntryRendererRegistry;
import com.liferay.commerce.product.content.web.internal.render.util.comparator.CPContentListEntryRendererServiceWrapperOrderComparator;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory.ServiceWrapper;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

/**
 * @author Alessio Antonio Rendina
 */
@Component(service = CPContentListEntryRendererRegistry.class)
public class CPContentListEntryRendererRegistryImpl
	implements CPContentListEntryRendererRegistry {

	@Override
	public CPContentListEntryRenderer getCPContentListEntryRenderer(
		String key, String portletName, String cpType) {

		if (Validator.isNull(key) || Validator.isNull(portletName)) {
			return null;
		}

		ServiceWrapper<CPContentListEntryRenderer>
			cpContentListEntryRendererServiceWrapper =
				_serviceTrackerMap.getService(key);

		if (cpContentListEntryRendererServiceWrapper == null) {
			if (_log.isDebugEnabled()) {
				_log.debug(
					"No CPContentListEntryRenderer registered with key " + key);
			}

			return null;
		}

		if (_isMatch(
				cpType, portletName,
				cpContentListEntryRendererServiceWrapper.getProperties())) {

			return cpContentListEntryRendererServiceWrapper.getService();
		}

		return null;
	}

	@Override
	public List<CPContentListEntryRenderer> getCPContentListEntryRenderers(
		String portletName, String cpType) {

		if (Validator.isNull(portletName)) {
			return Collections.emptyList();
		}

		List<ServiceWrapper<CPContentListEntryRenderer>>
			cpContentListEntryRendererServiceWrappers = ListUtil.fromCollection(
				_serviceTrackerMap.values());

		Collections.sort(
			cpContentListEntryRendererServiceWrappers,
			_cpContentListEntryRendererServiceWrapperOrderComparator);

		return Collections.unmodifiableList(
			TransformUtil.transform(
				cpContentListEntryRendererServiceWrappers,
				cpContentListEntryRendererServiceWrapper -> {
					if (_isMatch(
							cpType, portletName,
							cpContentListEntryRendererServiceWrapper.
								getProperties())) {

						return cpContentListEntryRendererServiceWrapper.
							getService();
					}

					return null;
				}));
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
			bundleContext, CPContentListEntryRenderer.class,
			"commerce.product.content.list.entry.renderer.key",
			ServiceTrackerCustomizerFactory.
				<CPContentListEntryRenderer>serviceWrapper(bundleContext));
	}

	@Deactivate
	protected void deactivate() {
		_serviceTrackerMap.close();
	}

	private boolean _isMatch(
		String cpType, String portletName, Map<String, Object> properties) {

		Object portletNameObject = properties.get(
			"commerce.product.content.list.entry.renderer.portlet.name");

		if (portletNameObject instanceof String[]) {
			String[] portletNames = GetterUtil.getStringValues(
				portletNameObject);

			if (!ArrayUtil.contains(portletNames, portletName)) {
				return false;
			}
		}
		else if ((portletNameObject instanceof String) &&
				 !portletName.equals(GetterUtil.getString(portletNameObject))) {

			return false;
		}

		Object typeObject = properties.get(
			"commerce.product.content.list.entry.renderer.type");

		if (typeObject == null) {
			return true;
		}
		else if (typeObject instanceof String[]) {
			String[] types = GetterUtil.getStringValues(typeObject);

			if ((cpType != null) && ArrayUtil.contains(types, cpType)) {
				return true;
			}
		}
		else if ((typeObject instanceof String) &&
				 Objects.equals(cpType, GetterUtil.getString(typeObject))) {

			return true;
		}

		return false;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		CPContentListEntryRendererRegistryImpl.class);

	private final Comparator<ServiceWrapper<CPContentListEntryRenderer>>
		_cpContentListEntryRendererServiceWrapperOrderComparator =
			new CPContentListEntryRendererServiceWrapperOrderComparator();
	private ServiceTrackerMap
		<String, ServiceWrapper<CPContentListEntryRenderer>> _serviceTrackerMap;

}