/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.flags.internal.messaging;

import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.service.ServiceContext;

import java.io.Serializable;

/**
 * @author Michael C. Han
 * @author Brian Wing Shun Chan
 */
public class FlagsRequest implements Serializable {

	public FlagsRequest(
		String className, long classPK, String reporterEmailAddress,
		long reportedUserId, String contentTitle, String contentURL,
		String reason, ServiceContext serviceContext) {

		_className = className;
		_classPK = classPK;
		_reporterEmailAddress = reporterEmailAddress;
		_reportedUserId = reportedUserId;
		_contentTitle = contentTitle;
		_contentURL = contentURL;
		_reason = reason;
		_serviceContext = serviceContext;
	}

	public String getClassName() {
		return _className;
	}

	public long getClassPK() {
		return _classPK;
	}

	public String getContentTitle() {
		return _contentTitle;
	}

	public String getContentURL() {
		return _contentURL;
	}

	public String getReason() {
		return _reason;
	}

	public long getReportedUserId() {
		return _reportedUserId;
	}

	public String getReportedUserURL() {
		return _reportedUserURL;
	}

	public String getReporterEmailAddress() {
		return _reporterEmailAddress;
	}

	public ServiceContext getServiceContext() {
		return _serviceContext;
	}

	public void setReportedUserURL(String reportedUserURL) {
		_reportedUserURL = reportedUserURL;
	}

	@Override
	public String toString() {
		return StringBundler.concat(
			"{className=", _className, ", classPK=", _classPK,
			", contentTitle=", _contentTitle, ", contentURL=", _contentURL,
			", reason=", _reason, ", reportedUserId=", _reportedUserId,
			", reportedUserURL=", _reportedUserURL, ", reporterEmailAddress=",
			_reporterEmailAddress, ", serviceContext=", _serviceContext, "}");
	}

	private final String _className;
	private final long _classPK;
	private final String _contentTitle;
	private final String _contentURL;
	private final String _reason;
	private final long _reportedUserId;
	private String _reportedUserURL = StringPool.BLANK;
	private final String _reporterEmailAddress;
	private final ServiceContext _serviceContext;

}