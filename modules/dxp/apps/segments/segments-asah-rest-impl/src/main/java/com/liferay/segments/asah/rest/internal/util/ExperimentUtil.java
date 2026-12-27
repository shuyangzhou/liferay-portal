/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.asah.rest.internal.util;

import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.segments.asah.rest.dto.v1_0.Experiment;
import com.liferay.segments.constants.SegmentsExperimentConstants;
import com.liferay.segments.model.SegmentsExperiment;

/**
 * @author Shuyang Zhou
 */
public class ExperimentUtil {

	public static void disableUpdateAsah() {
		ServiceContext serviceContext =
			ServiceContextThreadLocal.popServiceContext();

		if (serviceContext == null) {
			serviceContext = new ServiceContext();
		}

		serviceContext.setAttribute("updateAsah", Boolean.FALSE);

		ServiceContextThreadLocal.pushServiceContext(serviceContext);
	}

	public static Experiment toExperiment(
		SegmentsExperiment segmentsExperiment) {

		return new Experiment() {
			{
				setDateCreated(segmentsExperiment::getCreateDate);
				setDateModified(segmentsExperiment::getModifiedDate);
				setDescription(segmentsExperiment::getDescription);
				setId(segmentsExperiment::getSegmentsExperimentKey);
				setName(segmentsExperiment::getName);
				setSiteId(segmentsExperiment::getGroupId);
				setStatus(
					() -> {
						SegmentsExperimentConstants.Status
							segmentsExperimentConstantsStatus =
								SegmentsExperimentConstants.Status.valueOf(
									segmentsExperiment.getStatus());

						return segmentsExperimentConstantsStatus.toString();
					});
				setWinnerVariantId(
					segmentsExperiment::getWinnerSegmentsExperienceId);
			}
		};
	}

}