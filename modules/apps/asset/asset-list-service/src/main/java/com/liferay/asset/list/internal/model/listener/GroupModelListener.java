/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.asset.list.internal.model.listener;

import com.liferay.asset.list.model.AssetListEntry;
import com.liferay.asset.list.model.AssetListEntryAudienceEntryRel;
import com.liferay.asset.list.model.AssetListEntryAudienceEntryRelTable;
import com.liferay.asset.list.model.AssetListEntrySegmentsEntryRel;
import com.liferay.asset.list.model.AssetListEntrySegmentsEntryRelTable;
import com.liferay.asset.list.service.AssetListEntryAudienceEntryRelLocalService;
import com.liferay.asset.list.service.AssetListEntryLocalService;
import com.liferay.asset.list.service.AssetListEntrySegmentsEntryRelLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.UnicodeProperties;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Joshua Cords
 * @author Jürgen Kappler
 */
@Component(service = ModelListener.class)
public class GroupModelListener extends BaseModelListener<Group> {

	@Override
	public void onBeforeRemove(Group group) throws ModelListenerException {
		_deleteAssetListEntries(group.getGroupId());
		_updateAssetListEntryAudienceEntryRelTypeSettings(group);
		_updateAssetListEntrySegmentsEntryRelTypeSettings(group);
	}

	private void _deleteAssetListEntries(long groupId) {
		try {
			List<AssetListEntry> assetListEntries =
				_assetListEntryLocalService.getAssetListEntries(groupId);

			for (AssetListEntry assetListEntry : assetListEntries) {
				_assetListEntryLocalService.deleteAssetListEntry(
					assetListEntry);
			}
		}
		catch (Exception exception) {
			throw new ModelListenerException(exception);
		}
	}

	private String _removeGroupId(long groupId, String typeSettings) {
		UnicodeProperties unicodeProperties = UnicodePropertiesBuilder.create(
			true
		).fastLoad(
			typeSettings
		).build();

		String[] groupIds = StringUtil.split(
			unicodeProperties.getProperty("groupIds", StringPool.BLANK));

		if (!ArrayUtil.contains(groupIds, String.valueOf(groupId))) {
			return null;
		}

		unicodeProperties.setProperty(
			"groupIds",
			StringUtil.merge(
				ArrayUtil.remove(groupIds, String.valueOf(groupId))));

		return unicodeProperties.toString();
	}

	private void _updateAssetListEntryAudienceEntryRelTypeSettings(
		Group group) {

		List<AssetListEntryAudienceEntryRel> assetListEntryAudienceEntryRels =
			_assetListEntryAudienceEntryRelLocalService.dslQuery(
				DSLQueryFactoryUtil.select(
					AssetListEntryAudienceEntryRelTable.INSTANCE
				).from(
					AssetListEntryAudienceEntryRelTable.INSTANCE
				).where(
					AssetListEntryAudienceEntryRelTable.INSTANCE.companyId.eq(
						group.getCompanyId()
					).and(
						AssetListEntryAudienceEntryRelTable.INSTANCE.
							typeSettings.like("%" + group.getGroupId() + "%")
					)
				));

		for (AssetListEntryAudienceEntryRel assetListEntryAudienceEntryRel :
				assetListEntryAudienceEntryRels) {

			String typeSettings = _removeGroupId(
				group.getGroupId(),
				assetListEntryAudienceEntryRel.getTypeSettings());

			if (typeSettings == null) {
				continue;
			}

			assetListEntryAudienceEntryRel.setTypeSettings(typeSettings);

			_assetListEntryAudienceEntryRelLocalService.
				updateAssetListEntryAudienceEntryRel(
					assetListEntryAudienceEntryRel);
		}
	}

	private void _updateAssetListEntrySegmentsEntryRelTypeSettings(
		Group group) {

		List<AssetListEntrySegmentsEntryRel> assetListEntrySegmentsEntryRels =
			_assetListEntrySegmentsEntryRelLocalService.dslQuery(
				DSLQueryFactoryUtil.select(
					AssetListEntrySegmentsEntryRelTable.INSTANCE
				).from(
					AssetListEntrySegmentsEntryRelTable.INSTANCE
				).where(
					AssetListEntrySegmentsEntryRelTable.INSTANCE.companyId.eq(
						group.getCompanyId()
					).and(
						AssetListEntrySegmentsEntryRelTable.INSTANCE.
							typeSettings.like("%" + group.getGroupId() + "%")
					)
				));

		for (AssetListEntrySegmentsEntryRel assetListEntrySegmentsEntryRel :
				assetListEntrySegmentsEntryRels) {

			String typeSettings = _removeGroupId(
				group.getGroupId(),
				assetListEntrySegmentsEntryRel.getTypeSettings());

			if (typeSettings == null) {
				continue;
			}

			_assetListEntrySegmentsEntryRelLocalService.
				updateAssetListEntrySegmentsEntryRelTypeSettings(
					assetListEntrySegmentsEntryRel.getAssetListEntryId(),
					assetListEntrySegmentsEntryRel.getSegmentsEntryId(),
					typeSettings);
		}
	}

	@Reference
	private AssetListEntryAudienceEntryRelLocalService
		_assetListEntryAudienceEntryRelLocalService;

	@Reference
	private AssetListEntryLocalService _assetListEntryLocalService;

	@Reference
	private AssetListEntrySegmentsEntryRelLocalService
		_assetListEntrySegmentsEntryRelLocalService;

}