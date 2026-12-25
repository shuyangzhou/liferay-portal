/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.adaptive.media.image.internal.exportimport.content.processor;

import com.liferay.adaptive.media.image.html.AMImageHTMLTagFactory;
import com.liferay.adaptive.media.image.html.constants.AMImageHTMLConstants;
import com.liferay.document.library.kernel.exception.NoSuchFileEntryException;
import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.exportimport.content.processor.ExportImportContentProcessor;
import com.liferay.exportimport.kernel.lar.ExportImportPathUtil;
import com.liferay.exportimport.kernel.lar.ExportImportThreadLocal;
import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.exportimport.kernel.lar.PortletDataException;
import com.liferay.exportimport.kernel.lar.StagedModelDataHandlerUtil;
import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.StagedModel;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.xml.Element;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Adolfo Pérez
 * @author Alejandro Tardín
 */
@Component(
	property = "adaptive.media.format=html",
	service = ExportImportContentProcessor.class
)
public class AMImageHTMLExportImportContentProcessor
	implements ExportImportContentProcessor<String> {

	@Override
	public String replaceExportContentReferences(
		PortletDataContext portletDataContext, StagedModel stagedModel,
		String content, boolean exportReferencedContent,
		boolean escapeContent) {

		return _replaceFileEntryIdAttributes(
			content, exportReferencedContent, portletDataContext, stagedModel);
	}

	@Override
	public String replaceImportContentReferences(
			PortletDataContext portletDataContext, StagedModel stagedModel,
			String content)
		throws Exception {

		return _replaceExportImportPathAttributes(
			content,
			_createEmbeddedReferencesMap(portletDataContext, stagedModel),
			portletDataContext, stagedModel);
	}

	@Override
	public void validateContentReferences(long groupId, String content)
		throws PortalException {

		int index = _getAttributeIndex(
			content, _FILE_ENTRY_ID_ATTRIBUTE_PREFIX, 0);

		while (index != -1) {
			int fileEntryIdIndex =
				index + _FILE_ENTRY_ID_ATTRIBUTE_PREFIX.length();

			int fileEntryIdEndIndex = content.indexOf(
				CharPool.QUOTE, fileEntryIdIndex);

			if (fileEntryIdEndIndex == -1) {
				break;
			}

			try {
				long fileEntryId = GetterUtil.getLong(
					content.substring(fileEntryIdIndex, fileEntryIdEndIndex));

				_dlAppLocalService.getFileEntry(fileEntryId);
			}
			catch (NoSuchFileEntryException noSuchFileEntryException) {
				if (!ExportImportThreadLocal.isImportInProcess()) {
					throw noSuchFileEntryException;
				}

				if (_log.isDebugEnabled()) {
					_log.debug(
						StringBundler.concat(
							"An invalid file entry was detected during import ",
							"when validating the content below. This is not ",
							"an error. It typically means the file entry was ",
							"deleted.\n", content));
				}
			}

			index = _getAttributeIndex(
				content, _FILE_ENTRY_ID_ATTRIBUTE_PREFIX, fileEntryIdEndIndex);
		}
	}

	private Map<String, Long> _createEmbeddedReferencesMap(
		PortletDataContext portletDataContext, StagedModel stagedModel) {

		Map<String, Long> embeddedReferences = new HashMap<>();

		List<Element> referenceElements =
			portletDataContext.getReferenceElements(
				stagedModel, DLFileEntry.class);

		for (Element referenceElement : referenceElements) {
			long classPK = GetterUtil.getLong(
				referenceElement.attributeValue("class-pk"));

			Element referenceDataElement =
				portletDataContext.getReferenceDataElement(
					stagedModel, DLFileEntry.class, classPK);

			String path = null;

			if (referenceDataElement != null) {
				path = referenceDataElement.attributeValue("path");
			}

			if (Validator.isNull(path)) {
				long groupId = GetterUtil.getLong(
					referenceElement.attributeValue("group-id"));
				String className = referenceElement.attributeValue(
					"class-name");

				path = ExportImportPathUtil.getModelPath(
					groupId, className, classPK);
			}

			embeddedReferences.put(path, classPK);
		}

		return embeddedReferences;
	}

	private void _exportReference(
			boolean exportReferencedContent, FileEntry fileEntry,
			PortletDataContext portletDataContext, StagedModel stagedModel)
		throws PortletDataException {

		if (exportReferencedContent) {
			StagedModelDataHandlerUtil.exportReferenceStagedModel(
				portletDataContext, stagedModel, fileEntry,
				PortletDataContext.REFERENCE_TYPE_DEPENDENCY);
		}
		else {
			Element element = portletDataContext.getExportDataElement(
				stagedModel);

			portletDataContext.addReferenceElement(
				stagedModel, element, fileEntry,
				PortletDataContext.REFERENCE_TYPE_DEPENDENCY, true);
		}
	}

	private FileEntry _fetchFileEntry(
			Map<String, Long> embeddedReferences, String path,
			PortletDataContext portletDataContext, StagedModel stagedModel)
		throws Exception {

		Long classPK = embeddedReferences.get(path);

		if (classPK == null) {
			return null;
		}

		StagedModelDataHandlerUtil.importReferenceStagedModel(
			portletDataContext, stagedModel, DLFileEntry.class, classPK);

		Map<Long, Long> dlFileEntryIds =
			(Map<Long, Long>)portletDataContext.getNewPrimaryKeysMap(
				DLFileEntry.class);

		return _dlAppLocalService.fetchFileEntry(
			MapUtil.getLong(dlFileEntryIds, classPK, classPK));
	}

	private int _getAttributeIndex(
		String content, String attributePrefix, int fromIndex) {

		int index = content.indexOf(attributePrefix, fromIndex);

		while (index != -1) {
			if (content.lastIndexOf(CharPool.LESS_THAN, index) >
					content.lastIndexOf(CharPool.GREATER_THAN, index)) {

				return index;
			}

			index = content.indexOf(
				attributePrefix, index + attributePrefix.length());
		}

		return -1;
	}

	private String _replaceExportImportPathAttributes(
			String content, Map<String, Long> embeddedReferences,
			PortletDataContext portletDataContext, StagedModel stagedModel)
		throws Exception {

		StringBundler sb = new StringBundler();

		int beginIndex = 0;
		int index = _getAttributeIndex(
			content, _EXPORT_IMPORT_PATH_ATTRIBUTE_PREFIX, 0);

		while (index != -1) {
			int pathIndex =
				index + _EXPORT_IMPORT_PATH_ATTRIBUTE_PREFIX.length();

			int pathEndIndex = content.indexOf(CharPool.QUOTE, pathIndex);

			if (pathEndIndex == -1) {
				break;
			}

			FileEntry fileEntry = _fetchFileEntry(
				embeddedReferences, content.substring(pathIndex, pathEndIndex),
				portletDataContext, stagedModel);

			if (fileEntry == null) {
				index = _getAttributeIndex(
					content, _EXPORT_IMPORT_PATH_ATTRIBUTE_PREFIX,
					pathEndIndex);

				continue;
			}

			String fileEntryIdAttribute =
				_FILE_ENTRY_ID_ATTRIBUTE_PREFIX + fileEntry.getFileEntryId();

			int tagIndex = content.lastIndexOf(CharPool.LESS_THAN, index);

			if (content.startsWith("<picture ", tagIndex)) {
				int imgIndex = content.indexOf("<img ", pathEndIndex);

				String imgTag = content.substring(
					imgIndex,
					content.indexOf(CharPool.GREATER_THAN, imgIndex) + 1);

				sb.append(content.substring(beginIndex, tagIndex));
				sb.append(
					_amImageHTMLTagFactory.create(
						StringUtil.replace(
							imgTag, content.substring(index, pathEndIndex),
							fileEntryIdAttribute),
						fileEntry));

				beginIndex =
					content.indexOf(_PICTURE_END_TAG, pathEndIndex) +
						_PICTURE_END_TAG.length();
			}
			else {
				sb.append(content.substring(beginIndex, index));
				sb.append(fileEntryIdAttribute);

				beginIndex = pathEndIndex;
			}

			index = _getAttributeIndex(
				content, _EXPORT_IMPORT_PATH_ATTRIBUTE_PREFIX, beginIndex);
		}

		if (sb.index() == 0) {
			return content;
		}

		sb.append(content.substring(beginIndex));

		return sb.toString();
	}

	private String _replaceFileEntryIdAttributes(
		String content, boolean exportReferencedContent,
		PortletDataContext portletDataContext, StagedModel stagedModel) {

		StringBundler sb = new StringBundler();

		int beginIndex = 0;
		int index = _getAttributeIndex(
			content, _FILE_ENTRY_ID_ATTRIBUTE_PREFIX, 0);

		while (index != -1) {
			int fileEntryIdIndex =
				index + _FILE_ENTRY_ID_ATTRIBUTE_PREFIX.length();

			int fileEntryIdEndIndex = content.indexOf(
				CharPool.QUOTE, fileEntryIdIndex);

			if (fileEntryIdEndIndex == -1) {
				break;
			}

			long fileEntryId = GetterUtil.getLong(
				content.substring(fileEntryIdIndex, fileEntryIdEndIndex));

			if (fileEntryId != 0) {
				try {
					FileEntry fileEntry = _dlAppLocalService.getFileEntry(
						fileEntryId);

					_exportReference(
						exportReferencedContent, fileEntry, portletDataContext,
						stagedModel);

					sb.append(content.substring(beginIndex, index));
					sb.append(_EXPORT_IMPORT_PATH_ATTRIBUTE_PREFIX);
					sb.append(ExportImportPathUtil.getModelPath(fileEntry));

					beginIndex = fileEntryIdEndIndex;
				}
				catch (PortalException portalException) {
					if (_log.isWarnEnabled()) {
						_log.warn(portalException);
					}
				}
			}

			index = _getAttributeIndex(
				content, _FILE_ENTRY_ID_ATTRIBUTE_PREFIX, fileEntryIdEndIndex);
		}

		if (sb.index() == 0) {
			return content;
		}

		sb.append(content.substring(beginIndex));

		return sb.toString();
	}

	private static final String _ATTRIBUTE_NAME_EXPORT_IMPORT_PATH =
		"export-import-path";

	private static final String _EXPORT_IMPORT_PATH_ATTRIBUTE_PREFIX =
		_ATTRIBUTE_NAME_EXPORT_IMPORT_PATH + "=\"";

	private static final String _FILE_ENTRY_ID_ATTRIBUTE_PREFIX =
		AMImageHTMLConstants.ATTRIBUTE_NAME_FILE_ENTRY_ID + "=\"";

	private static final String _PICTURE_END_TAG = "</picture>";

	private static final Log _log = LogFactoryUtil.getLog(
		AMImageHTMLExportImportContentProcessor.class);

	@Reference
	private AMImageHTMLTagFactory _amImageHTMLTagFactory;

	@Reference
	private DLAppLocalService _dlAppLocalService;

}