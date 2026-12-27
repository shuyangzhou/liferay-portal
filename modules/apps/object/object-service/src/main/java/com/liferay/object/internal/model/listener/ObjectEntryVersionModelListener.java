/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.internal.model.listener;

import com.liferay.asset.categories.thread.local.AssetVocabularyThreadLocal;
import com.liferay.asset.kernel.model.AssetCategory;
import com.liferay.asset.kernel.model.AssetTag;
import com.liferay.asset.kernel.service.AssetCategoryLocalService;
import com.liferay.asset.kernel.service.AssetEntryLocalService;
import com.liferay.asset.kernel.service.AssetTagLocalService;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.model.ObjectEntryVersion;
import com.liferay.object.model.ObjectRelationship;
import com.liferay.object.rest.dto.v1_0.TaxonomyCategoryBrief;
import com.liferay.object.rest.manager.v1_0.ObjectRelationshipElementsParser;
import com.liferay.object.rest.manager.v1_0.ObjectRelationshipElementsParserRegistry;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.object.service.ObjectEntryLocalService;
import com.liferay.object.service.ObjectEntryVersionLocalService;
import com.liferay.object.service.ObjectRelationshipLocalService;
import com.liferay.object.util.comparator.ObjectEntryVersionVersionComparator;
import com.liferay.petra.function.UnsafeBiConsumer;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.audit.AuditMessage;
import com.liferay.portal.kernel.audit.AuditRouter;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.security.audit.event.generators.constants.EventTypes;
import com.liferay.portal.security.audit.event.generators.util.AuditMessageBuilder;
import com.liferay.portal.vulcan.scope.Scope;

import java.io.Serializable;

import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Yuri Monteiro
 */
@Component(service = ModelListener.class)
public class ObjectEntryVersionModelListener
	extends BaseModelListener<ObjectEntryVersion> {

	@Override
	public void onAfterCreate(ObjectEntryVersion objectEntryVersion)
		throws ModelListenerException {

		try {
			_addOrUpdateLatestApprovedObjectEntry(objectEntryVersion);
		}
		catch (Exception exception) {
			throw new ModelListenerException(exception);
		}
	}

	@Override
	public void onAfterRemove(ObjectEntryVersion objectEntryVersion)
		throws ModelListenerException {

		try {
			_onAfterRemove(objectEntryVersion);
		}
		catch (Exception exception) {
			throw new ModelListenerException(exception);
		}
	}

	@Override
	public void onAfterUpdate(
			ObjectEntryVersion originalObjectEntryVersion,
			ObjectEntryVersion objectEntryVersion)
		throws ModelListenerException {

		if (objectEntryVersion.getStatus() ==
				WorkflowConstants.STATUS_IN_TRASH) {

			return;
		}

		try {
			_addOrUpdateLatestApprovedObjectEntry(objectEntryVersion);
		}
		catch (Exception exception) {
			throw new ModelListenerException(exception);
		}
	}

	private void _addAssetEntry(
			com.liferay.object.rest.dto.v1_0.ObjectEntry dtoObjectEntry,
			ObjectDefinition objectDefinition, ObjectEntry objectEntry)
		throws Exception {

		if (!objectDefinition.isEnableCategorization()) {
			return;
		}

		long groupId = objectEntry.getNonzeroGroupId();

		if (objectDefinition.isCMS()) {
			Group group = _groupLocalService.fetchGroup(
				objectEntry.getCompanyId(), GroupConstants.CMS);

			if (group != null) {
				groupId = group.getGroupId();
			}
		}

		long assetTagScopeGroupId = _portal.getSiteGroupId(groupId);
		ServiceContext serviceContext = new ServiceContext();

		serviceContext.setAttribute(
			"assetTagScopeGroupId", assetTagScopeGroupId);
		serviceContext.setIndexingEnabled(false);

		boolean skipRequiredCategoryValidation =
			AssetVocabularyThreadLocal.isSkipRequiredCategoryValidation();

		try {
			AssetVocabularyThreadLocal.setSkipRequiredCategoryValidation(true);

			_assetEntryLocalService.updateEntry(
				objectEntry.getUserId(), objectEntry.getNonzeroGroupId(),
				objectEntry.getCreateDate(), objectEntry.getModifiedDate(),
				objectDefinition.getClassName(), objectEntry.getObjectEntryId(),
				objectEntry.getUuid(), 0,
				ArrayUtil.toArray(
					TransformUtil.transform(
						dtoObjectEntry.getTaxonomyCategoryBriefs(),
						taxonomyCategoryBrief -> _fetchAssetCategoryId(
							objectEntry, taxonomyCategoryBrief),
						Long.class)),
				TransformUtil.transform(
					dtoObjectEntry.getKeywords(),
					keyword -> {
						AssetTag assetTag = _assetTagLocalService.fetchTag(
							assetTagScopeGroupId, keyword);

						if (assetTag == null) {
							return null;
						}

						return assetTag.getName();
					},
					String.class),
				true, false, null, null, null, null, null, null, null, null,
				null, null, 0, 0, null, serviceContext);
		}
		finally {
			AssetVocabularyThreadLocal.setSkipRequiredCategoryValidation(
				skipRequiredCategoryValidation);
		}
	}

	private void _addLatestApprovedObjectEntry(
			String defaultLanguageId,
			com.liferay.object.rest.dto.v1_0.ObjectEntry dtoObjectEntry,
			long headObjectEntryId, ObjectDefinition objectDefinition,
			long objectEntryFolderId, ObjectEntry rootObjectEntry,
			Map<String, ?> values, int version)
		throws Exception {

		if ((headObjectEntryId == 0) || (values == null)) {
			return;
		}

		ObjectEntry headObjectEntry = _objectEntryLocalService.fetchObjectEntry(
			headObjectEntryId);
		ObjectEntry latestApprovedObjectEntry =
			_objectEntryLocalService.fetchObjectEntryByHeadObjectEntryId(
				headObjectEntryId);

		if (((headObjectEntry == null) || !headObjectEntry.isApproved()) &&
			(latestApprovedObjectEntry == null)) {

			_addAssetEntry(
				dtoObjectEntry, objectDefinition,
				_objectEntryLocalService.addLatestApprovedObjectEntry(
					null, rootObjectEntry.getGroupId(),
					rootObjectEntry.getUserId(), headObjectEntryId,
					objectDefinition, objectEntryFolderId, defaultLanguageId,
					version, (Map<String, Serializable>)values));
		}
	}

	private void _addOrUpdateLatestApprovedObjectEntry(
			ObjectEntryVersion objectEntryVersion)
		throws Exception {

		ObjectEntry objectEntry = _objectEntryLocalService.fetchObjectEntry(
			objectEntryVersion.getObjectEntryId());

		if (objectEntry == null) {
			if (FeatureFlagManagerUtil.isEnabled(
					objectEntryVersion.getCompanyId(), "LPD-116183")) {

				_deleteLatestApprovedObjectEntry(objectEntryVersion);
			}

			return;
		}

		if (FeatureFlagManagerUtil.isEnabled(
				objectEntry.getCompanyId(), "LPD-116183") &&
			objectEntry.isRootDescendantNode()) {

			return;
		}

		if (objectEntry.isApproved()) {
			_deleteLatestApprovedObjectEntry(objectEntryVersion);

			return;
		}

		ObjectEntryVersion latestApprovedObjectEntryVersion =
			_objectEntryVersionLocalService.
				fetchLatestApprovedObjectEntryVersion(
					objectEntry.getObjectEntryId(),
					ObjectEntryVersionVersionComparator.getInstance(false));

		if (latestApprovedObjectEntryVersion == null) {
			_deleteLatestApprovedObjectEntry(objectEntryVersion);

			return;
		}

		ObjectEntry latestApprovedObjectEntry =
			_objectEntryLocalService.fetchObjectEntryByHeadObjectEntryId(
				objectEntryVersion.getObjectEntryId());

		if ((latestApprovedObjectEntry != null) &&
			(latestApprovedObjectEntry.getVersion() !=
				latestApprovedObjectEntryVersion.getVersion())) {

			_deleteLatestApprovedObjectEntry(objectEntryVersion);
		}

		com.liferay.object.rest.dto.v1_0.ObjectEntry
			latestApprovedDTOObjectEntry =
				com.liferay.object.rest.dto.v1_0.ObjectEntry.unsafeToDTO(
					latestApprovedObjectEntryVersion.getContent());

		Map<String, Object> latestApprovedProperties =
			latestApprovedDTOObjectEntry.getProperties();

		ObjectDefinition objectDefinition =
			_objectDefinitionLocalService.getObjectDefinition(
				objectEntryVersion.getObjectDefinitionId());

		Map<String, ?> values = (Map<String, ?>)latestApprovedProperties.get(
			"properties");

		_addLatestApprovedObjectEntry(
			objectEntry.getDefaultLanguageId(), latestApprovedDTOObjectEntry,
			objectEntry.getObjectEntryId(), objectDefinition,
			objectEntry.getObjectEntryFolderId(), objectEntry, values,
			latestApprovedObjectEntryVersion.getVersion());

		if (!FeatureFlagManagerUtil.isEnabled(
				objectEntry.getCompanyId(), "LPD-116183")) {

			return;
		}

		_forEachRootDescendantNodeObjectEntry(
			objectDefinition,
			(relatedObjectDefinition, dtoObjectEntry) -> {
				Map<String, Object> properties = dtoObjectEntry.getProperties();

				_addLatestApprovedObjectEntry(
					dtoObjectEntry.getDefaultLanguageId(), dtoObjectEntry,
					GetterUtil.getLong(dtoObjectEntry.getId()),
					relatedObjectDefinition,
					GetterUtil.getLong(dtoObjectEntry.getObjectEntryFolderId()),
					objectEntry, (Map<String, ?>)properties.get("properties"),
					latestApprovedObjectEntryVersion.getVersion());
			},
			values);
	}

	private void _deleteLatestApprovedObjectEntry(
			ObjectEntryVersion objectEntryVersion)
		throws Exception {

		ObjectEntry latestApprovedObjectEntry =
			_objectEntryLocalService.fetchObjectEntryByHeadObjectEntryId(
				objectEntryVersion.getObjectEntryId());

		if (latestApprovedObjectEntry == null) {
			return;
		}

		ObjectDefinition objectDefinition =
			_objectDefinitionLocalService.getObjectDefinition(
				latestApprovedObjectEntry.getObjectDefinitionId());

		if (FeatureFlagManagerUtil.isEnabled(
				latestApprovedObjectEntry.getCompanyId(), "LPD-116183") &&
			objectDefinition.isRootNode()) {

			if (latestApprovedObjectEntry.getVersion() !=
					objectEntryVersion.getVersion()) {

				objectEntryVersion =
					_objectEntryVersionLocalService.fetchObjectEntryVersion(
						objectEntryVersion.getObjectEntryId(),
						latestApprovedObjectEntry.getVersion());
			}

			if (objectEntryVersion != null) {
				_forEachRootDescendantNodeObjectEntry(
					objectDefinition,
					(relatedObjectDefinition, dtoObjectEntry) -> {
						ObjectEntry
							rootDescendantNodeLatestApprovedObjectEntry =
								_objectEntryLocalService.
									fetchObjectEntryByHeadObjectEntryId(
										GetterUtil.getLong(
											dtoObjectEntry.getId()));

						if (rootDescendantNodeLatestApprovedObjectEntry ==
								null) {

							return;
						}

						_objectEntryLocalService.deleteObjectEntry(
							rootDescendantNodeLatestApprovedObjectEntry);
					},
					_getValues(objectEntryVersion));
			}
		}

		_objectEntryLocalService.deleteObjectEntry(latestApprovedObjectEntry);
	}

	private Long _fetchAssetCategoryId(
		ObjectEntry objectEntry, TaxonomyCategoryBrief taxonomyCategoryBrief) {

		long groupId = objectEntry.getGroupId();
		Scope scope = taxonomyCategoryBrief.getScope();

		if (scope != null) {
			Group group = _groupLocalService.fetchGroupByExternalReferenceCode(
				scope.getExternalReferenceCode(), objectEntry.getCompanyId());

			if (group == null) {
				return null;
			}

			groupId = group.getGroupId();
		}

		AssetCategory assetCategory =
			_assetCategoryLocalService.
				fetchAssetCategoryByExternalReferenceCode(
					taxonomyCategoryBrief.
						getTaxonomyCategoryExternalReferenceCode(),
					groupId);

		if (assetCategory == null) {
			return null;
		}

		return assetCategory.getCategoryId();
	}

	private void _forEachRootDescendantNodeObjectEntry(
			ObjectDefinition objectDefinition,
			UnsafeBiConsumer
				<ObjectDefinition, com.liferay.object.rest.dto.v1_0.ObjectEntry,
				 Exception> unsafeBiConsumer,
			Map<String, ?> values)
		throws Exception {

		if (values == null) {
			return;
		}

		for (ObjectRelationship objectRelationship :
				_objectRelationshipLocalService.getObjectRelationships(
					objectDefinition.getObjectDefinitionId(), true)) {

			ObjectDefinition relatedObjectDefinition =
				_objectDefinitionLocalService.getObjectDefinition(
					objectRelationship.getObjectDefinitionId2());

			ObjectRelationshipElementsParser
				<com.liferay.object.rest.dto.v1_0.ObjectEntry>
					objectRelationshipElementsParser =
						_objectRelationshipElementsParserRegistry.
							getObjectRelationshipElementsParser(
								relatedObjectDefinition.getClassName(),
								relatedObjectDefinition.getCompanyId(),
								objectRelationship.getType());

			for (com.liferay.object.rest.dto.v1_0.ObjectEntry dtoObjectEntry :
					objectRelationshipElementsParser.parse(
						objectRelationship,
						values.get(objectRelationship.getName()))) {

				unsafeBiConsumer.accept(
					relatedObjectDefinition, dtoObjectEntry);

				Map<String, Object> properties = dtoObjectEntry.getProperties();

				_forEachRootDescendantNodeObjectEntry(
					relatedObjectDefinition, unsafeBiConsumer,
					(Map<String, ?>)properties.get("properties"));
			}
		}
	}

	private Map<String, ?> _getValues(ObjectEntryVersion objectEntryVersion) {
		com.liferay.object.rest.dto.v1_0.ObjectEntry dtoObjectEntry =
			com.liferay.object.rest.dto.v1_0.ObjectEntry.unsafeToDTO(
				objectEntryVersion.getContent());

		Map<String, Object> properties = dtoObjectEntry.getProperties();

		return (Map<String, ?>)properties.get("properties");
	}

	private void _onAfterRemove(ObjectEntryVersion objectEntryVersion)
		throws Exception {

		_addOrUpdateLatestApprovedObjectEntry(objectEntryVersion);

		ObjectDefinition objectDefinition =
			_objectDefinitionLocalService.getObjectDefinition(
				objectEntryVersion.getObjectDefinitionId());

		if (!objectDefinition.isEnableObjectEntryHistory()) {
			return;
		}

		AuditMessage auditMessage = AuditMessageBuilder.buildAuditMessage(
			objectEntryVersion, EventTypes.DELETE, null);

		JSONObject additionalInfoJSONObject = auditMessage.getAdditionalInfo();

		JSONObject contentJSONObject = _jsonFactory.createJSONObject(
			objectEntryVersion.getContent());

		JSONObject propertiesJSONObject = contentJSONObject.getJSONObject(
			"properties");

		for (String key : propertiesJSONObject.keySet()) {
			additionalInfoJSONObject.put(key, propertiesJSONObject.get(key));
		}

		_auditRouter.route(auditMessage);
	}

	@Reference
	private AssetCategoryLocalService _assetCategoryLocalService;

	@Reference
	private AssetEntryLocalService _assetEntryLocalService;

	@Reference
	private AssetTagLocalService _assetTagLocalService;

	@Reference
	private AuditRouter _auditRouter;

	@Reference
	private GroupLocalService _groupLocalService;

	@Reference
	private JSONFactory _jsonFactory;

	@Reference
	private ObjectDefinitionLocalService _objectDefinitionLocalService;

	@Reference
	private ObjectEntryLocalService _objectEntryLocalService;

	@Reference
	private ObjectEntryVersionLocalService _objectEntryVersionLocalService;

	@Reference
	private ObjectRelationshipElementsParserRegistry
		_objectRelationshipElementsParserRegistry;

	@Reference
	private ObjectRelationshipLocalService _objectRelationshipLocalService;

	@Reference
	private Portal _portal;

}