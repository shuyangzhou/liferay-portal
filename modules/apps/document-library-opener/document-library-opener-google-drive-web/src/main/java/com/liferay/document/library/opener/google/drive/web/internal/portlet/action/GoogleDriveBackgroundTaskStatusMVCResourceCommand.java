/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.opener.google.drive.web.internal.portlet.action;

import com.liferay.document.library.constants.DLPortletKeys;
import com.liferay.document.library.kernel.service.DLAppLocalService;
import com.liferay.document.library.opener.google.drive.web.internal.constants.DLOpenerGoogleDriveConstants;
import com.liferay.document.library.opener.google.drive.web.internal.constants.DLOpenerGoogleDriveMimeTypes;
import com.liferay.document.library.opener.model.DLOpenerFileEntryReference;
import com.liferay.document.library.opener.service.DLOpenerFileEntryReferenceLocalService;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.backgroundtask.BackgroundTask;
import com.liferay.portal.kernel.backgroundtask.BackgroundTaskManager;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.portlet.JSONPortletResponseUtil;
import com.liferay.portal.kernel.portlet.LiferayWindowState;
import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCResourceCommand;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.portlet.url.builder.PortletURLBuilder;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.Validator;

import jakarta.portlet.ResourceRequest;
import jakarta.portlet.ResourceResponse;

import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Adolfo Pérez
 */
@Component(
	property = {
		"jakarta.portlet.name=" + DLPortletKeys.DOCUMENT_LIBRARY,
		"jakarta.portlet.name=" + DLPortletKeys.DOCUMENT_LIBRARY_ADMIN,
		"mvc.command.name=/document_library/google_drive_background_task_status"
	},
	service = MVCResourceCommand.class
)
public class GoogleDriveBackgroundTaskStatusMVCResourceCommand
	extends BaseMVCResourceCommand {

	@Override
	protected void doServeResource(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse)
		throws Exception {

		long backgroundTaskId = ParamUtil.getLong(
			resourceRequest, "backgroundTaskId");

		BackgroundTask backgroundTask =
			_backgroundTaskManager.fetchBackgroundTask(backgroundTaskId);

		if ((backgroundTask != null) && !backgroundTask.isCompleted()) {
			JSONPortletResponseUtil.writeJSON(
				resourceRequest, resourceResponse,
				JSONUtil.put(
					"complete", false
				).put(
					"error", false
				));

			return;
		}

		long fileEntryId = ParamUtil.getLong(resourceRequest, "fileEntryId");

		DLOpenerFileEntryReference dlOpenerFileEntryReference = null;
		FileEntry fileEntry = _dlAppLocalService.fetchFileEntry(fileEntryId);

		if (fileEntry != null) {
			dlOpenerFileEntryReference =
				_dlOpenerFileEntryReferenceLocalService.
					fetchDLOpenerFileEntryReference(
						DLOpenerGoogleDriveConstants.
							GOOGLE_DRIVE_REFERENCE_TYPE,
						fileEntry);
		}

		boolean complete = false;

		if ((dlOpenerFileEntryReference != null) &&
			Validator.isNotNull(dlOpenerFileEntryReference.getReferenceKey())) {

			complete = true;
		}

		JSONObject jsonObject = JSONUtil.put(
			"complete", complete
		).put(
			"error", !complete
		);

		if (complete) {
			jsonObject.put(
				"googleDocsEditURL",
				PortletURLBuilder.createRenderURL(
					_portal.getLiferayPortletResponse(resourceResponse),
					_portal.getPortletId(resourceRequest)
				).setMVCRenderCommandName(
					"/document_library/open_google_docs"
				).setParameter(
					"fileEntryId", fileEntryId
				).setParameter(
					"googleDocsEditURL",
					_getGoogleDocsEditURL(
						dlOpenerFileEntryReference.getReferenceKey(),
						DLOpenerGoogleDriveMimeTypes.getGoogleDocsMimeType(
							fileEntry.getMimeType()))
				).setParameter(
					"googleDocsRedirect",
					ParamUtil.getString(resourceRequest, "googleDocsRedirect")
				).setWindowState(
					LiferayWindowState.EXCLUSIVE
				).buildString());
		}

		JSONPortletResponseUtil.writeJSON(
			resourceRequest, resourceResponse, jsonObject);
	}

	private String _getGoogleDocsEditURL(
		String googleDriveFileId, String mimeType) {

		return StringBundler.concat(
			_paths.get(mimeType), "/d/", googleDriveFileId, "/edit");
	}

	private static final Map<String, String> _paths = MapUtil.fromArray(
		DLOpenerGoogleDriveMimeTypes.APPLICATION_VND_GOOGLE_APPS_DOCUMENT,
		"document",
		DLOpenerGoogleDriveMimeTypes.APPLICATION_VND_GOOGLE_APPS_PRESENTATION,
		"presentation",
		DLOpenerGoogleDriveMimeTypes.APPLICATION_VND_GOOGLE_APPS_SPREADSHEET,
		"spreadsheets");

	@Reference
	private BackgroundTaskManager _backgroundTaskManager;

	@Reference
	private DLAppLocalService _dlAppLocalService;

	@Reference
	private DLOpenerFileEntryReferenceLocalService
		_dlOpenerFileEntryReferenceLocalService;

	@Reference
	private Portal _portal;

}