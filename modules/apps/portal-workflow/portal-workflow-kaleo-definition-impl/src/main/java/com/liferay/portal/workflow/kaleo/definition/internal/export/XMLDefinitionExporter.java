/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.kaleo.definition.internal.export;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.util.ReleaseInfo;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.xml.Document;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.kernel.xml.SAXReaderUtil;
import com.liferay.portal.workflow.kaleo.definition.Definition;
import com.liferay.portal.workflow.kaleo.definition.Node;
import com.liferay.portal.workflow.kaleo.definition.NodeType;
import com.liferay.portal.workflow.kaleo.definition.exception.KaleoDefinitionValidationException;
import com.liferay.portal.workflow.kaleo.definition.export.DefinitionExporter;
import com.liferay.portal.workflow.kaleo.definition.export.NodeExporter;
import com.liferay.portal.workflow.kaleo.definition.export.builder.DefinitionBuilder;

import java.io.IOException;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Michael C. Han
 */
@Component(service = DefinitionExporter.class)
public class XMLDefinitionExporter implements DefinitionExporter {

	@Override
	public String export(long kaleoDefinitionId) throws PortalException {
		Definition definition = _definitionBuilder.buildDefinition(
			kaleoDefinitionId);

		return _export(definition);
	}

	@Override
	public String export(long companyId, String name, int version)
		throws PortalException {

		Definition definition = _definitionBuilder.buildDefinition(
			companyId, name, version);

		return _export(definition);
	}

	private String _export(Definition definition)
		throws KaleoDefinitionValidationException {

		try {
			Document document = SAXReaderUtil.createDocument();

			Element workflowDefinitionElement = document.addElement(
				"workflow-definition");

			workflowDefinitionElement.addAttribute(
				"xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance");
			workflowDefinitionElement.addAttribute(
				"xsi:schemaLocation",
				StringBundler.concat(
					"urn:liferay.com:liferay-workflow_", _VERSION,
					" http://www.liferay.com/dtd/liferay-workflow-definition_",
					StringUtil.replace(
						_VERSION, CharPool.PERIOD, CharPool.UNDERLINE),
					".xsd"));
			workflowDefinitionElement.addNamespace(
				"", "urn:liferay.com:liferay-workflow_" + _VERSION);

			Element nameElement = workflowDefinitionElement.addElement(
				"name", _NAMESPACE);

			nameElement.addText(definition.getName());

			if (Validator.isNotNull(definition.getDescription())) {
				Element descriptionElement =
					workflowDefinitionElement.addElement(
						"description", _NAMESPACE);

				descriptionElement.addText(definition.getDescription());
			}

			Element versionElement = workflowDefinitionElement.addElement(
				"version", _NAMESPACE);

			versionElement.addText(String.valueOf(definition.getVersion()));

			Collection<Node> nodes = definition.getNodes();

			for (Node node : nodes) {
				NodeExporter nodeExporter = _nodeExporters.get(
					node.getNodeType());

				nodeExporter.exportNode(
					node, workflowDefinitionElement, _NAMESPACE);
			}

			return document.formattedString();
		}
		catch (IOException ioException) {
			throw new SystemException(
				"Unable to export definition", ioException);
		}
	}

	private static final String _NAMESPACE =
		"urn:liferay.com:liferay-workflow_" + ReleaseInfo.getVersion();

	private static final String _VERSION = ReleaseInfo.getVersion();

	private static final Map<NodeType, NodeExporter> _nodeExporters;

	static {
		_nodeExporters = new EnumMap<>(NodeType.class);

		_nodeExporters.put(NodeType.CONDITION, new ConditionNodeExporter());
		_nodeExporters.put(NodeType.FORK, new ForkNodeExporter());
		_nodeExporters.put(NodeType.JOIN, new JoinNodeExporter());
		_nodeExporters.put(NodeType.JOIN_XOR, new JoinXorNodeExporter());
		_nodeExporters.put(NodeType.STATE, new StateNodeExporter());
		_nodeExporters.put(NodeType.TASK, new TaskNodeExporter());
	}

	@Reference
	private DefinitionBuilder _definitionBuilder;

}