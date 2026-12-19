/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.security.audit;

import java.util.Date;

import org.osgi.annotation.versioning.ProviderType;

/**
 * @author Brian Greenwald
 * @author Prathima Shreenath
 */
@ProviderType
public interface AuditEvent {

	public long getAccountEntryId();

	public String getAdditionalInfo();

	public long getAuditEventId();

	public String getClassName();

	public String getClassPK();

	public String getClientHost();

	public String getClientIP();

	public long getCompanyId();

	public Date getCreateDate();

	public String getEventType();

	public long getGroupId();

	public String getMessage();

	public String getServerName();

	public int getServerPort();

	public String getSessionID();

	public long getUserId();

	public String getUserName();

	public AuditEvent toEscapedModel();

}