/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.ai.creator.openai.web.internal.upload;

import com.liferay.ai.creator.openai.web.internal.util.AICreatorOpenAIGenerationUtil;
import com.liferay.document.library.kernel.service.DLAppService;
import com.liferay.petra.io.unsync.UnsyncByteArrayInputStream;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextFactory;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.upload.UploadPortletRequest;
import com.liferay.portal.kernel.util.MimeTypesUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.upload.UploadFileEntryHandler;

import jakarta.portlet.PortletRequest;

import java.io.File;
import java.io.IOException;

import java.net.URLConnection;

import java.nio.file.Files;

import java.security.GeneralSecurityException;

import java.util.Date;
import java.util.Iterator;
import java.util.Set;

/**
 * @author Roberto Díaz
 */
public class AICreatorOpenAIUploadFileEntryHandler
	implements UploadFileEntryHandler {

	public AICreatorOpenAIUploadFileEntryHandler(DLAppService dlAppService) {
		_dlAppService = dlAppService;
	}

	@Override
	public FileEntry upload(UploadPortletRequest uploadPortletRequest)
		throws IOException, PortalException {

		File imageFile = uploadPortletRequest.getFile("image");

		if (imageFile == null) {
			return null;
		}

		byte[] bytes = Files.readAllBytes(imageFile.toPath());

		PortletRequest portletRequest =
			uploadPortletRequest.getPortletRequest();

		try {
			ThemeDisplay themeDisplay =
				(ThemeDisplay)portletRequest.getAttribute(
					WebKeys.THEME_DISPLAY);

			if (!AICreatorOpenAIGenerationUtil.isValidSignature(
					bytes, themeDisplay.getCompany(),
					ParamUtil.getLong(portletRequest, "expirationTime"),
					ParamUtil.getString(portletRequest, "signature"),
					themeDisplay.getUserId())) {

				throw new PrincipalException("Image is not a generated image");
			}
		}
		catch (GeneralSecurityException generalSecurityException) {
			throw new PortalException(generalSecurityException);
		}

		String mimeType = URLConnection.guessContentTypeFromStream(
			new UnsyncByteArrayInputStream(bytes));

		String extension = StringPool.BLANK;
		Set<String> extensions = MimeTypesUtil.getExtensions(mimeType);

		if (!extensions.isEmpty()) {
			Iterator<String> iterator = extensions.iterator();

			extension = iterator.next();
		}

		ServiceContext serviceContext = ServiceContextFactory.getInstance(
			FileEntry.class.getName(), portletRequest);

		serviceContext.setAttribute(
			"fileEntryTypeId",
			ParamUtil.getLong(portletRequest, "fileEntryTypeId"));

		Date now = new Date();

		String title = "AI-image-" + now.getTime() + extension;

		return _dlAppService.addFileEntry(
			null, ParamUtil.getLong(portletRequest, "repositoryId"),
			ParamUtil.getLong(portletRequest, "folderId"), title, mimeType,
			title, title, null, null, bytes, null, null, null, serviceContext);
	}

	private final DLAppService _dlAppService;

}