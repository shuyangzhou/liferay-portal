/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.runtime.internal.manager;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.WorkflowDefinitionLink;
import com.liferay.portal.kernel.service.CompanyLocalService;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.settings.LocalizedValuesMap;
import com.liferay.portal.kernel.util.FileUtil;
import com.liferay.portal.kernel.util.Localization;
import com.liferay.portal.kernel.util.ResourceBundleUtil;
import com.liferay.portal.kernel.workflow.WorkflowDefinition;
import com.liferay.portal.workflow.comparator.WorkflowComparatorFactory;
import com.liferay.portal.workflow.constants.WorkflowDefinitionConstants;
import com.liferay.portal.workflow.kaleo.runtime.internal.BaseKaleoBean;
import com.liferay.portal.workflow.kaleo.runtime.manager.PortalKaleoManager;
import com.liferay.portal.workflow.manager.WorkflowDefinitionManager;

import java.io.InputStream;

import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Michael C. Han
 */
@Component(service = PortalKaleoManager.class)
public class DefaultPortalKaleoManager
	extends BaseKaleoBean implements PortalKaleoManager {

	@Override
	public void deleteKaleoData(long companyId) throws Exception {
		kaleoDefinitionLocalService.deleteCompanyKaleoDefinitions(companyId);

		kaleoLogLocalService.deleteCompanyKaleoLogs(companyId);
	}

	@Override
	public void deployDefaultDefinitionLink(String assetClassName)
		throws Exception {

		companyLocalService.forEachCompanyId(
			companyId -> {
				try {
					_deployDefaultDefinitionLink(assetClassName, companyId);
				}
				catch (PortalException portalException) {
					throw new SystemException(portalException);
				}
			});
	}

	@Override
	public void deployKaleoDefaults(long companyId) throws Exception {
		ServiceContext serviceContext = new ServiceContext();

		serviceContext.setCompanyId(companyId);

		int kaleoDefinitionsCount =
			kaleoDefinitionLocalService.getKaleoDefinitionsCount(
				WorkflowDefinitionConstants.NAME_SINGLE_APPROVER,
				serviceContext);

		if (kaleoDefinitionsCount > 0) {
			return;
		}

		Class<?> clazz = getClass();

		ClassLoader classLoader = clazz.getClassLoader();

		String fileName =
			"META-INF/definitions/single-approver-workflow-definition.xml";

		InputStream inputStream = classLoader.getResourceAsStream(fileName);

		if (inputStream == null) {
			if (_log.isWarnEnabled()) {
				_log.warn(
					StringBundler.concat(
						"Unable to find definition file for ",
						WorkflowDefinitionConstants.NAME_SINGLE_APPROVER,
						" with file name ", fileName));
			}

			return;
		}

		User guestUser = userLocalService.getGuestUser(companyId);

		_workflowDefinitionManager.deployWorkflowDefinition(
			FileUtil.getBytes(inputStream), companyId,
			WorkflowDefinitionConstants.EXTERNAL_REFERENCE_CODE_SINGLE_APPROVER,
			WorkflowDefinitionConstants.NAME_SINGLE_APPROVER,
			_getLocalizedTitle(companyId), guestUser.getUserId());
	}

	@Reference
	protected CompanyLocalService companyLocalService;

	@Reference
	protected GroupLocalService groupLocalService;

	@Reference
	protected UserLocalService userLocalService;

	@Reference
	protected WorkflowComparatorFactory workflowComparatorFactory;

	private void _deployDefaultDefinitionLink(
			String assetClassName, long companyId)
		throws PortalException {

		WorkflowDefinitionLink workflowDefinitionLink =
			workflowDefinitionLinkLocalService.
				fetchDefaultWorkflowDefinitionLink(companyId, assetClassName);

		if (workflowDefinitionLink != null) {
			return;
		}

		List<WorkflowDefinition> workflowDefinitions =
			_workflowDefinitionManager.getActiveWorkflowDefinitions(
				companyId, 20, WorkflowDefinitionConstants.NAME_SINGLE_APPROVER,
				workflowComparatorFactory.getDefinitionNameComparator(false),
				0);

		if (workflowDefinitions.isEmpty()) {
			if (_log.isWarnEnabled()) {
				_log.warn(
					"No workflow definitions found for " +
						WorkflowDefinitionConstants.NAME_SINGLE_APPROVER);
			}

			return;
		}

		Group companyGroup = groupLocalService.getCompanyGroup(companyId);
		User guestUser = userLocalService.getGuestUser(companyId);
		WorkflowDefinition workflowDefinition = workflowDefinitions.get(0);

		workflowDefinitionLinkLocalService.addWorkflowDefinitionLink(
			null, guestUser.getUserId(), companyId, companyGroup.getGroupId(),
			assetClassName, 0, 0, workflowDefinition.getName(),
			workflowDefinition.getVersion());
	}

	private String _getLocalizedTitle(long companyId) throws Exception {
		LocalizedValuesMap localizedValuesMap = new LocalizedValuesMap();

		Group companyGroup = groupLocalService.getCompanyGroup(companyId);

		for (Locale availableLocale :
				_language.getAvailableLocales(companyGroup.getGroupId())) {

			localizedValuesMap.put(
				availableLocale,
				_language.get(
					ResourceBundleUtil.getModuleAndPortalResourceBundle(
						availableLocale, DefaultPortalKaleoManager.class),
					"single-approver"));
		}

		return _localization.getXml(localizedValuesMap, "title");
	}

	private static final Log _log = LogFactoryUtil.getLog(
		DefaultPortalKaleoManager.class);

	@Reference
	private Language _language;

	@Reference
	private Localization _localization;

	@Reference
	private WorkflowDefinitionManager _workflowDefinitionManager;

}