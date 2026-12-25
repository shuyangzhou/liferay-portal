/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.http.servlet.internal.servlet;

import com.liferay.petra.reflect.ReflectionUtil;
import com.liferay.portal.osgi.web.http.servlet.internal.Match;
import com.liferay.portal.osgi.web.http.servlet.internal.context.LiferayContextController;
import com.liferay.portal.osgi.web.http.servlet.internal.context.LiferayDispatchTargets;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.EndpointRegistration;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.EventListeners;
import com.liferay.portal.osgi.web.http.servlet.internal.registration.FilterRegistration;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequestEvent;
import jakarta.servlet.ServletRequestListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import java.util.Collections;
import java.util.List;

import org.osgi.service.http.context.ServletContextHelper;

/**
 * @author Dante Wang
 */
public class ResponseStateHandler {

	public ResponseStateHandler(
		HttpServletRequest httpServletRequest,
		HttpServletResponse httpServletResponse,
		LiferayDispatchTargets liferayDispatchTargets) {

		_httpServletRequest = httpServletRequest;
		_httpServletResponse = httpServletResponse;
		_liferayDispatchTargets = liferayDispatchTargets;
	}

	public void processRequest() throws IOException, ServletException {
		LiferayContextController liferayContextController =
			_liferayDispatchTargets.getContextController();

		EventListeners eventListeners =
			liferayContextController.getEventListeners();

		List<ServletRequestListener> servletRequestListeners =
			eventListeners.get(ServletRequestListener.class);

		EndpointRegistration<?> endpointRegistration =
			_liferayDispatchTargets.getServletRegistration();

		endpointRegistration.addReference();

		List<FilterRegistration> matchingFilterRegistrations =
			_liferayDispatchTargets.getMatchingFilterRegistrations();

		for (FilterRegistration filterRegistration :
				matchingFilterRegistrations) {

			filterRegistration.addReference();
		}

		ServletRequestEvent servletRequestEvent = null;

		try {
			if ((_liferayDispatchTargets.getDispatcherType() ==
					DispatcherType.REQUEST) &&
				!servletRequestListeners.isEmpty()) {

				servletRequestEvent = new ServletRequestEvent(
					endpointRegistration.getServletContext(),
					_httpServletRequest);

				for (ServletRequestListener servletRequestListener :
						servletRequestListeners) {

					servletRequestListener.requestInitialized(
						servletRequestEvent);
				}
			}

			ServletContextHelper servletContextHelper =
				endpointRegistration.getServletContextHelper();

			if (servletContextHelper.handleSecurity(
					_httpServletRequest, _httpServletResponse)) {

				if (matchingFilterRegistrations.isEmpty()) {
					endpointRegistration.service(
						_httpServletRequest, _httpServletResponse);
				}
				else {
					Collections.sort(matchingFilterRegistrations);

					FilterChain filterChain = new FilterChainImpl(
						_liferayDispatchTargets.getDispatcherType(),
						endpointRegistration, matchingFilterRegistrations);

					filterChain.doFilter(
						_httpServletRequest, _httpServletResponse);
				}
			}
		}
		catch (Exception exception) {
			_exception = exception;

			if (_liferayDispatchTargets.getDispatcherType() !=
					DispatcherType.REQUEST) {

				ReflectionUtil.throwException(exception);
			}
		}
		finally {
			endpointRegistration.removeReference();

			for (FilterRegistration filterRegistration :
					matchingFilterRegistrations) {

				filterRegistration.removeReference();
			}

			if (_liferayDispatchTargets.getDispatcherType() ==
					DispatcherType.REQUEST) {

				_handleErrors();

				for (ServletRequestListener servletRequestListener :
						servletRequestListeners) {

					servletRequestListener.requestDestroyed(
						servletRequestEvent);
				}
			}
		}
	}

	private void _dispatchError(
			LiferayDispatchTargets errorLiferayDispatchTargets,
			HttpServletResponse httpServletResponse, String message, int status)
		throws IOException, ServletException {

		LiferayHttpServletRequestWrapper liferayHttpServletRequestWrapper =
			LiferayHttpServletRequestWrapper.find(_httpServletRequest);

		try {
			errorLiferayDispatchTargets.setDispatcherType(DispatcherType.ERROR);

			liferayHttpServletRequestWrapper.push(errorLiferayDispatchTargets);

			HttpServletRequest httpServletRequest =
				new HttpServletRequestWrapper(_httpServletRequest) {

					@Override
					public Object getAttribute(String attributeName) {
						if ((_exception != null) &&
							attributeName.equals(
								RequestDispatcher.ERROR_EXCEPTION)) {

							return _exception;
						}

						if ((_exception != null) &&
							attributeName.equals(
								RequestDispatcher.ERROR_EXCEPTION_TYPE)) {

							Class<? extends Exception> clazz =
								_exception.getClass();

							return clazz.getName();
						}

						if (attributeName.equals(
								RequestDispatcher.ERROR_MESSAGE)) {

							return message;
						}

						if (attributeName.equals(
								RequestDispatcher.ERROR_REQUEST_URI)) {

							return _httpServletRequest.getRequestURI();
						}

						if (attributeName.equals(
								RequestDispatcher.ERROR_SERVLET_NAME)) {

							EndpointRegistration<?> endpointRegistration =
								_liferayDispatchTargets.
									getServletRegistration();

							return endpointRegistration.getName();
						}

						if (attributeName.equals(
								RequestDispatcher.ERROR_STATUS_CODE)) {

							return status;
						}

						return super.getAttribute(attributeName);
					}

					@Override
					public DispatcherType getDispatcherType() {
						return DispatcherType.ERROR;
					}

				};

			ResponseStateHandler responseStateHandler =
				new ResponseStateHandler(
					httpServletRequest,
					new LiferayHttpServletResponseWrapper(httpServletResponse),
					errorLiferayDispatchTargets);

			responseStateHandler.processRequest();
		}
		finally {
			liferayHttpServletRequestWrapper.pop();
		}
	}

	private void _handleErrors() throws IOException, ServletException {
		LiferayHttpServletResponseWrapper liferayHttpServletResponseWrapper =
			LiferayHttpServletResponseWrapper.find(_httpServletResponse);

		if (liferayHttpServletResponseWrapper == null) {
			throw new IllegalStateException(
				"Unable to get LiferayHttpServletResponseWrapper");
		}

		if (_exception != null) {
			_handleException(
				(HttpServletResponse)
					liferayHttpServletResponseWrapper.getResponse());
		}
		else {
			_handleResponseCode(liferayHttpServletResponseWrapper);
		}
	}

	private void _handleException(HttpServletResponse httpServletResponse)
		throws IOException, ServletException {

		if (httpServletResponse.isCommitted()) {
			ReflectionUtil.throwException(_exception);
		}

		Class<? extends Exception> clazz = _exception.getClass();

		LiferayContextController liferayContextController =
			_liferayDispatchTargets.getContextController();

		LiferayDispatchTargets errorLiferayDispatchTargets =
			liferayContextController.getDispatchTargets(
				clazz.getName(), null, null, null, null, null, Match.EXACT);

		if (errorLiferayDispatchTargets == null) {
			ReflectionUtil.throwException(_exception);
		}

		_dispatchError(
			errorLiferayDispatchTargets, httpServletResponse,
			_exception.getMessage(), 500);

		httpServletResponse.setStatus(500);
	}

	private void _handleResponseCode(
			LiferayHttpServletResponseWrapper liferayHttpServletResponseWrapper)
		throws IOException, ServletException {

		int status = liferayHttpServletResponseWrapper.getInternalStatus();

		if (status < 400) {
			return;
		}

		HttpServletResponse httpServletResponse =
			(HttpServletResponse)
				liferayHttpServletResponseWrapper.getResponse();

		if (httpServletResponse.isCommitted()) {
			return;
		}

		LiferayContextController liferayContextController =
			_liferayDispatchTargets.getContextController();

		LiferayDispatchTargets errorLiferayDispatchTargets =
			liferayContextController.getDispatchTargets(
				String.valueOf(status), null, null, null, null, null,
				Match.EXACT);

		if (errorLiferayDispatchTargets == null) {
			httpServletResponse.sendError(
				status, liferayHttpServletResponseWrapper.getMessage());

			return;
		}

		httpServletResponse.setStatus(status);

		_dispatchError(
			errorLiferayDispatchTargets, httpServletResponse,
			liferayHttpServletResponseWrapper.getMessage(), status);
	}

	private Exception _exception;
	private final HttpServletRequest _httpServletRequest;
	private final HttpServletResponse _httpServletResponse;
	private final LiferayDispatchTargets _liferayDispatchTargets;

}