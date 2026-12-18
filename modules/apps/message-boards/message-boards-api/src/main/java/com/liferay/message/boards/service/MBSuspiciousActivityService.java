/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.message.boards.service;

import com.liferay.message.boards.model.MBMessage;
import com.liferay.message.boards.model.MBSuspiciousActivity;
import com.liferay.message.boards.model.MBThread;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.change.tracking.CTAware;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.jsonwebservice.JSONWebService;
import com.liferay.portal.kernel.security.access.control.AccessControlled;
import com.liferay.portal.kernel.service.BaseService;
import com.liferay.portal.kernel.transaction.Isolation;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.transaction.Transactional;

import java.util.List;

import org.osgi.annotation.versioning.ProviderType;

/**
 * Provides the remote service interface for MBSuspiciousActivity. Methods of this
 * service are expected to have security checks based on the propagated JAAS
 * credentials because this service can be accessed remotely.
 *
 * @author Brian Wing Shun Chan
 * @see MBSuspiciousActivityServiceUtil
 * @generated
 */
@AccessControlled
@CTAware
@JSONWebService
@ProviderType
@Transactional(
	isolation = Isolation.PORTAL,
	rollbackFor = {PortalException.class, SystemException.class}
)
public interface MBSuspiciousActivityService extends BaseService {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add custom service methods to <code>com.liferay.message.boards.service.impl.MBSuspiciousActivityServiceImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface. Consume the message boards suspicious activity remote service via injection or a <code>org.osgi.util.tracker.ServiceTracker</code>. Use {@link MBSuspiciousActivityServiceUtil} if injection and service tracking are not available.
	 */
	public MBSuspiciousActivity addOrUpdateMessageSuspiciousActivity(
			@InCompany(model = MBMessage.class) long messageId, String reason)
		throws PortalException;

	public MBSuspiciousActivity addOrUpdateThreadSuspiciousActivity(
			@InCompany(model = MBThread.class) long threadId, String reason)
		throws PortalException;

	public MBSuspiciousActivity deleteSuspiciousActivity(
			@InCompany(model = MBSuspiciousActivity.class) long
				suspiciousActivityId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<MBSuspiciousActivity> getMessageSuspiciousActivities(
			@InCompany(model = MBMessage.class) long messageId)
		throws PortalException;

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public String getOSGiServiceIdentifier();

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public MBSuspiciousActivity getSuspiciousActivity(
			@InCompany(model = MBSuspiciousActivity.class) long
				suspiciousActivityId)
		throws PortalException;

	@Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
	public List<MBSuspiciousActivity> getThreadSuspiciousActivities(
			@InCompany(model = MBThread.class) long threadId)
		throws PortalException;

	public MBSuspiciousActivity updateValidated(
			@InCompany(model = MBSuspiciousActivity.class) long
				suspiciousActivityId)
		throws PortalException;

}
// LIFERAY-SERVICE-BUILDER-HASH:2036534944