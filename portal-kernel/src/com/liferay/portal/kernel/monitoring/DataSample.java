/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.monitoring;

/**
 * @author Michael C. Han
 * @author Brian Wing Shun Chan
 */
public interface DataSample {

	public void capture(RequestStatus requestStatus);

	public long getCompanyId();

	public long getDuration();

	public String getName();

	public String getNamespace();

	public RequestStatus getRequestStatus();

	public void prepare();

	public void setDescription(String description);

	public void setGroupId(long groupId);

	public void setTimeout(long timeout);

}