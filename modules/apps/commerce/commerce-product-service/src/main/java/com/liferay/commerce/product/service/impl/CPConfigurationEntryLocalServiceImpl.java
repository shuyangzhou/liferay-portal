/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.impl;

import com.liferay.commerce.product.constants.CPConfigurationEntrySettingConstants;
import com.liferay.commerce.product.exception.CPConfigurationEntryAllowedOrderQuantitiesException;
import com.liferay.commerce.product.exception.CPConfigurationEntryClassPKException;
import com.liferay.commerce.product.exception.RequiredCPConfigurationEntryException;
import com.liferay.commerce.product.model.CPConfigurationEntry;
import com.liferay.commerce.product.model.CPConfigurationEntrySetting;
import com.liferay.commerce.product.model.CPConfigurationList;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.service.CPConfigurationEntrySettingLocalService;
import com.liferay.commerce.product.service.base.CPConfigurationEntryLocalServiceBaseImpl;
import com.liferay.commerce.product.service.persistence.CPConfigurationEntrySettingPersistence;
import com.liferay.commerce.product.service.persistence.CPConfigurationListPersistence;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.petra.string.StringUtil;
import com.liferay.portal.aop.AopService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONSerializer;
import com.liferay.portal.kernel.model.SystemEventConstants;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.search.Indexable;
import com.liferay.portal.kernel.search.IndexableType;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.search.IndexerRegistryUtil;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.service.UserLocalService;
import com.liferay.portal.kernel.systemevent.SystemEvent;
import com.liferay.portal.kernel.util.Validator;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Marco Leo
 */
@Component(
	property = "model.class.name=com.liferay.commerce.product.model.CPConfigurationEntry",
	service = AopService.class
)
public class CPConfigurationEntryLocalServiceImpl
	extends CPConfigurationEntryLocalServiceBaseImpl {

	@Indexable(type = IndexableType.REINDEX)
	@Override
	public CPConfigurationEntry addCPConfigurationEntry(
			String externalReferenceCode, long userId, long groupId,
			long classNameId, long classPK, long cpConfigurationListId,
			long cpTaxCategoryId, String allowedOrderQuantities,
			boolean backOrders, long commerceAvailabilityEstimateId,
			String cpDefinitionInventoryEngine, double depth,
			boolean displayAvailability, boolean displayStockQuantity,
			boolean freeShipping, double height, String lowStockActivity,
			BigDecimal maxOrderQuantity, BigDecimal minOrderQuantity,
			BigDecimal minStockQuantity, BigDecimal multipleOrderQuantity,
			boolean purchasable, boolean shippable, double shippingExtraPrice,
			boolean shipSeparately, boolean taxExempt, double weight,
			double width)
		throws PortalException {

		_validateAllowedOrderQuantities(allowedOrderQuantities);
		_validateClassPK(classNameId, classPK, cpConfigurationListId);

		User user = _userLocalService.getUser(userId);

		CPConfigurationEntry cpConfigurationEntry =
			cpConfigurationEntryPersistence.create(
				counterLocalService.increment());

		cpConfigurationEntry.setExternalReferenceCode(externalReferenceCode);
		cpConfigurationEntry.setGroupId(groupId);
		cpConfigurationEntry.setCompanyId(user.getCompanyId());
		cpConfigurationEntry.setUserId(user.getUserId());
		cpConfigurationEntry.setUserName(user.getFullName());
		cpConfigurationEntry.setClassNameId(classNameId);
		cpConfigurationEntry.setClassPK(classPK);
		cpConfigurationEntry.setCPConfigurationListId(cpConfigurationListId);
		cpConfigurationEntry.setCPTaxCategoryId(cpTaxCategoryId);
		cpConfigurationEntry.setAllowedOrderQuantities(allowedOrderQuantities);
		cpConfigurationEntry.setBackOrders(backOrders);
		cpConfigurationEntry.setCommerceAvailabilityEstimateId(
			commerceAvailabilityEstimateId);
		cpConfigurationEntry.setCPDefinitionInventoryEngine(
			cpDefinitionInventoryEngine);
		cpConfigurationEntry.setDepth(depth);
		cpConfigurationEntry.setDisplayAvailability(displayAvailability);
		cpConfigurationEntry.setDisplayStockQuantity(displayStockQuantity);
		cpConfigurationEntry.setFreeShipping(freeShipping);
		cpConfigurationEntry.setHeight(height);
		cpConfigurationEntry.setLowStockActivity(lowStockActivity);
		cpConfigurationEntry.setMaxOrderQuantity(maxOrderQuantity);
		cpConfigurationEntry.setMinOrderQuantity(minOrderQuantity);
		cpConfigurationEntry.setMinStockQuantity(minStockQuantity);
		cpConfigurationEntry.setMultipleOrderQuantity(multipleOrderQuantity);
		cpConfigurationEntry.setPurchasable(purchasable);
		cpConfigurationEntry.setShippable(shippable);
		cpConfigurationEntry.setShippingExtraPrice(shippingExtraPrice);
		cpConfigurationEntry.setShipSeparately(shipSeparately);
		cpConfigurationEntry.setTaxExempt(taxExempt);
		cpConfigurationEntry.setWeight(weight);
		cpConfigurationEntry.setWidth(width);

		cpConfigurationEntry = cpConfigurationEntryPersistence.update(
			cpConfigurationEntry);

		if (classNameId == _classNameLocalService.getClassNameId(
				CPDefinition.class)) {

			_reindexCPDefinition(classPK);
		}

		JSONSerializer jsonSerializer = _jsonFactory.createJSONSerializer();

		jsonSerializer.exclude(
			"CPConfigurationEntryId", "CPConfigurationListId", "companyId",
			"ctCollectionId", "externalReferenceCode", "mvccVersion", "userId",
			"userName", "uuid");

		_cpConfigurationEntrySettingLocalService.addCPConfigurationEntrySetting(
			user.getUserId(), groupId,
			cpConfigurationEntry.getCPConfigurationEntryId(),
			CPConfigurationEntrySettingConstants.TYPE_CHANGE_LOG,
			jsonSerializer.serializeDeep(cpConfigurationEntry));

		CPConfigurationEntrySetting parentCPConfigurationEntrySetting = null;

		if (cpConfigurationEntry.getParentCPConfigurationList() != null) {
			parentCPConfigurationEntrySetting =
				_fetchCPConfigurationEntrySetting(cpConfigurationEntry);
		}

		List<Long> cpConfigurationListIds = new ArrayList<>();

		if (parentCPConfigurationEntrySetting != null) {
			List<Long> parentCPConfigurationListIds = new ArrayList<>();

			for (long curCPConfigurationListId :
					TransformUtil.transform(
						StringUtil.split(
							parentCPConfigurationEntrySetting.getValue()),
						Long::valueOf)) {

				if (curCPConfigurationListId == cpConfigurationListId) {
					continue;
				}

				if (_isDescendantCPConfigurationList(
						cpConfigurationListId, curCPConfigurationListId)) {

					cpConfigurationListIds.add(curCPConfigurationListId);
				}
				else {
					parentCPConfigurationListIds.add(curCPConfigurationListId);
				}
			}

			parentCPConfigurationEntrySetting.setValue(
				StringUtil.merge(
					parentCPConfigurationListIds, StringPool.COMMA));

			parentCPConfigurationEntrySetting =
				_cpConfigurationEntrySettingLocalService.
					updateCPConfigurationEntrySetting(
						parentCPConfigurationEntrySetting);

			_reindexCPConfigurationEntry(
				parentCPConfigurationEntrySetting.getCPConfigurationEntryId());
		}

		_cpConfigurationEntrySettingLocalService.addCPConfigurationEntrySetting(
			userId, groupId, cpConfigurationEntry.getCPConfigurationEntryId(),
			CPConfigurationEntrySettingConstants.TYPE_INDEX_IDS,
			StringUtil.merge(cpConfigurationListIds, StringPool.COMMA));

		return cpConfigurationEntry;
	}

	@Override
	public void deleteCPConfigurationEntries(long cpConfigurationListId)
		throws PortalException {

		for (CPConfigurationEntry cpConfigurationEntry :
				cpConfigurationEntryPersistence.findByCPConfigurationListId(
					cpConfigurationListId)) {

			cpConfigurationEntryLocalService.deleteCPConfigurationEntry(
				cpConfigurationEntry, true);
		}
	}

	@Override
	public void deleteCPConfigurationEntries(
			long classNameId, long classPK, boolean force)
		throws PortalException {

		List<CPConfigurationEntry> cpConfigurationEntries =
			cpConfigurationEntryPersistence.findByC_C(classNameId, classPK);

		for (CPConfigurationEntry cpConfigurationEntry :
				cpConfigurationEntries) {

			cpConfigurationEntryLocalService.deleteCPConfigurationEntry(
				cpConfigurationEntry, force);
		}
	}

	@Indexable(type = IndexableType.DELETE)
	@Override
	public CPConfigurationEntry deleteCPConfigurationEntry(
			CPConfigurationEntry cpConfigurationEntry)
		throws PortalException {

		return cpConfigurationEntryLocalService.deleteCPConfigurationEntry(
			cpConfigurationEntry, false);
	}

	@Indexable(type = IndexableType.DELETE)
	@Override
	@SystemEvent(type = SystemEventConstants.TYPE_DELETE)
	public CPConfigurationEntry deleteCPConfigurationEntry(
			CPConfigurationEntry cpConfigurationEntry, boolean force)
		throws PortalException {

		if (cpConfigurationEntry.isMaster() && !force) {
			throw new RequiredCPConfigurationEntryException();
		}

		CPConfigurationEntrySetting cpConfigurationEntrySetting =
			_cpConfigurationEntrySettingPersistence.fetchByC_T(
				cpConfigurationEntry.getCPConfigurationEntryId(),
				CPConfigurationEntrySettingConstants.TYPE_CHANGE_LOG);

		if (cpConfigurationEntrySetting != null) {
			_cpConfigurationEntrySettingLocalService.
				deleteCPConfigurationEntrySetting(cpConfigurationEntrySetting);
		}

		cpConfigurationEntrySetting =
			_cpConfigurationEntrySettingPersistence.fetchByC_T(
				cpConfigurationEntry.getCPConfigurationEntryId(),
				CPConfigurationEntrySettingConstants.TYPE_INDEX_IDS);

		if (cpConfigurationEntrySetting != null) {
			_cpConfigurationEntrySettingLocalService.
				deleteCPConfigurationEntrySetting(cpConfigurationEntrySetting);
		}

		if (force) {
			return super.deleteCPConfigurationEntry(cpConfigurationEntry);
		}

		CPConfigurationEntrySetting parentCPConfigurationEntrySetting =
			_fetchCPConfigurationEntrySetting(cpConfigurationEntry);

		cpConfigurationEntry = super.deleteCPConfigurationEntry(
			cpConfigurationEntry);

		if (parentCPConfigurationEntrySetting == null) {
			return cpConfigurationEntry;
		}

		String value = String.valueOf(
			cpConfigurationEntry.getCPConfigurationListId());

		if ((cpConfigurationEntrySetting != null) &&
			Validator.isNotNull(cpConfigurationEntrySetting.getValue())) {

			value = StringBundler.concat(
				value, StringPool.COMMA,
				cpConfigurationEntrySetting.getValue());
		}

		String parentCPConfigurationEntrySettingValue =
			parentCPConfigurationEntrySetting.getValue();

		parentCPConfigurationEntrySetting.setValue(
			StringBundler.concat(
				parentCPConfigurationEntrySettingValue, StringPool.COMMA,
				value));

		parentCPConfigurationEntrySetting =
			_cpConfigurationEntrySettingLocalService.
				updateCPConfigurationEntrySetting(
					parentCPConfigurationEntrySetting);

		_reindexCPConfigurationEntry(
			parentCPConfigurationEntrySetting.getCPConfigurationEntryId());

		return cpConfigurationEntry;
	}

	@Override
	public CPConfigurationEntry deleteCPConfigurationEntry(
			long cpConfigurationEntryId)
		throws PortalException {

		return cpConfigurationEntryLocalService.deleteCPConfigurationEntry(
			cpConfigurationEntryId, false);
	}

	@Override
	public CPConfigurationEntry deleteCPConfigurationEntry(
			long cpConfigurationEntryId, boolean force)
		throws PortalException {

		return cpConfigurationEntryLocalService.deleteCPConfigurationEntry(
			cpConfigurationEntryPersistence.findByPrimaryKey(
				cpConfigurationEntryId),
			force);
	}

	@Override
	public CPConfigurationEntry fetchCPConfigurationEntry(
		long classNameId, long classPK, long cpConfigurationListId) {

		return cpConfigurationEntryPersistence.fetchByC_C_C(
			classNameId, classPK, cpConfigurationListId);
	}

	@Override
	public List<CPConfigurationEntry> getCPConfigurationEntries(
		long classNameId, long classPK) {

		return cpConfigurationEntryPersistence.findByC_C(classNameId, classPK);
	}

	@Override
	public CPConfigurationEntry getCPConfigurationEntry(
			long classNameId, long classPK, long cpConfigurationListId)
		throws PortalException {

		return cpConfigurationEntryPersistence.findByC_C_C(
			classNameId, classPK, cpConfigurationListId);
	}

	@Indexable(type = IndexableType.REINDEX)
	@Override
	public CPConfigurationEntry updateCPConfigurationEntry(
			String externalReferenceCode, long cpConfigurationEntryId,
			long cpTaxCategoryId, String allowedOrderQuantities,
			boolean backOrders, long commerceAvailabilityEstimateId,
			String cpDefinitionInventoryEngine, double depth,
			boolean displayAvailability, boolean displayStockQuantity,
			boolean freeShipping, double height, String lowStockActivity,
			BigDecimal maxOrderQuantity, BigDecimal minOrderQuantity,
			BigDecimal minStockQuantity, BigDecimal multipleOrderQuantity,
			boolean purchasable, boolean shippable, double shippingExtraPrice,
			boolean shipSeparately, boolean taxExempt, double weight,
			double width)
		throws PortalException {

		_validateAllowedOrderQuantities(allowedOrderQuantities);

		CPConfigurationEntry cpConfigurationEntry =
			cpConfigurationEntryPersistence.findByPrimaryKey(
				cpConfigurationEntryId);

		cpConfigurationEntry.setExternalReferenceCode(externalReferenceCode);
		cpConfigurationEntry.setCPTaxCategoryId(cpTaxCategoryId);
		cpConfigurationEntry.setAllowedOrderQuantities(allowedOrderQuantities);
		cpConfigurationEntry.setBackOrders(backOrders);
		cpConfigurationEntry.setCommerceAvailabilityEstimateId(
			commerceAvailabilityEstimateId);
		cpConfigurationEntry.setCPDefinitionInventoryEngine(
			cpDefinitionInventoryEngine);
		cpConfigurationEntry.setDepth(depth);
		cpConfigurationEntry.setDisplayAvailability(displayAvailability);
		cpConfigurationEntry.setDisplayStockQuantity(displayStockQuantity);
		cpConfigurationEntry.setFreeShipping(freeShipping);
		cpConfigurationEntry.setHeight(height);
		cpConfigurationEntry.setLowStockActivity(lowStockActivity);
		cpConfigurationEntry.setMaxOrderQuantity(maxOrderQuantity);
		cpConfigurationEntry.setMinOrderQuantity(minOrderQuantity);
		cpConfigurationEntry.setMinStockQuantity(minStockQuantity);
		cpConfigurationEntry.setMultipleOrderQuantity(multipleOrderQuantity);
		cpConfigurationEntry.setPurchasable(purchasable);
		cpConfigurationEntry.setShippable(shippable);
		cpConfigurationEntry.setShippingExtraPrice(shippingExtraPrice);
		cpConfigurationEntry.setShipSeparately(shipSeparately);
		cpConfigurationEntry.setTaxExempt(taxExempt);
		cpConfigurationEntry.setWeight(weight);
		cpConfigurationEntry.setWidth(width);

		cpConfigurationEntry = cpConfigurationEntryPersistence.update(
			cpConfigurationEntry);

		if (cpConfigurationEntry.getClassNameId() ==
				_classNameLocalService.getClassNameId(CPDefinition.class)) {

			_reindexCPDefinition(cpConfigurationEntry.getClassPK());
		}

		return cpConfigurationEntry;
	}

	private CPConfigurationEntrySetting _fetchCPConfigurationEntrySetting(
			CPConfigurationEntry cpConfigurationEntry)
		throws PortalException {

		CPConfigurationList parentCPConfigurationList =
			cpConfigurationEntry.getParentCPConfigurationList();

		if (parentCPConfigurationList == null) {
			return _cpConfigurationEntrySettingPersistence.fetchByC_T(
				cpConfigurationEntry.getCPConfigurationEntryId(),
				CPConfigurationEntrySettingConstants.TYPE_INDEX_IDS);
		}

		long cpConfigurationListId =
			parentCPConfigurationList.getCPConfigurationListId();

		CPConfigurationEntry parentCPConfigurationEntry = null;

		while (parentCPConfigurationEntry == null) {
			parentCPConfigurationEntry =
				cpConfigurationEntryPersistence.fetchByC_C_C(
					cpConfigurationEntry.getClassNameId(),
					cpConfigurationEntry.getClassPK(), cpConfigurationListId);

			parentCPConfigurationList =
				parentCPConfigurationList.getParentCPConfigurationList();

			if (parentCPConfigurationList == null) {
				break;
			}

			cpConfigurationListId =
				parentCPConfigurationList.getCPConfigurationListId();
		}

		if (parentCPConfigurationEntry == null) {
			return null;
		}

		return _cpConfigurationEntrySettingPersistence.fetchByC_T(
			parentCPConfigurationEntry.getCPConfigurationEntryId(),
			CPConfigurationEntrySettingConstants.TYPE_INDEX_IDS);
	}

	private boolean _isDescendantCPConfigurationList(
		long ancestorCPConfigurationListId, long cpConfigurationListId) {

		Set<Long> cpConfigurationListIds = new HashSet<>();

		while ((cpConfigurationListId > 0) &&
			   cpConfigurationListIds.add(cpConfigurationListId)) {

			CPConfigurationList cpConfigurationList =
				_cpConfigurationListPersistence.fetchByPrimaryKey(
					cpConfigurationListId);

			if (cpConfigurationList == null) {
				return false;
			}

			cpConfigurationListId =
				cpConfigurationList.getParentCPConfigurationListId();

			if (cpConfigurationListId == ancestorCPConfigurationListId) {
				return true;
			}
		}

		return false;
	}

	private void _reindexCPConfigurationEntry(long cpConfigurationEntryId)
		throws PortalException {

		Indexer<CPConfigurationEntry> indexer =
			IndexerRegistryUtil.nullSafeGetIndexer(CPConfigurationEntry.class);

		indexer.reindex(
			CPConfigurationEntry.class.getName(), cpConfigurationEntryId);
	}

	private void _reindexCPDefinition(long cpDefinitionId)
		throws PortalException {

		Indexer<CPDefinition> indexer = IndexerRegistryUtil.nullSafeGetIndexer(
			CPDefinition.class);

		indexer.reindex(CPDefinition.class.getName(), cpDefinitionId);
	}

	private void _validateAllowedOrderQuantities(String allowedOrderQuantities)
		throws PortalException {

		if (Validator.isNull(allowedOrderQuantities)) {
			return;
		}

		Matcher matcher = _pattern.matcher(allowedOrderQuantities);

		if (!matcher.matches()) {
			throw new CPConfigurationEntryAllowedOrderQuantitiesException();
		}
	}

	private void _validateClassPK(
			long classNameId, long classPK, long cpConfigurationListId)
		throws PortalException {

		if ((classNameId == _classNameLocalService.getClassNameId(
				CPConfigurationList.class)) &&
			(classPK != cpConfigurationListId)) {

			throw new CPConfigurationEntryClassPKException();
		}
	}

	private static final Pattern _pattern = Pattern.compile(
		"^(\\d{1,3}(,\\d{3})*(\\.\\d{1,2})?)" +
			"(\\s\\d{1,3}(,\\d{3})*(\\.\\d{1,2})?)*$");

	@Reference
	private ClassNameLocalService _classNameLocalService;

	@Reference
	private CPConfigurationEntrySettingLocalService
		_cpConfigurationEntrySettingLocalService;

	@Reference
	private CPConfigurationEntrySettingPersistence
		_cpConfigurationEntrySettingPersistence;

	@Reference
	private CPConfigurationListPersistence _cpConfigurationListPersistence;

	@Reference
	private JSONFactory _jsonFactory;

	@Reference
	private UserLocalService _userLocalService;

}