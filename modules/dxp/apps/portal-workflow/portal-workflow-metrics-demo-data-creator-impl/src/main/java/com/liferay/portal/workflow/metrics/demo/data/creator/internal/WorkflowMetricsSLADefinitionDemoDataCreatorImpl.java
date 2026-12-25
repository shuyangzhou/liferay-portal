/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.metrics.demo.data.creator.internal;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ResourceBundleUtil;
import com.liferay.portal.search.engine.adapter.SearchEngineAdapter;
import com.liferay.portal.search.index.IndexNameBuilder;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.workflow.metrics.demo.data.creator.WorkflowMetricsSLADefinitionDemoDataCreator;
import com.liferay.portal.workflow.metrics.model.WorkflowMetricsSLADefinition;
import com.liferay.portal.workflow.metrics.rest.dto.v1_0.Node;
import com.liferay.portal.workflow.metrics.rest.dto.v1_0.util.NodeUtil;
import com.liferay.portal.workflow.metrics.rest.spi.resource.SPINodeResource;
import com.liferay.portal.workflow.metrics.service.WorkflowMetricsSLADefinitionLocalService;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Inácio Nery
 */
@Component(service = WorkflowMetricsSLADefinitionDemoDataCreator.class)
public class WorkflowMetricsSLADefinitionDemoDataCreatorImpl
	implements WorkflowMetricsSLADefinitionDemoDataCreator {

	@Override
	public void create(
			long companyId, long userId, Date createDate,
			long workflowDefinitionId)
		throws Exception {

		Map<String, Long> nodeIdsMap = _getNodeIdsMap(
			companyId, workflowDefinitionId);

		_create(
			companyId, userId, createDate, 172800000, "Review",
			workflowDefinitionId,
			new String[] {
				_getNodeKey("enter", nodeIdsMap, "underwriter-final-review"),
				_getNodeKey("enter", nodeIdsMap, "underwriter-review")
			},
			new String[] {
				_getNodeKey("leave", nodeIdsMap, "underwriter-final-review"),
				_getNodeKey("leave", nodeIdsMap, "underwriter-review")
			});
		_create(
			companyId, userId, createDate, 259200000, "Payment",
			workflowDefinitionId,
			new String[] {
				_getNodeKey("enter", nodeIdsMap, "insurance-payment"),
				_getNodeKey("enter", nodeIdsMap, "manual-billing-process")
			},
			new String[] {
				_getNodeKey("leave", nodeIdsMap, "insurance-payment"),
				_getNodeKey("leave", nodeIdsMap, "manual-billing-process")
			});
		_create(
			companyId, userId, createDate, 86400000, "Questions",
			workflowDefinitionId,
			new String[] {
				_getNodeKey("enter", nodeIdsMap, "additional-rating-questions")
			},
			new String[] {
				_getNodeKey("leave", nodeIdsMap, "additional-rating-questions")
			});
		_create(
			companyId, userId, createDate, 604800000, "Application",
			workflowDefinitionId,
			new String[] {
				_getNodeKey("begin", nodeIdsMap, "start-online-application")
			},
			new String[] {
				_getNodeKey("end", nodeIdsMap, "application-canceled"),
				_getNodeKey("end", nodeIdsMap, "application-completed")
			});
	}

	@Override
	public void delete() throws PortalException {
		for (Long workflowMetricsSLADefinitionId :
				_workflowMetricsSLADefinitionIds) {

			WorkflowMetricsSLADefinition workflowMetricsSLADefinition =
				_workflowMetricsSLADefinitionLocalService.
					fetchWorkflowMetricsSLADefinition(
						workflowMetricsSLADefinitionId);

			if (workflowMetricsSLADefinition == null) {
				continue;
			}

			_workflowMetricsSLADefinitionLocalService.
				deleteWorkflowMetricsSLADefinition(
					workflowMetricsSLADefinition);
		}
	}

	private void _create(
			long companyId, long userId, Date createDate, long duration,
			String name, long processId, String[] startNodeKeys,
			String[] stopNodeKeys)
		throws Exception {

		WorkflowMetricsSLADefinition workflowMetricsSLADefinition =
			_getWorkflowMetricsSLADefinition(
				companyId, userId, duration, name, processId, startNodeKeys,
				stopNodeKeys);

		workflowMetricsSLADefinition.setCreateDate(createDate);

		workflowMetricsSLADefinition =
			_workflowMetricsSLADefinitionLocalService.
				updateWorkflowMetricsSLADefinition(
					workflowMetricsSLADefinition);

		_workflowMetricsSLADefinitionIds.add(
			workflowMetricsSLADefinition.getWorkflowMetricsSLADefinitionId());
	}

	private Map<String, Long> _getNodeIdsMap(
			long companyId, long workflowDefinitionId)
		throws Exception {

		Map<String, Long> nodeIdsMap = new HashMap<>();

		SPINodeResource<Node> spiNodeResource = _getSPINodeResource(companyId);

		Page<Node> nodePage = spiNodeResource.getProcessNodesPage(
			workflowDefinitionId);

		for (Node node : nodePage.getItems()) {
			nodeIdsMap.putIfAbsent(node.getName(), node.getId());
		}

		return nodeIdsMap;
	}

	private String _getNodeKey(
		String action, Map<String, Long> nodeIdsMap, String name) {

		return nodeIdsMap.getOrDefault(name, 0L) + StringPool.COLON + action;
	}

	private SPINodeResource<Node> _getSPINodeResource(long companyId) {
		return new SPINodeResource<>(
			companyId, _indexNameBuilder, _searchEngineAdapter,
			document -> NodeUtil.toNode(
				document, _language,
				ResourceBundleUtil.getModuleAndPortalResourceBundle(
					LocaleUtil.getMostRelevantLocale(),
					WorkflowMetricsSLADefinitionDemoDataCreatorImpl.class)));
	}

	private WorkflowMetricsSLADefinition _getWorkflowMetricsSLADefinition(
			long companyId, long userId, long duration, String name,
			long processId, String[] startNodeKeys, String[] stopNodeKeys)
		throws Exception {

		List<WorkflowMetricsSLADefinition> workflowMetricsSLADefinitions =
			_workflowMetricsSLADefinitionLocalService.
				getWorkflowMetricsSLADefinitions(companyId, name, processId);

		if (ListUtil.isNotEmpty(workflowMetricsSLADefinitions)) {
			return workflowMetricsSLADefinitions.getLast();
		}

		return _workflowMetricsSLADefinitionLocalService.
			addWorkflowMetricsSLADefinition(
				null, null, duration, name, null, processId, startNodeKeys,
				stopNodeKeys,
				new ServiceContext() {
					{
						setCompanyId(companyId);
						setUserId(userId);
					}
				});
	}

	@Reference
	private IndexNameBuilder _indexNameBuilder;

	@Reference
	private Language _language;

	@Reference
	private SearchEngineAdapter _searchEngineAdapter;

	private final List<Long> _workflowMetricsSLADefinitionIds =
		new CopyOnWriteArrayList<>();

	@Reference
	private WorkflowMetricsSLADefinitionLocalService
		_workflowMetricsSLADefinitionLocalService;

}