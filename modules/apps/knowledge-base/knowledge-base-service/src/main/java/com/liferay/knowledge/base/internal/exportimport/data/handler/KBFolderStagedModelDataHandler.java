/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.internal.exportimport.data.handler;

import com.liferay.exportimport.kernel.lar.BaseStagedModelDataHandler;
import com.liferay.exportimport.kernel.lar.ExportImportPathUtil;
import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.exportimport.kernel.lar.StagedModelDataHandler;
import com.liferay.exportimport.kernel.lar.StagedModelDataHandlerUtil;
import com.liferay.exportimport.kernel.lar.StagedModelModifiedDateComparator;
import com.liferay.knowledge.base.model.KBArticle;
import com.liferay.knowledge.base.model.KBFolder;
import com.liferay.knowledge.base.service.KBFolderLocalService;
import com.liferay.portal.kernel.dao.orm.DynamicQuery;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.dao.orm.RestrictionsFactoryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.trash.TrashHandler;
import com.liferay.portal.kernel.trash.TrashHandlerRegistryUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.xml.Element;

import java.util.List;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Adolfo Pérez
 */
@Component(service = StagedModelDataHandler.class)
public class KBFolderStagedModelDataHandler
	extends BaseStagedModelDataHandler<KBFolder> {

	public static final String[] CLASS_NAMES = {KBFolder.class.getName()};

	@Override
	public void deleteStagedModel(KBFolder kbFolder) throws PortalException {
		_kbFolderLocalService.deleteKBFolder(kbFolder);
	}

	@Override
	public void deleteStagedModel(
			String uuid, long groupId, String className, String extraData)
		throws PortalException {

		KBFolder kbFolder = _kbFolderLocalService.fetchKBFolderByUuidAndGroupId(
			uuid, groupId);

		if (kbFolder != null) {
			deleteStagedModel(kbFolder);
		}
	}

	@Override
	public List<KBFolder> fetchStagedModelsByUuidAndCompanyId(
		String uuid, long companyId) {

		return _kbFolderLocalService.getKBFoldersByUuidAndCompanyId(
			uuid, companyId, QueryUtil.ALL_POS, QueryUtil.ALL_POS,
			new StagedModelModifiedDateComparator<KBFolder>());
	}

	@Override
	public String[] getClassNames() {
		return CLASS_NAMES;
	}

	@Override
	protected void doExportStagedModel(
			PortletDataContext portletDataContext, KBFolder kbFolder)
		throws Exception {

		KBFolder parentKBFolder = kbFolder.getParentKBFolder();

		if (parentKBFolder != null) {
			StagedModelDataHandlerUtil.exportReferenceStagedModel(
				portletDataContext, kbFolder, parentKBFolder,
				PortletDataContext.REFERENCE_TYPE_PARENT);
		}

		Element kbFolderElement = portletDataContext.getExportDataElement(
			kbFolder);

		portletDataContext.addClassedModel(
			kbFolderElement, ExportImportPathUtil.getModelPath(kbFolder),
			kbFolder);
	}

	@Override
	protected void doImportStagedModel(
			PortletDataContext portletDataContext, KBFolder kbFolder)
		throws Exception {

		long userId = portletDataContext.getUserId(kbFolder.getUserUuid());

		Map<Long, Long> kbFolderIds =
			(Map<Long, Long>)portletDataContext.getNewPrimaryKeysMap(
				KBFolder.class);

		long parentFolderId = MapUtil.getLong(
			kbFolderIds, kbFolder.getParentKBFolderId(),
			kbFolder.getParentKBFolderId());

		ServiceContext serviceContext = portletDataContext.createServiceContext(
			kbFolder);

		KBFolder importedKBFolder = null;

		String name = _getUniqueName(
			kbFolder, parentFolderId, portletDataContext);

		if (portletDataContext.isDataStrategyMirror()) {
			KBFolder existingKBFolder = _kbFolderLocalService.fetchKBFolder(
				kbFolder.getUuid(), portletDataContext.getScopeGroupId());

			if (existingKBFolder == null) {
				serviceContext.setUuid(kbFolder.getUuid());

				importedKBFolder = _kbFolderLocalService.addKBFolder(
					kbFolder.getExternalReferenceCode(), userId,
					portletDataContext.getScopeGroupId(),
					kbFolder.getClassNameId(), parentFolderId, name,
					kbFolder.getDescription(), serviceContext);
			}
			else {
				importedKBFolder = _kbFolderLocalService.updateKBFolder(
					kbFolder.getClassNameId(), parentFolderId,
					existingKBFolder.getKbFolderId(), name,
					kbFolder.getDescription(), serviceContext);
			}
		}
		else {
			importedKBFolder = _kbFolderLocalService.addKBFolder(
				null, userId, portletDataContext.getScopeGroupId(),
				kbFolder.getClassNameId(), parentFolderId, name,
				kbFolder.getDescription(), serviceContext);
		}

		portletDataContext.importClassedModel(kbFolder, importedKBFolder);
	}

	@Override
	protected void doRestoreStagedModel(
			PortletDataContext portletDataContext, KBFolder kbFolder)
		throws Exception {

		KBFolder existingKBFolder = fetchStagedModelByUuidAndGroupId(
			kbFolder.getUuid(), portletDataContext.getScopeGroupId());

		if ((existingKBFolder == null) || !existingKBFolder.isInTrash()) {
			return;
		}

		TrashHandler trashHandler = TrashHandlerRegistryUtil.getTrashHandler(
			KBArticle.class.getName());

		if (trashHandler.isRestorable(existingKBFolder.getKbFolderId())) {
			trashHandler.restoreTrashEntry(
				portletDataContext.getUserId(kbFolder.getUserUuid()),
				existingKBFolder.getKbFolderId());
		}
	}

	private String _getUniqueName(
		KBFolder kbFolder, long parentKBFolderId,
		PortletDataContext portletDataContext) {

		String name = kbFolder.getName();

		for (int i = 2;; i++) {
			if (!_isUsedName(
					kbFolder, name, parentKBFolderId, portletDataContext)) {

				return name;
			}

			name = StringUtil.appendParentheticalSuffix(name, i);
		}
	}

	private boolean _isUsedName(
		KBFolder kbFolder, String name, long parentKBFolderId,
		PortletDataContext portletDataContext) {

		DynamicQuery dynamicQuery = _kbFolderLocalService.dynamicQuery();

		dynamicQuery.add(
			RestrictionsFactoryUtil.eq(
				"groupId", portletDataContext.getScopeGroupId()));
		dynamicQuery.add(RestrictionsFactoryUtil.eq("name", name));
		dynamicQuery.add(
			RestrictionsFactoryUtil.eq("parentKBFolderId", parentKBFolderId));

		if (portletDataContext.isDataStrategyMirror()) {
			dynamicQuery.add(
				RestrictionsFactoryUtil.ne("uuid", kbFolder.getUuid()));
		}

		if (_kbFolderLocalService.dynamicQueryCount(dynamicQuery) > 0) {
			return true;
		}

		return false;
	}

	@Reference
	private KBFolderLocalService _kbFolderLocalService;

}