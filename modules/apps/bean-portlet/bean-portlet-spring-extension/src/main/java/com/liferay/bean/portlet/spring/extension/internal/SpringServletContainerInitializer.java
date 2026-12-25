/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bean.portlet.spring.extension.internal;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import jakarta.servlet.ServletContainerInitializer;
import jakarta.servlet.ServletContext;

import java.net.URL;

import java.util.Set;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;

import org.springframework.web.context.ConfigurableWebApplicationContext;
import org.springframework.web.context.ContextLoaderListener;

/**
 * @author Neil Griffin
 */
public class SpringServletContainerInitializer
	implements ServletContainerInitializer {

	@Override
	public void onStartup(
		Set<Class<?>> scannedClasses, ServletContext servletContext) {

		try {
			ContextLoaderListener contextLoaderListener =
				new ContextLoaderListener();

			servletContext.addListener(contextLoaderListener);

			String contextConfigLocation = servletContext.getInitParameter(
				"contextConfigLocation");

			if (contextConfigLocation == null) {
				contextConfigLocation = _CONTEXT_CONFIG_CLASSPATH_LOCATION;

				BundleContext bundleContext =
					(BundleContext)servletContext.getAttribute(
						"osgi-bundlecontext");

				Bundle bundle = bundleContext.getBundle();

				URL applicationContextDescriptorURL = bundle.getEntry(
					_APP_CONTEXT_DESCRIPTOR);

				if (applicationContextDescriptorURL == null) {
					applicationContextDescriptorURL = bundle.getEntry(
						_PORTLET_APP_CONTEXT_DESCRIPTOR);

					if (applicationContextDescriptorURL == null) {
						if (_log.isWarnEnabled()) {
							_log.warn(
								StringBundler.concat(
									"Neither ", _APP_CONTEXT_DESCRIPTOR, " or ",
									_PORTLET_APP_CONTEXT_DESCRIPTOR,
									" were found"));
						}
					}
					else {
						contextConfigLocation = contextConfigLocation.concat(
							" ");
						contextConfigLocation = contextConfigLocation.concat(
							_PORTLET_APP_CONTEXT_DESCRIPTOR);
					}
				}
				else {
					contextConfigLocation = contextConfigLocation.concat(" ");
					contextConfigLocation = contextConfigLocation.concat(
						_APP_CONTEXT_DESCRIPTOR);
				}

				servletContext.setInitParameter(
					"contextConfigLocation", contextConfigLocation);
			}
			else if (!contextConfigLocation.contains(
						_CONTEXT_CONFIG_CLASSPATH_LOCATION)) {

				String configLocation =
					_CONTEXT_CONFIG_CLASSPATH_LOCATION + " " +
						contextConfigLocation;

				contextLoaderListener.setContextInitializers(
					applicationContext -> {
						ConfigurableWebApplicationContext
							configurableWebApplicationContext =
								(ConfigurableWebApplicationContext)
									applicationContext;

						configurableWebApplicationContext.setConfigLocation(
							configLocation);
					});
			}
		}
		catch (NoClassDefFoundError noClassDefFoundError) {
			_log.error(noClassDefFoundError);
		}

		servletContext.addListener(SpringHttpSessionListener.class);
		servletContext.addListener(SpringServletContextListener.class);
	}

	private static final String _APP_CONTEXT_DESCRIPTOR =
		"/WEB-INF/applicationContext.xml";

	private static final String _CONTEXT_CONFIG_CLASSPATH_LOCATION =
		"classpath:/META-INF/springBeanPortletContext.xml";

	private static final String _PORTLET_APP_CONTEXT_DESCRIPTOR =
		"/WEB-INF/spring-context/portlet-application-context.xml";

	private static final Log _log = LogFactoryUtil.getLog(
		SpringServletContainerInitializer.class);

}