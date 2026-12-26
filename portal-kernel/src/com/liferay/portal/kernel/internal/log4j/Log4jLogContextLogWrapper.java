/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.internal.log4j;

import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerList;
import com.liferay.osgi.service.tracker.collections.list.ServiceTrackerListFactory;
import com.liferay.petra.concurrent.DCLSingleton;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogContext;
import com.liferay.portal.kernel.log.LogWrapper;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.ThreadContext;

/**
 * @author Tina Tian
 */
public class Log4jLogContextLogWrapper extends LogWrapper {

	public Log4jLogContextLogWrapper(Log log, String name) {
		super(log);

		_name = name;

		setLogWrapperClassName(Log4jLogContextLogWrapper.class.getName());
	}

	@Override
	public void debug(Object message) {
		_log(isDebugEnabled(), () -> super.debug(message));
	}

	@Override
	public void debug(Object message, Throwable throwable) {
		_log(isDebugEnabled(), () -> super.debug(message, throwable));
	}

	@Override
	public void debug(Throwable throwable) {
		_log(isDebugEnabled(), () -> super.debug(throwable));
	}

	@Override
	public void error(Object message) {
		_log(isErrorEnabled(), () -> super.error(message));
	}

	@Override
	public void error(Object message, Throwable throwable) {
		_log(isErrorEnabled(), () -> super.error(message, throwable));
	}

	@Override
	public void error(Throwable throwable) {
		_log(isErrorEnabled(), () -> super.error(throwable));
	}

	@Override
	public void fatal(Object message) {
		_log(isFatalEnabled(), () -> super.fatal(message));
	}

	@Override
	public void fatal(Object message, Throwable throwable) {
		_log(isFatalEnabled(), () -> super.fatal(message, throwable));
	}

	@Override
	public void fatal(Throwable throwable) {
		_log(isFatalEnabled(), () -> super.fatal(throwable));
	}

	@Override
	public void info(Object message) {
		_log(isInfoEnabled(), () -> super.info(message));
	}

	@Override
	public void info(Object message, Throwable throwable) {
		_log(isInfoEnabled(), () -> super.info(message, throwable));
	}

	@Override
	public void info(Throwable throwable) {
		_log(isInfoEnabled(), () -> super.info(throwable));
	}

	@Override
	public void trace(Object message) {
		_log(isTraceEnabled(), () -> super.trace(message));
	}

	@Override
	public void trace(Object message, Throwable throwable) {
		_log(isTraceEnabled(), () -> super.trace(message, throwable));
	}

	@Override
	public void trace(Throwable throwable) {
		_log(isTraceEnabled(), () -> super.trace(throwable));
	}

	@Override
	public void warn(Object message) {
		_log(isWarnEnabled(), () -> super.warn(message));
	}

	@Override
	public void warn(Object message, Throwable throwable) {
		_log(isWarnEnabled(), () -> super.warn(message, throwable));
	}

	@Override
	public void warn(Throwable throwable) {
		_log(isWarnEnabled(), () -> super.warn(throwable));
	}

	private static ServiceTrackerList<LogContext> _createServiceTrackerList() {
		try {
			return ServiceTrackerListFactory.open(
				SystemBundleUtil.getBundleContext(), LogContext.class);
		}
		catch (Throwable throwable) {
			return null;
		}
	}

	private Map<String, String> _getContext() {
		Map<String, String> context = new HashMap<>();

		ServiceTrackerList<LogContext> serviceTrackerList =
			_serviceTrackerListDCLSingleton.getSingleton(
				Log4jLogContextLogWrapper::_createServiceTrackerList);

		if (serviceTrackerList == null) {
			return context;
		}

		for (LogContext logContext : serviceTrackerList) {
			Map<String, String> logContextContext = logContext.getContext(
				_name);

			for (Map.Entry<String, String> entry :
					logContextContext.entrySet()) {

				String key = entry.getKey();

				String logContextName = logContext.getName();

				if (Validator.isNotNull(logContextName)) {
					key = logContextName + "." + key;
				}

				context.put(key, entry.getValue());
			}
		}

		return context;
	}

	private void _log(boolean enabled, Runnable runnable) {
		if (!enabled) {
			return;
		}

		Map<String, String> context = _getContext();

		if (context.isEmpty()) {
			runnable.run();

			return;
		}

		ThreadContext.putAll(context);

		runnable.run();

		ThreadContext.removeAll(context.keySet());
	}

	private static final DCLSingleton<ServiceTrackerList<LogContext>>
		_serviceTrackerListDCLSingleton = new DCLSingleton<>();

	private final String _name;

}