/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.internal.change.tracking.spi.listener;

import com.liferay.asset.kernel.model.AssetEntry;
import com.liferay.asset.kernel.service.AssetEntryLocalService;
import com.liferay.change.tracking.constants.CTConstants;
import com.liferay.change.tracking.service.CTEntryLocalService;
import com.liferay.change.tracking.spi.exception.CTEventException;
import com.liferay.change.tracking.spi.listener.CTEventListener;
import com.liferay.fragment.cache.FragmentEntryLinkCache;
import com.liferay.fragment.model.FragmentEntryLink;
import com.liferay.info.search.InfoSearchClassMapperRegistry;
import com.liferay.layout.model.LayoutClassedModelUsage;
import com.liferay.layout.service.LayoutClassedModelUsageLocalService;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.change.tracking.CTCollectionThreadLocal;
import com.liferay.portal.kernel.change.tracking.sql.CTSQLModeThreadLocal;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Portal;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Lourdes Fernández Besada
 */
@Component(service = CTEventListener.class)
public class FragmentEntryLinkCacheCTEventListener implements CTEventListener {

	@Override
	public void onAfterPublish(long ctCollectionId) throws CTEventException {
		for (long fragmentEntryLinkId :
				_getModelClassPKs(
					CTConstants.CT_CHANGE_TYPE_MODIFICATION,
					FragmentEntryLink.class, ctCollectionId)) {

			_fragmentEntryLinkCache.removeFragmentEntryLinkCache(
				fragmentEntryLinkId);
		}

		for (long assetEntryId :
				_getModelClassPKs(
					CTConstants.CT_CHANGE_TYPE_MODIFICATION, AssetEntry.class,
					ctCollectionId)) {

			AssetEntry assetEntry = _assetEntryLocalService.fetchAssetEntry(
				assetEntryId);

			if (assetEntry == null) {
				continue;
			}

			_removeFragmentEntryLinkCaches(
				_layoutClassedModelUsageLocalService.
					getLayoutClassedModelUsages(
						_portal.getClassNameId(
							_infoSearchClassMapperRegistry.getClassName(
								assetEntry.getClassName())),
						assetEntry.getClassPK()));
		}

		_removeFragmentEntryLinkCaches(
			_getDeletedLayoutClassedModelUsages(ctCollectionId));
	}

	private List<LayoutClassedModelUsage> _getDeletedLayoutClassedModelUsages(
		long ctCollectionId) {

		List<Long> layoutClassedModelUsageIds = _getModelClassPKs(
			CTConstants.CT_CHANGE_TYPE_DELETION, LayoutClassedModelUsage.class,
			ctCollectionId);

		try (SafeCloseable safeCloseable1 =
				CTSQLModeThreadLocal.setCTSQLModeWithSafeCloseable(
					CTSQLModeThreadLocal.CTSQLMode.CT_ONLY);
			SafeCloseable safeCloseable2 =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					ctCollectionId)) {

			return TransformUtil.transform(
				layoutClassedModelUsageIds,
				layoutClassedModelUsageId ->
					_layoutClassedModelUsageLocalService.
						fetchLayoutClassedModelUsage(
							layoutClassedModelUsageId));
		}
	}

	private List<Long> _getModelClassPKs(
		int changeType, Class<?> clazz, long ctCollectionId) {

		return TransformUtil.transform(
			_ctEntryLocalService.getCTEntries(
				ctCollectionId, _portal.getClassNameId(clazz)),
			ctEntry -> {
				if (ctEntry.getChangeType() == changeType) {
					return ctEntry.getModelClassPK();
				}

				return null;
			});
	}

	private void _removeFragmentEntryLinkCaches(
		List<LayoutClassedModelUsage> layoutClassedModelUsages) {

		long classNameId = _portal.getClassNameId(FragmentEntryLink.class);

		for (LayoutClassedModelUsage layoutClassedModelUsage :
				layoutClassedModelUsages) {

			if (layoutClassedModelUsage.getContainerType() != classNameId) {
				continue;
			}

			_fragmentEntryLinkCache.removeFragmentEntryLinkCache(
				GetterUtil.getLong(layoutClassedModelUsage.getContainerKey()));
		}
	}

	@Reference
	private AssetEntryLocalService _assetEntryLocalService;

	@Reference
	private CTEntryLocalService _ctEntryLocalService;

	@Reference
	private FragmentEntryLinkCache _fragmentEntryLinkCache;

	@Reference
	private InfoSearchClassMapperRegistry _infoSearchClassMapperRegistry;

	@Reference
	private LayoutClassedModelUsageLocalService
		_layoutClassedModelUsageLocalService;

	@Reference
	private Portal _portal;

}